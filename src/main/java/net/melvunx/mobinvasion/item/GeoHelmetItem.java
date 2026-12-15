package net.melvunx.mobinvasion.item;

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
 * Casque porté en 3D (modèle GeckoLib fixe). Une seule classe de rendu pour tous : modèle et texture sont déduits de
 * l'id. Sert tel quel au casque-seau ; les casques de plongée y ajoutent leurs effets.
 */
public class GeoHelmetItem extends ArmorItem implements GeoItem {
	private static BiConsumer<GeoHelmetItem, Consumer<GeoRenderProvider>> renderers = (item, consumer) -> {
	};

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public GeoHelmetItem(RegistryEntry<ArmorMaterial> material, Settings settings) {
		super(material, Type.HELMET, settings);
	}

	/** Appelée une fois par le client, avant le premier rendu. */
	public static void setClientHooks(BiConsumer<GeoHelmetItem, Consumer<GeoRenderProvider>> rendererSource) {
		renderers = rendererSource;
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
