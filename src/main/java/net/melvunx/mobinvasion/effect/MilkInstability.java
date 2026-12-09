package net.melvunx.mobinvasion.effect;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

/** Effet du lait sur l'instabilité dimensionnelle : il la raccourcit au lieu de l'effacer. */
public final class MilkInstability {
	private MilkInstability() {
	}

	/**
	 * Remplace {@code LivingEntity#clearStatusEffects} dans {@code MilkBucketItem#finishUsing}.
	 * Le lait garde son effet vanilla sur tous les autres effets ; seule l'instabilité est reposée
	 * avec une durée divisée par {@code instability_milk_divisor}.
	 *
	 * @return comme la méthode vanilla : vrai si au moins un effet a été retiré
	 */
	public static boolean clearKeepingInstability(LivingEntity entity) {
		StatusEffectInstance instability = entity.getStatusEffect(ModEffects.DIMENSIONAL_INSTABILITY);
		boolean cleared = entity.clearStatusEffects();
		if (instability == null) {
			return cleared;
		}
		int duration = instability.getDuration() / ModConfig.get().instabilityMilkDivisor();
		// Durée infinie (-1) ou réduite à rien : rien à reposer
		if (duration > 0) {
			entity.addStatusEffect(new StatusEffectInstance(instability.getEffectType(), duration,
					instability.getAmplifier(), instability.isAmbient(), instability.shouldShowParticles(),
					instability.shouldShowIcon()));
		}
		return cleared;
	}
}
