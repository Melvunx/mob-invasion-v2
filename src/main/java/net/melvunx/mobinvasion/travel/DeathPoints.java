package net.melvunx.mobinvasion.travel;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.network.DeathPortalPayload;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Dernier lieu de mort de chaque joueur, avec l'heure. Le jeu ne retient que le lieu ({@code getLastDeathPos}) : le
 * Portail de point de mort a aussi besoin de l'heure, pour son délai maximum. Sauvegardé avec le monde.
 */
public class DeathPoints extends PersistentState {
	private static final String KEY = MobInvasion.MOD_ID + "_death_points";
	private static final String NBT_POINTS = "Points";
	private static final String NBT_PLAYER = "Player";
	private static final String NBT_DIMENSION = "Dimension";
	private static final String NBT_POS = "Pos";
	private static final String NBT_TIME = "Time";
	private static final int TICKS_PER_MINUTE = 1200;
	private static final int TICKS_PER_SECOND = 20;

	// Type de data fixer nul : accepté par Fabric et NeoForge pour les données de mods
	private static final Type<DeathPoints> TYPE = new Type<>(DeathPoints::new, DeathPoints::fromNbt, null);

	/** @param time temps de jeu de l'Overworld à la mort : commun à toutes les dimensions */
	public record Point(RegistryKey<World> dimension, BlockPos pos, long time) {
		/** Temps de jeu à partir duquel le Portail de point de mort ne marche plus. */
		public long expireTime() {
			return time + (long) ModConfig.get().deathPortalTimeLimitMinutes() * TICKS_PER_MINUTE;
		}
	}

	private final Map<UUID, Point> points = new HashMap<>();

	private static DeathPoints get(MinecraftServer server) {
		return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, KEY);
	}

	public static void record(ServerPlayerEntity player) {
		MinecraftServer server = player.server;
		get(server).put(player.getUuid(), new Point(player.getWorld().getRegistryKey(), player.getBlockPos(),
				server.getOverworld().getTime()));
	}

	/** Le dernier lieu de mort, même si le délai est dépassé ; {@code null} s'il n'est jamais mort. */
	@Nullable
	public static Point last(MinecraftServer server, UUID player) {
		return get(server).points.get(player);
	}

	/** Le dernier lieu de mort, seulement si le délai maximum n'est pas dépassé. */
	@Nullable
	public static Point recent(MinecraftServer server, UUID player) {
		Point point = last(server, player);
		return point != null && server.getOverworld().getTime() < point.expireTime() ? point : null;
	}

	private void put(UUID player, Point point) {
		points.put(player, point);
		markDirty();
	}

	/** Envoie au client de quoi choisir l'animation de son objet : quand le délai se termine, et le seuil d'urgence. */
	public static void sync(ServerPlayerEntity player) {
		if (!ServerPlayNetworking.canSend(player, DeathPortalPayload.ID)) {
			return;
		}
		Point point = last(player.server, player.getUuid());
		ServerPlayNetworking.send(player, new DeathPortalPayload(point == null ? DeathPortalPayload.NONE : point.expireTime(),
				Balance.DEATH_PORTAL_URGENT_SECONDS * TICKS_PER_SECOND));
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		NbtList list = new NbtList();
		points.forEach((player, point) -> {
			NbtCompound entry = new NbtCompound();
			entry.putUuid(NBT_PLAYER, player);
			entry.putString(NBT_DIMENSION, point.dimension().getValue().toString());
			entry.putLong(NBT_POS, point.pos().asLong());
			entry.putLong(NBT_TIME, point.time());
			list.add(entry);
		});
		nbt.put(NBT_POINTS, list);
		return nbt;
	}

	private static DeathPoints fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		DeathPoints state = new DeathPoints();
		for (NbtElement element : nbt.getList(NBT_POINTS, NbtElement.COMPOUND_TYPE)) {
			NbtCompound entry = (NbtCompound) element;
			Identifier dimension = Identifier.tryParse(entry.getString(NBT_DIMENSION));
			if (dimension != null) {
				state.points.put(entry.getUuid(NBT_PLAYER), new Point(RegistryKey.of(RegistryKeys.WORLD, dimension),
						BlockPos.fromLong(entry.getLong(NBT_POS)), entry.getLong(NBT_TIME)));
			}
		}
		return state;
	}
}
