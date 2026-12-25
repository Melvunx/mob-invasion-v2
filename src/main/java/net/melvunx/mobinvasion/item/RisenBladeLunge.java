package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * La Fente de la Lame du déterré, côté serveur : une <b>propulsion</b> vers l'avant qui frappe tout ce qu'elle
 * traverse, comme la lance à Élan (ou une Wind Charge dans le dos).
 *
 * <p>Le joueur n'est jamais déplacé de force : chaque tick, le serveur lui donne une vitesse horizontale et le
 * client le fait avancer avec sa propre physique. Il reste donc soumis aux murs (la Fente s'arrête au premier
 * obstacle), à la gravité (utilisée en l'air, elle ne fait pas marcher sur le vide) et aux marches. Un
 * déplacement par {@code move()} + téléportation, lui, serait une suite de sauts : c'est ce qu'on évite.
 *
 * <p>Calendrier (player_animations/risen_blade.json) : une demi-seconde de prise d'élan sur place, puis la
 * propulsion sur {@link #DASH_TICKS} ticks avec un départ et une arrivée en douceur. La direction est celle du
 * regard au début de la propulsion. Chaque entité croisée est touchée une seule fois.
 */
public final class RisenBladeLunge {
	public static final Identifier ANIMATION = MobInvasion.id("risen_blade_lunge");
	/** Prise d'élan : 0,5 s, le joueur reste maître de sa visée. */
	private static final int WINDUP_TICKS = 10;
	/** Durée de la propulsion (0,7 s), calée sur la fluidité de la lance à Élan. */
	private static final int DASH_TICKS = 14;
	private static final int LAST_TICK = WINDUP_TICKS + DASH_TICKS - 1;
	/** Marge autour du joueur où une entité est touchée, en blocs : le corps du joueur plus ce petit jeu. */
	private static final double HIT_MARGIN = 0.6;
	private static final int TICKS_PER_SECOND = 20;
	/** Gravité et traînée verticale du client en l'air, pour prolonger sa chute entre deux paquets. */
	private static final double GRAVITY = 0.08;
	private static final double AIR_DRAG = 0.98;

	private static final Map<UUID, Lunge> LUNGES = new HashMap<>();

	/** Une Fente en cours : la main, le tick serveur de départ, la direction (fixée au début de la propulsion). */
	private static final class Lunge {
		final Hand hand;
		final int startTick;
		Vec3d direction;
		/** Direction du regard avec l'inclinaison : suivie seulement sous l'eau. */
		Vec3d look;
		Vec3d lastPos;
		/** Cibles déjà touchées : chacune ne l'est qu'une fois par Fente. */
		final Set<UUID> hit = new HashSet<>();

		Lunge(Hand hand, int startTick) {
			this.hand = hand;
			this.startTick = startTick;
		}
	}

	private RisenBladeLunge() {
	}

	/** @return {@code false} si la Fente est impossible (déjà en cours, monté, spectateur). */
	public static boolean start(ServerPlayerEntity player, Hand hand) {
		if (LUNGES.containsKey(player.getUuid()) || player.hasVehicle() || player.isSpectator()) {
			return false;
		}
		ItemStack stack = player.getStackInHand(hand);
		int cooldown = (int) Math.round(Balance.LUNGE_COOLDOWN_SECONDS * TICKS_PER_SECOND);
		player.getItemCooldownManager().set(stack.getItem(), cooldown);
		LUNGES.put(player.getUuid(), new Lunge(hand, player.server.getTicks()));
		ModNetworking.playAnimation(player, ANIMATION, hand);
		return true;
	}

	public static void tick(ServerPlayerEntity player) {
		Lunge lunge = LUNGES.get(player.getUuid());
		if (lunge == null) {
			return;
		}
		int elapsed = player.server.getTicks() - lunge.startTick;
		ItemStack stack = player.getStackInHand(lunge.hand);
		if (!player.isAlive() || !(stack.getItem() instanceof RisenBladeItem) || player.hasVehicle()) {
			LUNGES.remove(player.getUuid());
			return;
		}
		if (elapsed < WINDUP_TICKS) {
			return;
		}
		if (elapsed == WINDUP_TICKS) {
			// Fin de la prise d'élan : on part dans la direction où le joueur regarde maintenant
			lunge.direction = Vec3d.fromPolar(0, player.getYaw());
			lunge.look = player.getRotationVector();
			lunge.lastPos = player.getPos();
			player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ITEM_TRIDENT_RIPTIDE_1.value(), SoundCategory.PLAYERS, 0.8F, 1.4F);
			// Une Fente use l'arme d'un point, qu'elle touche ou non
			stack.damage(1, player, LivingEntity.getSlotForHand(lunge.hand));
		}
		int index = elapsed - WINDUP_TICKS;
		// Un mur arrête la propulsion : le client ne peut plus avancer, inutile de continuer à pousser
		if (elapsed > WINDUP_TICKS && player.horizontalCollision) {
			LUNGES.remove(player.getUuid());
			return;
		}
		propel(player, lunge, index);
		strike(player, lunge, stack);
		if (elapsed >= LAST_TICK) {
			LUNGES.remove(player.getUuid());
		}
	}

	public static void forget(UUID player) {
		LUNGES.remove(player);
	}

	/**
	 * Part de la distance parcourue ce tick-ci : la courbe « smoothstep » (3t² − 2t³) accélère puis freine ; la
	 * somme des parts vaut exactement 1.
	 */
	private static double share(int index) {
		double from = (double) index / DASH_TICKS;
		double to = (double) (index + 1) / DASH_TICKS;
		return ease(to) - ease(from);
	}

	private static double ease(double t) {
		return t * t * (3 - 2 * t);
	}

	/**
	 * Vitesse voulue ce tick-ci (blocs par tick) : le joueur accélère jusqu'à mi-parcours, puis garde cette vitesse
	 * de pointe jusqu'au bout, au sol, dans l'eau comme en l'air. Aucun ralenti : après le dernier tick, c'est la
	 * friction normale du client qui le freine. La distance totale vaut donc environ 1,25 × {@code lunge_distance}.
	 */
	static double speed(int index) {
		double distance = Balance.LUNGE_DISTANCE;
		return distance * share(Math.min(index, DASH_TICKS / 2));
	}

	private static void propel(ServerPlayerEntity player, Lunge lunge, int index) {
		boolean water = player.isTouchingWater();
		double speed = speed(index);
		double vx;
		double vy;
		double vz;
		if (water) {
			// Sous l'eau : on va là où le joueur regardait, sans gravité (sinon il coule pendant l'élan)
			vx = lunge.look.x * speed;
			vy = lunge.look.y * speed;
			vz = lunge.look.z * speed;
		} else {
			vx = lunge.direction.x * speed;
			vz = lunge.direction.z * speed;
			// Le serveur ne connaît pas la vitesse verticale du joueur : on la déduit de son déplacement.
			// Le client applique la gravité (-0,08 puis traînée 0,98) APRÈS son déplacement ; sans ce pas,
			// le paquet réinitialiserait la chute à chaque tick et le joueur flotterait en l'air.
			double moved = player.getPos().y - lunge.lastPos.y;
			vy = player.isOnGround() ? 0.0 : (moved - GRAVITY) * AIR_DRAG;
		}
		lunge.lastPos = player.getPos();
		player.setVelocity(vx, vy, vz);
		player.velocityModified = true;
		// Un faux joueur (déployeur d'un autre mod, par exemple) n'a pas de connexion
		if (player.networkHandler != null) {
			player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));
		}
		// Évite les dégâts de chute d'une Fente faite en l'air
		player.fallDistance = 0;
	}

	/** Frappe les entités que le corps du joueur touche ce tick-ci (une seule fois chacune). */
	private static void strike(ServerPlayerEntity player, Lunge lunge, ItemStack stack) {
		ServerWorld world = player.getServerWorld();
		int damageLevel = ModEnchantments.level(world, ModEnchantments.LUNGE_DAMAGE, stack);
		int knockbackLevel = ModEnchantments.level(world, ModEnchantments.LUNGE_KNOCKBACK, stack);
		double knockback = Balance.LUNGE_KNOCKBACK + knockbackLevel * Balance.LUNGE_KNOCKBACK_STEP;
		float base = (float) (player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE)
				* (1.0 + damageLevel * Balance.LUNGE_DAMAGE_STEP));
		DamageSource source = player.getDamageSources().playerAttack(player);

		Box zone = player.getBoundingBox().expand(HIT_MARGIN, 0.3, HIT_MARGIN);
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, zone, candidate -> canHit(player, candidate))) {
			if (!lunge.hit.add(target.getUuid())) {
				continue;
			}
			// Tranchant, Châtiment… comptent, comme pour un coup normal
			float damage = EnchantmentHelper.getDamage(world, stack, target, source, base);
			// La couleur se lit avant le coup, comme pour une attaque normale
			HitColor color = HitColor.of(target, player, false);
			if (target.damage(source, damage)) {
				// Le recul suit la direction de la Fente, et la résistance au recul de la cible s'applique
				target.takeKnockback(knockback, -lunge.direction.x, -lunge.direction.z);
				target.velocityModified = true;
				player.onAttacking(target);
				SlashTrails.swing(world, player, ModParticles.slash(ModParticles.SLASH_SWORD, color));
				world.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
						SoundCategory.PLAYERS, 1.0F, 0.8F);
			}
		}
	}

	private static boolean canHit(PlayerEntity player, LivingEntity target) {
		return target != player && target.isAlive() && !target.isSpectator() && !(target instanceof ArmorStandEntity)
				&& target != player.getVehicle()
				&& !(target instanceof TameableEntity pet && pet.isOwner(player))
				&& !(target instanceof PlayerEntity other && !player.shouldDamagePlayer(other));
	}
}
