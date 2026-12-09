package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.travel.TemporaryPortalEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Chemins des fichiers d'un portail temporaire d'objet, déduits de l'id de son entité (comme PortalModel). */
public class TemporaryPortalModel extends GeoModel<TemporaryPortalEntity> {
	@Override
	public Identifier getModelResource(TemporaryPortalEntity portal) {
		return MobInvasion.id("geo/portal/" + portal.getAssetName() + ".geo.json");
	}

	@Override
	public Identifier getTextureResource(TemporaryPortalEntity portal) {
		return MobInvasion.id("textures/entity/portal/" + portal.getAssetName() + ".png");
	}

	@Override
	public Identifier getAnimationResource(TemporaryPortalEntity portal) {
		return MobInvasion.id("animations/portal/" + portal.getAssetName() + ".animation.json");
	}
}
