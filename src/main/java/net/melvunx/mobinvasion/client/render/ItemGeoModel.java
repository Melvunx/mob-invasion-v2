package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.ItemTextureState;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.GeoItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

/** Chemins des fichiers d'un item 3D GeckoLib (balises, rappel lié…), déduits de son id. */
public class ItemGeoModel<T extends Item & GeoItem> extends GeoModel<T> {
	private static Identifier file(Item item, String folder, String extension) {
		Identifier id = Registries.ITEM.getId(item);
		return Identifier.of(id.getNamespace(), folder + id.getPath() + extension);
	}

	@Override
	public Identifier getModelResource(T item) {
		return file(item, "geo/item/", ".geo.json");
	}

	@Override
	public Identifier getTextureResource(T item) {
		return file(item, "textures/item/", ".png");
	}

	/** La texture suit l'état de l'objet affiché ; le glowmask, déduit d'elle, suit aussi. */
	@Override
	public Identifier getTextureResource(T item, @Nullable GeoRenderer<T> renderer) {
		if (item instanceof ItemTextureState state && renderer instanceof GeoItemRenderer<?> itemRenderer
				&& itemRenderer.getCurrentItemStack() != null) {
			return file(item, "textures/item/", state.textureSuffix(itemRenderer.getCurrentItemStack()) + ".png");
		}
		return getTextureResource(item);
	}

	@Override
	public Identifier getAnimationResource(T item) {
		return file(item, "animations/item/", ".animation.json");
	}
}
