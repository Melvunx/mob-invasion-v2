package net.melvunx.mobinvasion.portal.wave;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.portal.NightCycle;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PiglinBruteEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.TypeFilter;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Suivi des mobs sortis des portails, une fois par seconde :
 * la nuit ils prennent pour cible le joueur le plus proche, et après l'aube ceux qui ne brûlent pas
 * disparaissent s'ils ne visent plus de joueur depuis un certain temps.
 */
public class PortalMobUpkeep {
	private static final int INTERVAL_TICKS = 20;
	private static final int TICKS_PER_SECOND = 20;
	private static final int POOF_PARTICLES = 20;
	private static final int ANGER_MEMORY_TICKS = 600;

	/** Depuis quand un mob n'a plus de joueur pour cible. Non sauvegardé : le délai repart au redémarrage. */
	private final Map<MobEntity, Long> lostSince = new WeakHashMap<>();

	public void tick(ServerWorld world) {
		if (world.getTime() % INTERVAL_TICKS != 0) {
			return;
		}
		boolean night = NightCycle.isNight(world);
		for (MobEntity mob : world.getEntitiesByType(TypeFilter.instanceOf(MobEntity.class),
				mob -> mob.isAlive() && mob.getCommandTags().contains(PortalMobSpawner.MOB_TAG))) {
			updateTarget(world, mob, night);
			if (mob.getCommandTags().contains(PortalMobSpawner.DESPAWNS_TAG)) {
				updateDespawn(world, mob, night);
			}
		}
	}

	/**
	 * La détection vanilla des joueurs est figée à la création du mob (35 blocs pour un zombie) :
	 * la portée du mod doit donc désigner la cible elle-même, et la retirer elle-même.
	 */
	static void updateTarget(ServerWorld world, MobEntity mob, boolean night) {
		double range = ModConfig.get().portalMobTargetRange();
		if (mob.getTarget() instanceof PlayerEntity target) {
			// De jour, on revient à un comportement normal : un joueur hors de vue est perdu
			if (!isValidTarget(target) || !mob.isInRange(target, range) || (!night && !mob.canSee(target))) {
				mob.setTarget(null);
			}
		}
		if (night && mob.getTarget() == null) {
			PlayerEntity nearest = world.getClosestPlayer(mob.getX(), mob.getY(), mob.getZ(), range,
					entity -> entity instanceof PlayerEntity player && isValidTarget(player));
			if (nearest != null) {
				mob.setTarget(nearest);
				provoke(mob, nearest);
			}
		} else if (night && mob.getTarget() instanceof PlayerEntity target) {
			provoke(mob, target);
		}
	}

	/**
	 * Les mobs neutres (piglin zombifié, enderman) oublient une cible sans colère, et le piglin brute choisit la
	 * sienne avec son cerveau : {@code setTarget} ne leur suffit pas.
	 */
	private static void provoke(MobEntity mob, PlayerEntity target) {
		if (mob instanceof Angerable angerable) {
			angerable.setAngryAt(target.getUuid());
			angerable.chooseRandomAngerTime();
		}
		if (mob instanceof PiglinBruteEntity brute) {
			brute.getBrain().remember(MemoryModuleType.ANGRY_AT, target.getUuid(), ANGER_MEMORY_TICKS);
		}
	}

	private static boolean isValidTarget(PlayerEntity player) {
		return player.isAlive() && !player.isCreative() && !player.isSpectator();
	}

	private void updateDespawn(ServerWorld world, MobEntity mob, boolean night) {
		// Un mob renommé avec une étiquette est adopté par le joueur : on le laisse
		if (night || mob.hasCustomName() || mob.getTarget() instanceof PlayerEntity) {
			lostSince.remove(mob);
			return;
		}
		long since = lostSince.computeIfAbsent(mob, key -> world.getTime());
		if (world.getTime() - since >= (long) ModConfig.get().portalMobDespawnDelaySeconds() * TICKS_PER_SECOND) {
			world.spawnParticles(ParticleTypes.POOF, mob.getX(), mob.getBodyY(0.5), mob.getZ(),
					POOF_PARTICLES, 0.3, 0.5, 0.3, 0.02);
			lostSince.remove(mob);
			mob.discard();
		}
	}
}
