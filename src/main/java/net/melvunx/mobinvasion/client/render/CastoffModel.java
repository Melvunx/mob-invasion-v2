package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.mob.CastoffEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class CastoffModel extends GeoModel<CastoffEntity> {
	@Override
	public Identifier getModelResource(CastoffEntity entity) {
		return MobInvasion.id("geo/entity/castoff.geo.json");
	}

	@Override
	public Identifier getTextureResource(CastoffEntity entity) {
		return MobInvasion.id("textures/entity/castoff.png");
	}

	@Override
	public Identifier getAnimationResource(CastoffEntity entity) {
		return MobInvasion.id("animations/entity/castoff.animation.json");
	}

	@Override
	public void setCustomAnimations(CastoffEntity entity, long instanceId, AnimationState<CastoffEntity> state) {
		// Le modèle est partagé entre tous les Rebuts : à régler à chaque image
		var plate = getAnimationProcessor().getBone("shoulder_plate");
		if (plate != null) {
			plate.setHidden(!entity.hasShoulderPlate());
		}
		EntityModelData look = state.getData(DataTickets.ENTITY_MODEL_DATA);
		if (look == null || entity.isDead()) {
			return;
		}
		// Le regard s'ajoute à la pose de l'animation au lieu de la remplacer
		var head = getAnimationProcessor().getBone("head");
		if (head != null) {
			head.setRotX(head.getRotX() + look.headPitch() * MathHelper.RADIANS_PER_DEGREE);
			head.setRotY(head.getRotY() + look.netHeadYaw() * MathHelper.RADIANS_PER_DEGREE);
		}
	}
}
