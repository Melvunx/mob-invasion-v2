package net.melvunx.mobinvasion.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * Instabilité dimensionnelle : tant qu'elle dure, aucune téléportation volontaire n'est possible.
 * L'effet ne fait rien par lui-même : les objets de téléportation le consultent.
 * La classe n'existe que parce que le constructeur de {@link StatusEffect} est protégé.
 */
public class DimensionalInstabilityEffect extends StatusEffect {
	private static final int COLOR = 0x7A2FD0;

	public DimensionalInstabilityEffect() {
		super(StatusEffectCategory.HARMFUL, COLOR);
	}
}
