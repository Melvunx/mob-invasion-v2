package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Le Tourbillon de la Hache du déterré, côté serveur : une charge d'une seconde, puis une rotation qui frappe
 * tout ce qui est autour du joueur, sur 360°.
 *
 * <p>Les noms d'animation sont ceux de player_animations/risen_axe.json, et c'est aussi la ligne de temps du
 * client en première personne : il n'a que ces messages pour savoir où en est le geste.
 *
 * <p>On joue {@code whirl_start}, puis la boucle ({@code whirl_loop}, 0,44 s = un tour) autant de fois que de
 * tours, puis {@code whirl_end} : un coup par tour, et le recul seulement au dernier, sinon la cible serait
 * repoussée hors de portée dès le premier tour. Le nombre de tours est {@code whirl_base_turns} (2 par défaut)
 * plus un par niveau de Tourbillon prolongé. Avec Tornade (un tour de plus que la base), le recul du coup est
 * coupé, les mobs hostiles sont attirés et font le tour du joueur pendant toute la rotation, puis une rafale
 * finale les repousse, sans dégâts.
 */
public final class RisenAxeWhirl {
	public static final Identifier CHARGE = MobInvasion.id("risen_axe_charge");
	public static final Identifier WHIRL_START = MobInvasion.id("risen_axe_whirl_start");
	public static final Identifier WHIRL_LOOP = MobInvasion.id("risen_axe_whirl_loop");
	public static final Identifier WHIRL_END = MobInvasion.id("risen_axe_whirl_end");
	/** Message spécial : coupe le geste en cours (charge relâchée trop tôt). */
	public static final Identifier STOP = MobInvasion.id("stop_gesture");

	/** Durée de l'animation de charge (1,0 s). */
	public static final int CHARGE_TICKS = 20;
	/** Un tour de boucle : 0,44 s, soit 8,8 ticks. */
	private static final double LOOP_TICKS = 8.8;
	/** Entrée de la boucle : 0,11 s. */
	private static final double START_TICKS = 2.2;
	/** Sortie : 0,33 s. */
	private static final int END_TICKS = 7;
	/** Un tour de Tornade de plus que la base : l'attraction a besoin de durer pour se voir. */
	private static final int TORNADO_EXTRA_TURNS = 1;
	/** Écart vertical (blocs) dans lequel la Tornade attire un mob. */
	private static final double PULL_HEIGHT = 2.0;
	/** Part de l'écart à l'orbite corrigée à chaque tick, pour ne pas osciller autour du rayon voulu. */
	private static final double ORBIT_CORRECTION = 0.5;
	private static final int TICKS_PER_SECOND = 20;

	private static final Map<UUID, Whirl> WHIRLS = new HashMap<>();

	/** Un Tourbillon en cours : nombre de tours de boucle et présence de Tornade. */
	private record Whirl(Hand hand, int startTick, int loops, boolean tornado) {
	}

	private RisenAxeWhirl() {
	}

	public static boolean isWhirling(ServerPlayerEntity player) {
		return WHIRLS.containsKey(player.getUuid());
	}

	public static void startCharge(ServerPlayerEntity player, Hand hand) {
		ModNetworking.playAnimation(player, CHARGE, hand);
	}

	public static void cancelCharge(ServerPlayerEntity player, Hand hand) {
		ModNetworking.playAnimation(player, STOP, hand);
	}

	/** La charge est finie : recharge, usure, et le geste commence. */
	public static void begin(ServerPlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		ServerWorld world = player.getServerWorld();
		ModConfig config = ModConfig.get();
		int durationLevel = ModEnchantments.level(world, ModEnchantments.WHIRL_DURATION, stack);
		boolean tornado = ModEnchantments.level(world, ModEnchantments.WHIRL_TORNADO, stack) > 0;
		// Base + un tour par niveau de Tourbillon prolongé (2, 3 puis 4 tours) ; la Tornade ajoute un tour
		int loops = config.whirlBaseTurns() + durationLevel + (tornado ? TORNADO_EXTRA_TURNS : 0);
		WHIRLS.put(player.getUuid(), new Whirl(hand, player.server.getTicks(), loops, tornado));
		player.getItemCooldownManager().set(stack.getItem(),
				(int) Math.round(config.whirlCooldownSeconds() * TICKS_PER_SECOND));
		stack.damage(config.whirlWear(), player, LivingEntity.getSlotForHand(hand));
		ModNetworking.playAnimation(player, WHIRL_START, hand);
		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_TRIDENT_RIPTIDE_2.value(),
				SoundCategory.PLAYERS, 0.8F, 1.2F);
	}

	public static void tick(ServerPlayerEntity player) {
		Whirl whirl = WHIRLS.get(player.getUuid());
		if (whirl == null) {
			return;
		}
		if (!player.isAlive() || Stun.isStunned(player)
				|| !(player.getStackInHand(whirl.hand()).getItem() instanceof RisenAxeItem)) {
			WHIRLS.remove(player.getUuid());
			return;
		}
		int elapsed = player.server.getTicks() - whirl.startTick();
		// La boucle prend le relais dès la fin de l'entrée ; chaque tour frappe en son milieu
		if (elapsed == Math.round(START_TICKS)) {
			ModNetworking.playAnimation(player, WHIRL_LOOP, whirl.hand());
		}
		for (int turn = 0; turn < whirl.loops(); turn++) {
			if (elapsed == Math.round(START_TICKS + LOOP_TICKS * (turn + 0.5))) {
				strike(player, whirl, turn == whirl.loops() - 1);
			}
		}
		int endAt = (int) Math.round(START_TICKS + LOOP_TICKS * whirl.loops());
		if (elapsed == endAt) {
			ModNetworking.playAnimation(player, WHIRL_END, whirl.hand());
		}
		int finish = endAt + END_TICKS;
		if (whirl.tornado()) {
			pull(player, elapsed);
		}
		if (elapsed >= finish) {
			WHIRLS.remove(player.getUuid());
			if (whirl.tornado()) {
				gust(player);
			}
		}
	}

	public static void forget(UUID player) {
		WHIRLS.remove(player);
	}

	/** Un tour : tout ce qui est dans le rayon prend des dégâts, et du recul si c'est le dernier tour sans Tornade. */
	private static void strike(ServerPlayerEntity player, Whirl whirl, boolean last) {
		ItemStack stack = player.getStackInHand(whirl.hand());
		ServerWorld world = player.getServerWorld();
		ModConfig config = ModConfig.get();
		double radius = config.whirlRadius();
		float base = (float) (player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE)
				* config.whirlDamageMultiplier());
		DamageSource source = player.getDamageSources().playerAttack(player);
		Box area = player.getBoundingBox().expand(radius, 0.5, radius);
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, candidate -> canHit(player, candidate))) {
			if (target.squaredDistanceTo(player.getX(), target.getY(), player.getZ())
					> Math.pow(radius + target.getWidth() / 2, 2)) {
				continue;
			}
			// Tranchant, Châtiment… comptent, comme pour un coup normal
			float damage = EnchantmentHelper.getDamage(world, stack, target, source, base);
			// Les tours se suivent à moins d'une demi-seconde : sans cela, l'invulnérabilité de vanilla après un
			// coup (10 ticks) en annulerait un sur deux
			target.timeUntilRegen = 0;
			// Vanilla pousse un peu à chaque coup : on rend la vitesse d'avant, pour que le recul soit celui qu'on décide
			Vec3d velocity = target.getVelocity();
			if (target.damage(source, damage)) {
				target.setVelocity(velocity);
				if (last && !whirl.tornado()) {
					// Loin du joueur, dans toutes les directions : la résistance au recul de la cible s'applique
					target.takeKnockback(config.whirlKnockback(), player.getX() - target.getX(), player.getZ() - target.getZ());
				}
				target.velocityModified = true;
				player.onAttacking(target);
			}
		}
		world.spawnParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getBodyY(0.5), player.getZ(), 1, 0, 0, 0, 0);
		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
				SoundCategory.PLAYERS, 1.0F, 0.7F);
	}

	/**
	 * Attraction de la Tornade, à chaque tick : les mobs hostiles proches sont ramenés vers un cercle autour du
	 * joueur (rayon {@code tornado_orbit_radius}) et y tournent, comme pris dans un tourbillon. Le cercle reste
	 * au-delà de l'allonge d'attaque des mobs : ils sont gardés à portée des coups sans toucher le joueur.
	 *
	 * <p>On fixe la vitesse horizontale du mob (comme un recul) et on garde sa vitesse verticale, pour que la
	 * gravité et les sauts continuent de fonctionner.
	 */
	private static void pull(ServerPlayerEntity player, int elapsed) {
		ServerWorld world = player.getServerWorld();
		ModConfig config = ModConfig.get();
		double radius = config.tornadoRadius();
		double orbit = config.tornadoOrbitRadius();
		double speed = config.tornadoPullSpeed();
		Box area = player.getBoundingBox().expand(radius, PULL_HEIGHT, radius);
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area,
				candidate -> candidate instanceof Monster && candidate.isAlive() && !candidate.isSpectator())) {
			double dx = target.getX() - player.getX();
			double dz = target.getZ() - player.getZ();
			double distance = Math.sqrt(dx * dx + dz * dz);
			if (distance > radius + target.getWidth() / 2) {
				continue;
			}
			if (distance < 1.0E-3) {
				// Pile sur le joueur : on choisit une direction pour pouvoir le sortir de là
				dx = 1;
				dz = 0;
				distance = 1;
			}
			double nx = dx / distance;
			double nz = dz / distance;
			// Composante qui ramène vers l'orbite (vers l'intérieur si trop loin, vers l'extérieur si trop près)
			double radial = MathHelper.clamp((orbit - distance) * ORBIT_CORRECTION, -speed, speed);
			Vec3d velocity = target.getVelocity();
			// (-nz, nx) est la tangente : le mob tourne autour du joueur
			target.setVelocity(-nz * speed + nx * radial, velocity.y, nx * speed + nz * radial);
			target.velocityModified = true;
		}
		if (elapsed % 2 == 0) {
			double angle = elapsed * 0.7;
			for (int i = 0; i < 3; i++) {
				double a = angle + i * 2 * Math.PI / 3;
				world.spawnParticles(ParticleTypes.CLOUD, player.getX() + Math.cos(a) * orbit,
						player.getY() + 0.2 + i * 0.5, player.getZ() + Math.sin(a) * orbit, 1, 0.1, 0.1, 0.1, 0.02);
			}
		}
	}

	/**
	 * Rafale de fin (Tornade), à la façon de la charge de vent : repousse seulement les mobs hostiles, sans leur
	 * faire de dégâts. Le lanceur et les autres joueurs ne sont jamais touchés (un joueur n'est pas un
	 * {@link Monster}).
	 */
	private static void gust(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		ModConfig config = ModConfig.get();
		double radius = config.tornadoRadius();
		Box area = player.getBoundingBox().expand(radius);
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area,
				candidate -> candidate instanceof Monster && candidate.isAlive() && !candidate.isSpectator())) {
			if (target.squaredDistanceTo(player) > Math.pow(radius + target.getWidth() / 2, 2)) {
				continue;
			}
			target.takeKnockback(config.tornadoKnockback(), player.getX() - target.getX(), player.getZ() - target.getZ());
			target.velocityModified = true;
		}
		world.spawnParticles(ParticleTypes.GUST_EMITTER_LARGE, player.getX(), player.getBodyY(0.5), player.getZ(), 1, 0, 0, 0, 0);
		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST.value(),
				SoundCategory.PLAYERS, 1.0F, 1.0F);
	}

	private static boolean canHit(PlayerEntity player, LivingEntity target) {
		return target != player && target.isAlive() && !target.isSpectator() && !(target instanceof ArmorStandEntity)
				&& target != player.getVehicle()
				&& !(target instanceof TameableEntity pet && pet.isOwner(player))
				&& !(target instanceof PlayerEntity other && !player.shouldDamagePlayer(other));
	}
}
