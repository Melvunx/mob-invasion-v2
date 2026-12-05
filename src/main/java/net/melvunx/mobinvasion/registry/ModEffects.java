package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.effect.DimensionalInstabilityEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

/** Enregistrement des effets de statut. En 1.21.1, le jeu les manipule par leur entrée de registre. */
public final class ModEffects {
	public static final RegistryEntry<StatusEffect> DIMENSIONAL_INSTABILITY = Registry.registerReference(
			Registries.STATUS_EFFECT, MobInvasion.id("dimensional_instability"), new DimensionalInstabilityEffect());

	private ModEffects() {
	}

	public static void register() {
	}
}
