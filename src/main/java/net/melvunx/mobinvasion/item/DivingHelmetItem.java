package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Casque de plongée : une armure de tête avec le bonus de l'enchantement Respiration (cumulable avec lui), un voile de
 * hublot en première personne et, pour la version abyssale, la vision de nuit sous l'eau ({@link DivingVision}).
 */
public class DivingHelmetItem extends GeoHelmetItem {
	/** Niveau de Respiration équivalent. */
	private final int respiration;
	private final boolean nightVision;

	public DivingHelmetItem(RegistryEntry<ArmorMaterial> material, int respiration, boolean nightVision,
							Settings settings) {
		super(material, settings);
		this.respiration = respiration;
		this.nightVision = nightVision;
	}

	public boolean hasNightVision() {
		return nightVision;
	}

	/** Ajoute à la protection de l'armure l'attribut que donne l'enchantement Respiration. */
	@Override
	public AttributeModifiersComponent getAttributeModifiers() {
		return super.getAttributeModifiers().with(EntityAttributes.GENERIC_OXYGEN_BONUS,
				new EntityAttributeModifier(MobInvasion.id("diving_helmet_oxygen"), respiration,
						EntityAttributeModifier.Operation.ADD_VALUE),
				AttributeModifierSlot.HEAD);
	}
}
