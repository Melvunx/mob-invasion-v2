package net.melvunx.mobinvasion.client.render;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.model.GeoModel;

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

	@Override
	public Identifier getAnimationResource(T item) {
		return file(item, "animations/item/", ".animation.json");
	}
}
