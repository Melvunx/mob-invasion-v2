package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * La Fente de la Lame du déterré, côté serveur : le joueur s'élance en ligne droite et frappe tout ce qu'il
 * traverse.
 *
 * <p>Le calendrier suit l'animation (player_animations/risen_blade.json) : l'élan se fait aux ticks 2, 3 et 4
 * (un tiers de la distance à chaque fois), et l'impact a lieu au tick 4, quand le bras est tendu.
 *
 * <p>Règles de collision : l'élan est horizontal, dans la direction du regard, et passe par {@code move()} ;
 * il s'arrête donc au premier bloc plein et peut se faire en l'air. Le vide, l'eau et la lave ne l'arrêtent pas.
 */
public final class RisenBladeLunge {
	public static final Identifier ANIMATION = MobInvasion.id("risen_blade_lunge");
	private static final int FIRST_MOVE_TICK = 2;
	private static final int IMPACT_TICK = 4;
	/** Demi-largeur du couloir touché, en blocs, de chaque côté de la ligne parcourue. */
	private static final double HALF_WIDTH = 1.0;
	private static final int TICKS_PER_SECOND = 20;

	private static final Map<UUID, Lunge> LUNGES = new HashMap<>();

	/** Une Fente en cours : le départ, la direction et le tick serveur où elle a commencé. */
	private record Lunge(Hand hand, int startTick, Vec3d origin, Vec3d direction) {
	}

	private RisenBladeLunge() {
	}

	/** @return {@code false} si la Fente est impossible (déjà en cours, monté, regard vertical). */
	public static boolean start(ServerPlayerEntity player, Hand hand) {
		if (LUNGES.containsKey(player.getUuid()) || player.hasVehicle() || player.isSpectator()) {
			return false;
		}
		Vec3d direction = Vec3d.fromPolar(0, player.getYaw());
		ItemStack stack = player.getStackInHand(hand);
		int cooldown = (int) Math.round(ModConfig.get().lungeCooldownSeconds() * TICKS_PER_SECOND);
		player.getItemCooldownManager().set(stack.getItem(), cooldown);
		LUNGES.put(player.getUuid(), new Lunge(hand, player.server.getTicks(), player.getPos(), direction));
		ModNetworking.playAnimation(player, ANIMATION, hand);
		player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ITEM_TRIDENT_RIPTIDE_1.value(), SoundCategory.PLAYERS, 0.8F, 1.4F);
		return true;
	}

	public static void tick(ServerPlayerEntity player) {
		Lunge lunge = LUNGES.get(player.getUuid());
		if (lunge == null) {
			return;
		}
		int elapsed = player.server.getTicks() - lunge.startTick();
		if (!player.isAlive() || !(player.getStackInHand(lunge.hand()).getItem() instanceof RisenBladeItem)) {
			LUNGES.remove(player.getUuid());
			return;
		}
		if (elapsed >= FIRST_MOVE_TICK && elapsed <= IMPACT_TICK) {
			step(player, lunge);
		}
		if (elapsed >= IMPACT_TICK) {
			LUNGES.remove(player.getUuid());
			strike(player, lunge);
		}
	}

	public static void forget(UUID player) {
		LUNGES.remove(player);
	}

	/** Un tiers de la distance : {@code move} gère les murs, puis le client est replacé à la position du serveur. */
	private static void step(ServerPlayerEntity player, Lunge lunge) {
		double distance = ModConfig.get().lungeDistance() / (IMPACT_TICK - FIRST_MOVE_TICK + 1);
		player.move(MovementType.SELF, lunge.direction().multiply(distance));
		// Un faux joueur (déployeur d'un autre mod, par exemple) n'a pas de connexion à resynchroniser
		if (player.networkHandler != null) {
			player.networkHandler.requestTeleport(player.getX(), player.getY(), player.getZ(), player.getYaw(),
					player.getPitch());
		}
		// Évite les dégâts de chute d'un élan fait en l'air, puis terminé au sol plus bas
		player.fallDistance = 0;
	}

	private static void strike(ServerPlayerEntity player, Lunge lunge) {
		ItemStack stack = player.getStackInHand(lunge.hand());
		ServerWorld world = player.getServerWorld();
		Vec3d from = lunge.origin();
		Vec3d to = player.getPos();
		ModConfig config = ModConfig.get();
		int damageLevel = ModEnchantments.level(world, ModEnchantments.LUNGE_DAMAGE, stack);
		int knockbackLevel = ModEnchantments.level(world, ModEnchantments.LUNGE_KNOCKBACK, stack);
		double knockback = config.lungeKnockback() + knockbackLevel * config.lungeKnockbackStep();
		float base = (float) (player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE)
				* (1.0 + damageLevel * config.lungeDamageStep()));
		DamageSource source = player.getDamageSources().playerAttack(player);

		Box path = new Box(from, to).expand(HALF_WIDTH, 0.5, HALF_WIDTH);
		int hits = 0;
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, path, candidate -> canHit(player, candidate))) {
			if (distanceToPath(target, from, to) > HALF_WIDTH + target.getWidth() / 2) {
				continue;
			}
			// Tranchant, Châtiment… comptent, comme pour un coup normal
			float damage = EnchantmentHelper.getDamage(world, stack, target, source, base);
			if (target.damage(source, damage)) {
				// Le recul suit la direction de l'élan, et la résistance au recul de la cible s'applique
				target.takeKnockback(knockback, -lunge.direction().x, -lunge.direction().z);
				target.velocityModified = true;
				player.onAttacking(target);
				hits++;
			}
		}
		world.spawnParticles(ParticleTypes.SWEEP_ATTACK, to.x, to.y + 1.0, to.z, 1, 0, 0, 0, 0);
		world.playSound(null, to.x, to.y, to.z, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.8F);
		// Une Fente use l'arme d'un point, qu'elle touche ou non
		stack.damage(1, player, LivingEntity.getSlotForHand(lunge.hand()));
	}

	/** Distance horizontale entre le centre de la cible et le segment parcouru. */
	private static double distanceToPath(LivingEntity target, Vec3d from, Vec3d to) {
		double dx = to.x - from.x;
		double dz = to.z - from.z;
		double lengthSquared = dx * dx + dz * dz;
		double t = lengthSquared < 1.0E-6 ? 0
				: Math.max(0, Math.min(1, ((target.getX() - from.x) * dx + (target.getZ() - from.z) * dz) / lengthSquared));
		return Math.hypot(target.getX() - (from.x + t * dx), target.getZ() - (from.z + t * dz));
	}

	private static boolean canHit(PlayerEntity player, LivingEntity target) {
		return target != player && target.isAlive() && !target.isSpectator() && !(target instanceof ArmorStandEntity)
				&& target != player.getVehicle()
				&& !(target instanceof TameableEntity pet && pet.isOwner(player))
				&& !(target instanceof PlayerEntity other && !player.shouldDamagePlayer(other));
	}
}
