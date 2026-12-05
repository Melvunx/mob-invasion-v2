package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.BeaconItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Chemins des fichiers d'une balise, déduits de l'id de l'item. */
public class BeaconModel extends GeoModel<BeaconItem> {
	private static Identifier file(BeaconItem item, String folder, String extension) {
		Identifier id = Registries.ITEM.getId(item);
		return Identifier.of(id.getNamespace(), folder + id.getPath() + extension);
	}

	@Override
	public Identifier getModelResource(BeaconItem item) {
		return file(item, "geo/item/", ".geo.json");
	}

	@Override
	public Identifier getTextureResource(BeaconItem item) {
		return file(item, "textures/item/", ".png");
	}

	@Override
	public Identifier getAnimationResource(BeaconItem item) {
		return file(item, "animations/item/", ".animation.json");
	}
}
