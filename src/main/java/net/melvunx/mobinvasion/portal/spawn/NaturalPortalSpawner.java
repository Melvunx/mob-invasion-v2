package net.melvunx.mobinvasion.portal.spawn;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.portal.NightCycle;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.PortalOrigin;
import net.melvunx.mobinvasion.portal.PortalType;
import net.melvunx.mobinvasion.portal.PortalTypes;
import net.melvunx.mobinvasion.stabilizer.StabilizerProtection;
import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Apparition naturelle : à partir de la nuit configurée, un seul tirage par nuit pour le monde ;
 * s'il réussit, le portail s'ouvre à une heure aléatoire près d'un joueur tiré au sort.
 */
public final class NaturalPortalSpawner {
	public static final String UNLOCK_MESSAGE_KEY = "message.mob-invasion.invasion.unlocked";
	public static final String OPENING_MESSAGE_KEY = "message.mob-invasion.invasion.nearby";

	/** Dernière heure d'apparition possible : il reste un peu de nuit pour combattre. */
	private static final long LATEST_SPAWN_TIME = 21000L;
	/** Si aucun emplacement ne convient, on réessaie à cet intervalle. */
	private static final int RETRY_INTERVAL_TICKS = 20;
	private static final double OPENING_MESSAGE_RADIUS = 64;

	private NaturalPortalSpawner() {
	}

	/** À appeler à chaque tick de l'Overworld. */
	public static void tick(ServerWorld world, EntityType<PortalEntity> entityType) {
		ModConfig config = ModConfig.get();
		if (!config.naturalPortalsEnabled() || world.getDifficulty() == Difficulty.PEACEFUL || !NightCycle.isNight(world)) {
			return;
		}
		long day = NightCycle.dayNumber(world);
		// Le premier jour du monde porte le numéro 0
		if (day + 1 < config.naturalPortalFirstDay()) {
			return;
		}
		List<ServerPlayerEntity> players = eligiblePlayers(world);
		if (players.isEmpty()) {
			return;
		}

		NaturalSpawnState state = NaturalSpawnState.get(world);
		if (state.getRolledDay() != day) {
			rollNight(world, state, day, config);
		}

		long spawnAt = state.getSpawnAt();
		if (spawnAt != NaturalSpawnState.NONE && world.getTimeOfDay() >= spawnAt
				&& world.getTime() % RETRY_INTERVAL_TICKS == 0
				&& spawnNearRandomPlayer(world, entityType, players)) {
			state.setSpawnAt(NaturalSpawnState.NONE);
		}
	}

	private static void rollNight(ServerWorld world, NaturalSpawnState state, long day, ModConfig config) {
		state.setRolledDay(day);
		state.setSpawnAt(NaturalSpawnState.NONE);
		if (!state.isAnnounced()) {
			state.setAnnounced();
			announceUnlock(world);
		}

		long now = Math.floorMod(world.getTimeOfDay(), NightCycle.DAY_LENGTH);
		long earliest = Math.max(now, NightCycle.NIGHT_START);
		if (earliest <= LATEST_SPAWN_TIME && world.random.nextDouble() < config.naturalPortalChancePerNight()) {
			long time = earliest + world.random.nextInt((int) (LATEST_SPAWN_TIME - earliest) + 1);
			state.setSpawnAt(day * NightCycle.DAY_LENGTH + time);
		}
	}

	private static void announceUnlock(ServerWorld world) {
		world.getServer().getPlayerManager().broadcast(
				Text.translatable(UNLOCK_MESSAGE_KEY).formatted(Formatting.DARK_PURPLE, Formatting.BOLD), false);
		for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
			player.playSoundToPlayer(SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, SoundCategory.HOSTILE, 0.6F, 0.6F);
		}
	}

	private static List<ServerPlayerEntity> eligiblePlayers(ServerWorld world) {
		return world.getPlayers(player -> player.isAlive() && !player.isSpectator() && !player.isCreative());
	}

	private static boolean spawnNearRandomPlayer(ServerWorld world, EntityType<PortalEntity> entityType,
												 List<ServerPlayerEntity> players) {
		Optional<Identifier> typeId = randomType(world);
		if (typeId.isEmpty()) {
			return false;
		}
		boolean cavesAllowed = cavesAllowed(typeId.get());
		List<ServerPlayerEntity> underground = new ArrayList<>();
		List<ServerPlayerEntity> surface = new ArrayList<>();
		for (ServerPlayerEntity player : players) {
			(CavePositionFinder.isUnderground(world, player.getBlockPos()) ? underground : surface).add(player);
		}

		// La part des grottes ne joue que s'il y a le choix entre les deux
		boolean inCave = cavesAllowed && !underground.isEmpty()
				&& (surface.isEmpty() || world.random.nextDouble() < ModConfig.get().cavePortalRatio());
		List<ServerPlayerEntity> candidates = inCave ? underground : surface.isEmpty() ? players : surface;
		ServerPlayerEntity target = candidates.get(world.random.nextInt(candidates.size()));
		return openNear(world, entityType, typeId.get(), target, inCave).isPresent();
	}

	/** Ouvre un portail naturel près d'un joueur, en grotte s'il est sous terre. Utilisé aussi par la commande. */
	public static Optional<PortalEntity> openNear(ServerWorld world, EntityType<PortalEntity> entityType, ServerPlayerEntity player) {
		return randomType(world).flatMap(type -> openNear(world, entityType, type, player,
				cavesAllowed(type) && CavePositionFinder.isUnderground(world, player.getBlockPos())));
	}

	private static Optional<PortalEntity> openNear(ServerWorld world, EntityType<PortalEntity> entityType, Identifier typeId,
												   ServerPlayerEntity player, boolean inCave) {
		return PortalTypes.get(typeId)
				.flatMap(type -> inCave
						? CavePositionFinder.find(world, entityType, type, player.getBlockPos())
						: SurfacePositionFinder.find(world, entityType, type, player.getBlockPos()))
				// Stabilisateur : l'emplacement est refusé, le tirage de la nuit reste en attente
				.filter(spot -> !StabilizerProtection.isProtected(world, spot.pos()))
				.map(spot -> {
					BlockPos pos = spot.pos();
					PortalEntity portal = PortalEntity.spawn(world, entityType, typeId, PortalOrigin.NATURAL,
							pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, spot.yaw());
					notifyNearbyPlayers(world, portal);
					return portal;
				});
	}

	private static void notifyNearbyPlayers(ServerWorld world, PortalEntity portal) {
		Text message = Text.translatable(OPENING_MESSAGE_KEY).formatted(Formatting.LIGHT_PURPLE);
		for (ServerPlayerEntity player : world.getPlayers(player -> player.isInRange(portal, OPENING_MESSAGE_RADIUS))) {
			player.sendMessage(message, false);
		}
		world.playSound(null, portal.getBlockPos(), SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.HOSTILE, 0.4F, 0.7F);
	}

	private static Optional<Identifier> randomType(ServerWorld world) {
		List<Identifier> ids = PortalTypes.ids().stream().sorted().toList();
		int total = ids.stream().mapToInt(NaturalPortalSpawner::naturalWeight).sum();
		if (total <= 0) {
			return Optional.empty();
		}
		int roll = world.random.nextInt(total);
		for (Identifier id : ids) {
			roll -= naturalWeight(id);
			if (roll < 0) {
				return Optional.of(id);
			}
		}
		return Optional.empty();
	}

	private static int naturalWeight(Identifier type) {
		return PortalTypes.get(type).map(PortalType::naturalWeight).orElse(0);
	}

	private static boolean cavesAllowed(Identifier type) {
		return ModConfig.get().cavePortalsEnabled() && PortalTypes.get(type).map(PortalType::canSpawnInCaves).orElse(false);
	}
}
