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
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * Particule « coup bonus », pour <b>toute</b> source de dégâts (épée, poings, flèche, feu, explosion…), même si le
 * coup tue la cible. Elle apparaît au milieu du corps de la cible.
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
	private static final float[] YELLOW = {1.0F, 0.816F, 0.251F};
	private static final float[] BLUE = {0.251F, 0.627F, 1.0F};
	private static final float[] RED = {1.0F, 0.251F, 0.188F};
	private static final float[] ORANGE = {1.0F, 0.6F, 0.15F};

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
			spawn((ServerWorld) player.getWorld(), hitPoint(living), ORANGE);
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
		float[] color;
		if (stunned && finisher) {
			color = RED;
		} else if (stunned) {
			color = YELLOW;
		} else if (finisher) {
			color = BLUE;
		} else {
			return;
		}
		spawn(world, hitPoint(target), color);
	}

	/** Milieu du corps de la cible. */
	private static Vec3d hitPoint(LivingEntity target) {
		return new Vec3d(target.getX(), target.getBodyY(0.5), target.getZ());
	}

	private static void spawn(ServerWorld world, Vec3d pos, float[] color) {
		// Nombre 0 : le « décalage » est lu comme la vitesse par le client, qui y trouve la couleur
		world.spawnParticles(ModParticles.BONUS_HIT, pos.x, pos.y, pos.z, 0, color[0], color[1], color[2], 1.0);
	}
}
