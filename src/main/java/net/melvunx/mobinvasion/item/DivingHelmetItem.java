package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.registry.entry.RegistryEntry;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Casque de plongée : une armure de tête avec le bonus de l'enchantement Respiration (cumulable avec lui), un voile de
 * hublot en première personne et, pour la version abyssale, la vision de nuit sous l'eau ({@link DivingVision}).
 */
public class DivingHelmetItem extends ArmorItem implements GeoItem {
	private static BiConsumer<DivingHelmetItem, Consumer<GeoRenderProvider>> renderers = (item, consumer) -> {
	};

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	/** Niveau de Respiration équivalent. */
	private final int respiration;
	private final boolean nightVision;

	public DivingHelmetItem(RegistryEntry<ArmorMaterial> material, int respiration, boolean nightVision,
							Settings settings) {
		super(material, Type.HELMET, settings);
		this.respiration = respiration;
		this.nightVision = nightVision;
	}

	/** Appelée une fois par le client, avant le premier rendu. */
	public static void setClientHooks(BiConsumer<DivingHelmetItem, Consumer<GeoRenderProvider>> rendererSource) {
		renderers = rendererSource;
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

	@Override
	public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
		renderers.accept(this, consumer);
	}

	/** Modèle fixe : aucune animation. */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
