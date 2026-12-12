package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.DivingHelmetItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/** Casque porté : le modèle suit la tête grâce aux os « bipedHead » > « armorHead » attendus par GeckoLib. */
public class DivingHelmetRenderer extends GeoArmorRenderer<DivingHelmetItem> {
	public DivingHelmetRenderer() {
		super(new Model());
	}

	private static final class Model extends GeoModel<DivingHelmetItem> {
		private static Identifier file(DivingHelmetItem item, String folder, String extension) {
			Identifier id = Registries.ITEM.getId(item);
			return Identifier.of(id.getNamespace(), folder + id.getPath() + extension);
		}

		@Override
		public Identifier getModelResource(DivingHelmetItem item) {
			return file(item, "geo/item/", ".geo.json");
		}

		@Override
		public Identifier getTextureResource(DivingHelmetItem item) {
			return file(item, "textures/armor/", ".png");
		}

		/** Jamais lu : le casque n'a pas de controller. */
		@Override
		public Identifier getAnimationResource(DivingHelmetItem item) {
			return file(item, "animations/item/", ".animation.json");
		}
	}
}
