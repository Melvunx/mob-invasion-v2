package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Chemins des fichiers du modèle, déduits du nom d'asset du portail. */
public class PortalModel extends GeoModel<PortalEntity> {
	@Override
	public Identifier getModelResource(PortalEntity portal) {
		return MobInvasion.id("geo/portal/" + portal.getAssetName() + ".geo.json");
	}

	@Override
	public Identifier getTextureResource(PortalEntity portal) {
		return MobInvasion.id("textures/entity/portal/" + portal.getAssetName() + ".png");
	}

	@Override
	public Identifier getAnimationResource(PortalEntity portal) {
		return MobInvasion.id("animations/portal/" + portal.getAssetName() + ".animation.json");
	}
}
