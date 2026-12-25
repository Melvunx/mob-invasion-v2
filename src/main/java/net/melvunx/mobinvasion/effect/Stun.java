package net.melvunx.mobinvasion.effect;

import net.melvunx.mobinvasion.boss.PortalBoss;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.mixin.MobEntityAccessor;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** Règles de l'étourdissement, côté serveur : qui peut l'être, combien de temps et ce que ça interrompt. */
public final class Stun {
	static final int SYNC_INTERVAL_TICKS = 4;
	/** Un peu plus que l'intervalle : les étoiles ne clignotent pas, et partent vite si l'effet est retiré. */
	private static final int SYNC_DURATION_TICKS = 6;
	private static final int TICKS_PER_SECOND = 20;
	/** Durée minimale d'un étourdissement une fois les protections déduites : il garde un sens. */
	private static final double MIN_SECONDS = 0.25;

	/** Tick serveur avant lequel une entité ne peut pas être étourdie à nouveau. */
	private static final Map<UUID, Integer> IMMUNE_UNTIL = new HashMap<>();

	/** La cible qui, le temps d'un coup, ne subit pas le bonus de dégâts bien qu'elle soit étourdie. */
	private static LivingEntity bonusSkipped;

	private Stun() {
	}

	/** Le prochain coup sur cette cible est-il augmenté ? */
	public static boolean hasDamageBonus(LivingEntity entity) {
		return isStunned(entity) && entity != bonusSkipped;
	}

	/** Porte un coup qui ne profite pas de l'étourdissement de la cible. */
	public static boolean withoutBonus(LivingEntity target, BooleanSupplier hit) {
		bonusSkipped = target;
		try {
			return hit.getAsBoolean();
		} finally {
			bonusSkipped = null;
		}
	}

	public static boolean isStunned(LivingEntity entity) {
		return entity.hasStatusEffect(ModEffects.STUN);
	}

	/**
	 * Tire l'étourdissement ; à appeler après un coup qui a porté, pour qu'il ne profite pas du bonus.
	 *
	 * @param level niveau de l'enchantement Étourdissement de l'arme (0 sans), qui allonge la durée
	 */
	public static void tryApply(LivingEntity target, double chance, int level, @Nullable Entity source) {
		ModConfig config = ModConfig.get();
		boolean player = target instanceof PlayerEntity;
		double seconds = (player ? config.stunPlayerSeconds() : config.stunMobSeconds())
				+ level * (player ? config.stunningPlayerSecondsStep() : config.stunningMobSecondsStep());
		tryApplySeconds(target, chance, seconds, source);
	}

	/** Comme {@link #tryApply}, avec une durée imposée par l'appelant (pelles vanilla : elle dépend du matériau). */
	public static void tryApplySeconds(LivingEntity target, double chance, double seconds, @Nullable Entity source) {
		// Le casque protège : chance réduite avant le tirage, durée raccourcie après (mais jamais en dessous du plancher)
		if (!canBeStunned(target) || target.getRandom().nextDouble() >= chance * StunHelmet.chanceFactor(target)) {
			return;
		}
		ModConfig config = ModConfig.get();
		seconds = Math.max(MIN_SECONDS, seconds - StunHelmet.secondsRemoved(target));
		// Les boss du mod résistent : deux fois moins longtemps
		if (target instanceof PortalBoss) {
			seconds /= 2;
		}
		int ticks = (int) Math.round(seconds * TICKS_PER_SECOND);
		if (ticks <= 0) {
			return;
		}
		int now = target.getServer().getTicks();
		IMMUNE_UNTIL.values().removeIf(until -> until <= now);
		IMMUNE_UNTIL.put(target.getUuid(), now + ticks + (int) (config.stunImmunitySeconds() * TICKS_PER_SECOND));
		// Sans particules : les étoiles les remplacent
		target.addStatusEffect(new StatusEffectInstance(ModEffects.STUN, ticks, 0, false, false, true), source);
		coolHead(target, ticks);
	}

	/**
	 * Enchantement Tête froide sur le casque : Vitesse pendant l'étourdissement (sans effet, la cible est immobile) puis
	 * quelques secondes après, pour reprendre l'avantage.
	 */
	private static void coolHead(LivingEntity target, int stunTicks) {
		int level = ModEnchantments.level(target.getWorld(), ModEnchantments.COOL_HEAD, target.getEquippedStack(EquipmentSlot.HEAD));
		if (level <= 0) {
			return;
		}
		ModConfig config = ModConfig.get();
		double seconds = config.coolHeadSpeedSeconds() + (level - 1) * config.coolHeadSpeedSecondsStep();
		target.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, stunTicks + (int) Math.round(seconds * TICKS_PER_SECOND), 0));
	}

	public static void reset() {
		IMMUNE_UNTIL.clear();
	}

	private static boolean canBeStunned(LivingEntity target) {
		if (!target.isAlive() || target.isSpectator() || target instanceof ArmorStandEntity
				|| target instanceof WardenEntity || target instanceof WitherEntity
				|| target instanceof EnderDragonEntity || isStunned(target)
				|| target instanceof PlayerEntity player && player.getAbilities().invulnerable) {
			return false;
		}
		return target.getServer() != null && target.getServer().getTicks() >= IMMUNE_UNTIL.getOrDefault(target.getUuid(), 0);
	}

	/** Coupe tout ce que l'entité était en train de faire. */
	static void interrupt(LivingEntity entity) {
		entity.stopUsingItem();
		if (entity instanceof MobEntity mob) {
			// stop() de chaque objectif en cours remet son état à zéro (aspiration, minage, sort…)
			((MobEntityAccessor) mob).mobInvasion$goalSelector().getGoals().forEach(goal -> {
				if (goal.isRunning()) {
					goal.stop();
				}
			});
			mob.getNavigation().stop();
		}
		if (entity instanceof Interruptible interruptible) {
			interruptible.interrupt();
		}
		if (entity instanceof CreeperEntity creeper) {
			creeper.setFuseSpeed(-1);
		}
		// Le calmar avance tout seul d'après ce vecteur, même sans IA : on l'annule, il en reprendra un après
		if (entity instanceof SquidEntity squid) {
			squid.setSwimmingVector(0, 0, 0);
		}
		sync(entity);
	}

	static void sync(LivingEntity entity) {
		ModNetworking.sendStun(entity, SYNC_DURATION_TICKS);
	}
}
