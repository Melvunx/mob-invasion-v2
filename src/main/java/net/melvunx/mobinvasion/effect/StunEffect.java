package net.melvunx.mobinvasion.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * Étourdissement : l'entité ne bouge plus, n'agit plus et encaisse plus fort. Les règles sont dans {@link Stun} ;
 * cette classe ne fait que prévenir les clients, qui ne connaissent pas les effets des autres entités.
 */
public class StunEffect extends StatusEffect {
	private static final int COLOR = 0xFFD83D;

	public StunEffect() {
		super(StatusEffectCategory.HARMFUL, COLOR);
	}

	/** Appelée quand l'effet arrive, quelle qu'en soit la source (bouclier, Garde-porte, commande). */
	@Override
	public void onApplied(LivingEntity entity, int amplifier) {
		if (!entity.getWorld().isClient()) {
			Stun.interrupt(entity);
		}
	}

	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return duration % Stun.SYNC_INTERVAL_TICKS == 0;
	}

	@Override
	public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
		if (!entity.getWorld().isClient()) {
			Stun.sync(entity);
		}
		return true;
	}
}
