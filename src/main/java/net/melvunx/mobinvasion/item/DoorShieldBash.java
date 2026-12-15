package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.mob.GatekeeperEntity;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Le coup de bouclier, côté serveur : le client demande, le serveur vérifie, joue le geste et frappe au
 * quatrième tick, quand le bras est tendu.
 *
 * <p>La recharge n'utilise pas {@code ItemCooldownManager} : il empêcherait aussi de relever le bouclier. Le voile
 * sur l'icône est donc dessiné par le mod ({@code DrawContextMixin}).
 */
public final class DoorShieldBash {
	public static final Identifier ANIMATION = MobInvasion.id("door_shield_bash");
	/** Imposé par l'animation (player_animations/door_shield.json). */
	private static final int IMPACT_TICK = 4;
	/** Seul ce qui est devant, à 45° de part et d'autre du regard, peut être touché. */
	private static final double MIN_FACING = Math.cos(Math.toRadians(45));
	private static final int TICKS_PER_SECOND = 20;

	private static final Map<UUID, Pending> PENDING = new HashMap<>();
	/** Tick serveur à partir duquel chaque joueur peut recommencer. */
	private static final Map<UUID, Integer> READY_AT = new HashMap<>();

	private record Pending(Hand hand, int impactAt) {
	}

	private DoorShieldBash() {
	}

	/** Demande d'un client : on ne la croit que s'il bloque vraiment avec le bouclier et que la recharge est finie. */
	public static void start(ServerPlayerEntity player) {
		int now = player.server.getTicks();
		if (Stun.isStunned(player) || !player.isUsingItem() || !(player.getActiveItem().getItem() instanceof DoorShieldItem)
				|| now < READY_AT.getOrDefault(player.getUuid(), 0)) {
			return;
		}
		Hand hand = player.getActiveHand();
		int cooldown = (int) (ModConfig.get().doorShieldBashCooldownSeconds() * TICKS_PER_SECOND);
		READY_AT.put(player.getUuid(), now + cooldown);
		// Le client n'a que ce message pour dessiner la recharge sur l'icône
		ModNetworking.sendShieldCooldown(player, cooldown);
		PENDING.put(player.getUuid(), new Pending(hand, now + IMPACT_TICK));
		ModNetworking.playAnimation(player, ANIMATION, hand);
	}

	public static void tick(ServerPlayerEntity player) {
		Pending pending = PENDING.get(player.getUuid());
		if (pending != null && player.server.getTicks() >= pending.impactAt()) {
			PENDING.remove(player.getUuid());
			strike(player, pending.hand());
		}
	}

	public static void forget(UUID player) {
		PENDING.remove(player);
		READY_AT.remove(player);
	}

	private static void strike(ServerPlayerEntity player, Hand hand) {
		ItemStack shield = player.getStackInHand(hand);
		if (!(shield.getItem() instanceof DoorShieldItem) || !player.isAlive()) {
			return;
		}
		LivingEntity target = findTarget(player);
		if (target == null) {
			return;
		}
		ModConfig config = ModConfig.get();
		Vec3d velocity = target.getVelocity();
		if (!target.damage(player.getDamageSources().playerAttack(player), (float) config.doorShieldBashDamage())) {
			return;
		}
		int level = ModEnchantments.level(player.getWorld(), ModEnchantments.SHIELD_KNOCKBACK, shield);
		if (target instanceof GatekeeperEntity) {
			// Trop massif pour un coup de bouclier : on annule aussi le petit recul que vanilla ajoute à tout dégât.
			// Seul « Recul de bouclier » au maximum le bouge, et pas plus qu'un coup sans enchantement
			target.setVelocity(velocity);
			if (level >= ModEnchantments.MAX_SHIELD_LEVEL) {
				push(player, target, config.doorShieldBashKnockback());
			}
		} else {
			push(player, target, config.doorShieldBashKnockback() + level * config.shieldKnockbackStep());
		}
		target.velocityModified = true;
		player.onAttacking(target);
		int stunning = ModEnchantments.level(player.getWorld(), ModEnchantments.STUNNING, shield);
		Stun.tryApply(target, config.shieldStunChance() + stunning * config.stunningChanceStep(), stunning, player);
		shield.damage(config.doorShieldBashWear(), player, LivingEntity.getSlotForHand(hand));
		player.getWorld().playSound(null, target.getX(), target.getY(), target.getZ(),
				SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 0.7F);
	}

	/** {@code takeKnockback} tient compte de la résistance au recul de la cible. */
	private static void push(PlayerEntity player, LivingEntity target, double strength) {
		target.takeKnockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
	}

	/** La cible la plus proche devant le joueur, à portée de frappe et visible. */
	private static LivingEntity findTarget(ServerPlayerEntity player) {
		double range = player.getEntityInteractionRange();
		Vec3d eye = player.getEyePos();
		Vec3d look = Vec3d.fromPolar(0, player.getHeadYaw());
		LivingEntity best = null;
		double bestDistance = range * range;
		for (LivingEntity entity : player.getWorld().getEntitiesByClass(LivingEntity.class,
				player.getBoundingBox().expand(range), candidate -> canHit(player, candidate))) {
			double distance = entity.getBoundingBox().squaredMagnitude(eye);
			Vec3d toTarget = entity.getPos().subtract(player.getPos()).multiply(1, 0, 1);
			boolean inFront = toTarget.lengthSquared() < 1.0E-4 || toTarget.normalize().dotProduct(look) >= MIN_FACING;
			if (distance <= bestDistance && inFront && player.canSee(entity)) {
				best = entity;
				bestDistance = distance;
			}
		}
		return best;
	}

	private static boolean canHit(PlayerEntity player, LivingEntity target) {
		return target != player && target.isAlive() && !target.isSpectator() && !(target instanceof ArmorStandEntity)
				&& target != player.getVehicle()
				&& !(target instanceof TameableEntity pet && pet.isOwner(player))
				&& !(target instanceof PlayerEntity other && !player.shouldDamagePlayer(other));
	}
}
