package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * La foreuse en marche, côté serveur : tant que la touche d'attaque est tenue, elle ralentit son porteur et
 * blesse par petits coups ce qui est devant sa pointe.
 */
public final class DrillWork {
	/**
	 * Malus de vitesse. Le jeu synchronise les attributs avec tous les clients : sa présence leur sert aussi à savoir
	 * quelles foreuses tournent.
	 */
	public static final Identifier SLOWDOWN_ID = MobInvasion.id("drill_weight");

	/** Marge autour d'une hitbox pour considérer qu'elle est visée. */
	private static final double AIM_MARGIN = 0.3;
	/** Au combat, la foreuse perd un point de durabilité par seconde, quel que soit le nombre de cibles. */
	private static final int WEAR_INTERVAL_TICKS = 20;
	private static final float EXHAUSTION_PER_HIT = 0.05F;

	/** Joueurs qui tiennent la touche d'attaque (lu et écrit par le seul thread serveur). */
	private static final Set<UUID> PRESSING = new HashSet<>();

	private DrillWork() {
	}

	public static void setPressing(PlayerEntity player, boolean pressing) {
		if (pressing) {
			PRESSING.add(player.getUuid());
		} else {
			PRESSING.remove(player.getUuid());
		}
	}

	public static void forget(UUID player) {
		PRESSING.remove(player);
		DrillEquip.forget(player);
	}

	/** Le coup unique de vanilla est remplacé par les coups répétés : sinon les deux s'ajouteraient. */
	public static boolean replacesAttack(PlayerEntity player, Entity target) {
		return !player.isSpectator() && isDrillHeld(player)
				&& target instanceof LivingEntity && !(target instanceof ArmorStandEntity);
	}

	public static void tick(ServerPlayerEntity player) {
		// L'envie de forer est mémorisée même sans foreuse en main : le changement d'objet arrive au serveur
		// après le paquet de la touche.
		DrillEquip.tick(player);
		boolean working = PRESSING.contains(player.getUuid()) && !Stun.isStunned(player)
				&& player.isAlive() && !player.isSpectator() && !player.isUsingItem() && isDrillHeld(player)
				&& !DrillEquip.isDrawing(player);
		ModConfig config = ModConfig.get();
		int servos = ModEnchantments.level(ModEnchantments.DRILL_SERVOS, player.getMainHandStack());
		applyWeight(player, working, Math.max(0, Balance.DRILL_SLOWDOWN - servos * Balance.DRILL_SERVOS_STEP));
		if (working && player.age % Balance.DRILL_HIT_INTERVAL_TICKS == 0) {
			strike(player, config);
		}
	}

	private static boolean isDrillHeld(PlayerEntity player) {
		return player.getMainHandStack().getItem() instanceof PortableDrillItem;
	}

	private static void applyWeight(ServerPlayerEntity player, boolean working, double slowdown) {
		EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed == null) {
			return;
		}
		EntityAttributeModifier current = speed.getModifier(SLOWDOWN_ID);
		if (working && current != null && current.value() == -slowdown) {
			return;
		}
		// Arrêt, ou passage à une foreuse enchantée autrement : on repart de zéro
		speed.removeModifier(SLOWDOWN_ID);
		if (working) {
			speed.addTemporaryModifier(new EntityAttributeModifier(
					SLOWDOWN_ID, -slowdown, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	private static void strike(ServerPlayerEntity player, ModConfig config) {
		ServerWorld world = player.getServerWorld();
		boolean touched = false;
		int piercing = ModEnchantments.level(ModEnchantments.DRILL_PIERCING, player.getMainHandStack());
		float damage = (float) (Balance.DRILL_DAMAGE + piercing * Balance.DRILL_PIERCING_STEP);
		for (LivingEntity target : targets(player, config)) {
			Vec3d velocity = target.getVelocity();
			// Sans cela, les 10 ticks d'invulnérabilité après un coup avaleraient un coup sur deux
			target.timeUntilRegen = 0;
			if (!target.damage(player.getDamageSources().playerAttack(player), damage)) {
				continue;
			}
			touched = true;
			player.onAttacking(target);
			// Le recul vanilla enverrait la cible hors de portée au premier coup : on le remplace par le nôtre
			target.setVelocity(velocity);
			if (Balance.DRILL_KNOCKBACK > 0) {
				target.takeKnockback(Balance.DRILL_KNOCKBACK, player.getX() - target.getX(), player.getZ() - target.getZ());
			}
			target.velocityModified = true;
			world.spawnParticles(ParticleTypes.CRIT, target.getX(), target.getBodyY(0.6), target.getZ(),
					4, 0.2, 0.2, 0.2, 0.2);
		}
		if (touched) {
			player.addExhaustion(EXHAUSTION_PER_HIT);
			if (player.age % WEAR_INTERVAL_TICKS < Balance.DRILL_HIT_INTERVAL_TICKS) {
				player.getMainHandStack().damage(1, player, EquipmentSlot.MAINHAND);
			}
		}
	}

	/** La créature visée (quelle qu'elle soit), puis les monstres les plus proches dans le cône devant le joueur. */
	private static List<LivingEntity> targets(ServerPlayerEntity player, ModConfig config) {
		// La pointe porte un peu moins loin qu'une épée
		double reach = Math.max(0, player.getEntityInteractionRange() - Balance.DRILL_RANGE_REDUCTION);
		double coneCos = Math.cos(Math.toRadians(Balance.DRILL_CONE_ANGLE));
		Vec3d eye = player.getEyePos();
		Vec3d look = player.getRotationVec(1.0F);
		Vec3d end = eye.add(look.multiply(reach));
		List<LivingEntity> inReach = new ArrayList<>(player.getServerWorld().getEntitiesByClass(
				LivingEntity.class, player.getBoundingBox().expand(reach + 1),
				entity -> entity != player && entity.isAlive() && !entity.isSpectator()
						&& !(entity instanceof ArmorStandEntity)
						&& entity.getBoundingBox().squaredMagnitude(eye) <= reach * reach
						&& player.canSee(entity)));
		inReach.sort(Comparator.comparingDouble(entity -> entity.getBoundingBox().squaredMagnitude(eye)));

		List<LivingEntity> targets = new ArrayList<>();
		for (LivingEntity entity : inReach) {
			Box box = entity.getBoundingBox().expand(AIM_MARGIN);
			if (box.contains(eye) || box.raycast(eye, end).isPresent()) {
				targets.add(entity);
				break;
			}
		}
		for (LivingEntity entity : inReach) {
			if (targets.size() >= Balance.DRILL_MAX_TARGETS) {
				break;
			}
			if (entity instanceof Monster && !targets.contains(entity) && isInCone(entity, eye, look, coneCos)) {
				targets.add(entity);
			}
		}
		return targets;
	}

	private static boolean isInCone(LivingEntity entity, Vec3d eye, Vec3d look, double coneCos) {
		Box box = entity.getBoundingBox();
		// Point de la cible à la hauteur la plus proche des yeux : un petit mob tout près reste dans le cône
		Vec3d point = new Vec3d(entity.getX(), MathHelper.clamp(eye.y, box.minY, box.maxY), entity.getZ());
		return point.subtract(eye).normalize().dotProduct(look) >= coneCos;
	}
}
