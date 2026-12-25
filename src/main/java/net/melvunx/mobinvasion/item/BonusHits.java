package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Particule « coup bonus », pour <b>toute</b> source de dégâts (épée, poings, flèche, feu, explosion…), même si le
 * coup tue la cible. Elle apparaît là où le coup touche : le point visé pour un coup porté par un joueur, le point
 * d'impact pour un projectile, le milieu du corps sinon. Sa couleur suit {@link HitColor} ; un coup blanc n'en a pas.
 *
 * <p>Deux entrées, car Fabric sépare les cas : {@code AFTER_DAMAGE} ne tombe pas si la cible meurt (d'où
 * {@code AFTER_DEATH}). Le coup critique est prévu au début de l'attaque ({@link #beginAttack}), car le jeu ne
 * l'annonce qu'après les dégâts et a déjà remis la recharge à zéro. Sur NeoForge, ce seraient
 * {@code LivingDamageEvent.Post}, {@code LivingDeathEvent} et {@code CriticalHitEvent}.
 */
public final class BonusHits {
	/** Portée du rayon de visée, au-delà de l'allonge du joueur pour ne pas manquer un coup limite. */
	private static final double AIM_RANGE = 6.0;
	/** Recul vers l'attaquant, pour que la particule ne soit pas à moitié dans le corps. */
	private static final double TOWARD_ATTACKER = 0.15;

	/** Recharge d'attaque à partir de laquelle vanilla accorde un critique. */
	private static final float CRITICAL_CHARGE = 0.9F;
	/** Le dernier coup critique annoncé par chaque joueur : sa cible et le tick. */
	private static final Map<UUID, Critical> CRITICALS = new HashMap<>();

	private record Critical(int targetId, int tick) {
	}

	private BonusHits() {
	}

	/**
	 * Début d'une attaque au corps à corps : note si elle sera critique, avec les conditions de
	 * {@code PlayerEntity#attack}.
	 */
	public static void beginAttack(PlayerEntity player, Entity target) {
		boolean critical = player.getAttackCooldownProgress(0.5F) > CRITICAL_CHARGE && player.fallDistance > 0
				&& !player.isOnGround() && !player.isClimbing() && !player.isTouchingWater()
				&& !player.hasStatusEffect(StatusEffects.BLINDNESS) && !player.hasVehicle() && !player.isSprinting()
				&& target instanceof LivingEntity;
		if (critical) {
			CRITICALS.put(player.getUuid(), new Critical(target.getId(), player.getServer().getTicks()));
		} else {
			CRITICALS.remove(player.getUuid());
		}
	}

	/** Cette cible reçoit-elle, ce tick, le coup critique de ce joueur ? Les cibles du balayage n'en sont pas. */
	public static boolean isCritical(PlayerEntity player, Entity target) {
		Critical critical = CRITICALS.get(player.getUuid());
		return critical != null && critical.targetId() == target.getId()
				&& critical.tick() == player.getServer().getTicks();
	}

	public static void onDamage(LivingEntity target, DamageSource source, float baseDamage, float damage, boolean blocked) {
		if (!blocked && damage > 0) {
			stateParticle(target, source);
		}
	}

	/** Le coup qui tue : la cible est déjà morte mais ses effets sont encore là, on lit son état comme avant. */
	public static void onDeath(LivingEntity target, DamageSource source) {
		stateParticle(target, source);
	}

	private static boolean enabledFor(LivingEntity target) {
		ModConfig config = ModConfig.get();
		return config.bonusHitEnabled() && (!(target instanceof PlayerEntity) || config.bonusHitOnPlayers())
				&& target.getWorld() instanceof ServerWorld;
	}

	private static void stateParticle(LivingEntity target, DamageSource source) {
		if (!enabledFor(target)) {
			return;
		}
		// Coup de grâce et le critique ne jouent que si le joueur frappe lui-même
		ServerPlayerEntity striker = source.getAttacker() instanceof ServerPlayerEntity player
				&& source.getSource() == player ? player : null;
		HitColor color = HitColor.of(target, striker, striker != null && isCritical(striker, target));
		SimpleParticleType particle = switch (color) {
			case RED -> ModParticles.BONUS_HIT_RED;
			case ORANGE -> ModParticles.BONUS_HIT;
			case YELLOW -> ModParticles.BONUS_HIT_YELLOW;
			case BLUE -> ModParticles.BONUS_HIT_BLUE;
			case WHITE -> null;
		};
		if (particle != null) {
			spawn((ServerWorld) target.getWorld(), particle, hitPoint(target, source.getSource()));
		}
	}

	private static void spawn(ServerWorld world, SimpleParticleType particle, Vec3d pos) {
		world.spawnParticles(particle, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
	}

	/** @param direct ce qui a touché : le joueur au corps à corps, le projectile, ou autre chose (ou rien) */
	private static Vec3d hitPoint(LivingEntity target, @Nullable Entity direct) {
		Box box = target.getBoundingBox();
		if (direct instanceof ServerPlayerEntity player) {
			Vec3d eye = player.getEyePos();
			Vec3d end = eye.add(player.getRotationVec(1.0F).multiply(AIM_RANGE));
			Optional<Vec3d> aimed = box.expand(target.getTargetingMargin()).raycast(eye, end);
			if (aimed.isPresent()) {
				return aimed.get().add(eye.subtract(aimed.get()).normalize().multiply(TOWARD_ATTACKER));
			}
		} else if (direct instanceof ProjectileEntity) {
			return new Vec3d(MathHelper.clamp(direct.getX(), box.minX, box.maxX),
					MathHelper.clamp(direct.getY(), box.minY, box.maxY),
					MathHelper.clamp(direct.getZ(), box.minZ, box.maxZ));
		}
		return new Vec3d(target.getX(), target.getBodyY(0.5), target.getZ());
	}
}
