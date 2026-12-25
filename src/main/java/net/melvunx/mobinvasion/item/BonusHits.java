package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Particule « coup bonus », pour <b>toute</b> source de dégâts (épée, poings, flèche, feu, explosion…), même si le
 * coup tue la cible. Elle apparaît là où le coup touche : le point visé
 * pour un coup porté par un joueur, le point d'impact pour un projectile, le milieu du corps sinon.
 * <ul>
 *   <li>jaune : la cible est étourdie, elle encaisse plus fort ;</li>
 *   <li>bleu : la cible est ralentie et le joueur frappe lui-même avec Coup de grâce en main ;</li>
 *   <li>rouge : étourdie <i>et</i> Coup de grâce ;</li>
 *   <li>orange : coup critique du joueur.</li>
 * </ul>
 *
 * <p>Trois entrées, car Fabric sépare les cas : {@code AFTER_DAMAGE} ne tombe pas si la cible meurt (d'où
 * {@code AFTER_DEATH}), et aucun événement ne dit qu'un coup est critique (d'où un mixin sur
 * {@code PlayerEntity#addCritParticles}, appelé par le jeu seulement pour un coup critique). Sur NeoForge, ce
 * seraient {@code LivingDamageEvent.Post}, {@code LivingDeathEvent} et {@code CriticalHitEvent}.
 */
public final class BonusHits {
	/** Portée du rayon de visée, au-delà de l'allonge du joueur pour ne pas manquer un coup limite. */
	private static final double AIM_RANGE = 6.0;
	/** Recul vers l'attaquant, pour que la particule ne soit pas à moitié dans le corps. */
	private static final double TOWARD_ATTACKER = 0.15;

	private BonusHits() {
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

	/** Appelé par le jeu pour un coup critique d'un joueur. */
	public static void onCrit(ServerPlayerEntity player, Entity target) {
		if (target instanceof LivingEntity living && enabledFor(living)) {
			spawn((ServerWorld) player.getWorld(), ModParticles.BONUS_HIT, hitPoint(living, player));
		}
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
		ServerWorld world = (ServerWorld) target.getWorld();
		boolean stunned = Stun.hasDamageBonus(target);
		boolean finisher = false;
		// Coup de grâce ne joue que si le joueur frappe lui-même avec l'objet enchanté
		if (source.getAttacker() instanceof ServerPlayerEntity player && source.getSource() == player) {
			ItemStack stack = player.getMainHandStack();
			finisher = ModEnchantments.level(world, ModEnchantments.FINISHER, stack) > 0
					&& (stunned || target.hasStatusEffect(StatusEffects.SLOWNESS));
		}
		SimpleParticleType particle;
		if (stunned && finisher) {
			particle = ModParticles.BONUS_HIT_RED;
		} else if (stunned) {
			particle = ModParticles.BONUS_HIT_YELLOW;
		} else if (finisher) {
			particle = ModParticles.BONUS_HIT_BLUE;
		} else {
			return;
		}
		spawn(world, particle, hitPoint(target, source.getSource()));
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
