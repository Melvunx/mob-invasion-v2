package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.client.StunClient;
import net.melvunx.mobinvasion.client.StunHead;
import net.melvunx.mobinvasion.mob.CastoffEntity;
import net.melvunx.mobinvasion.mob.DiverEntity;
import net.melvunx.mobinvasion.mob.GatekeeperEntity;
import net.melvunx.mobinvasion.mob.ModZombieEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/** Fichiers déduits du nom du mob ; la texture dépend de la variante tirée à son apparition. */
public class ZombieMobModel<T extends ModZombieEntity> extends GeoModel<T> {
	@Override
	public Identifier getModelResource(T entity) {
		return MobInvasion.id("geo/entity/" + entity.assetName() + ".geo.json");
	}

	@Override
	public Identifier getTextureResource(T entity) {
		return MobInvasion.id("textures/entity/" + entity.assetName() + entity.textureSuffix() + ".png");
	}

	@Override
	public Identifier getAnimationResource(T entity) {
		return MobInvasion.id("animations/entity/" + entity.assetName() + ".animation.json");
	}

	@Override
	public void setCustomAnimations(T entity, long instanceId, AnimationState<T> state) {
		// Le modèle est partagé entre tous les mobs d'un type : à régler à chaque image
		if (entity instanceof CastoffEntity castoff) {
			var plate = getAnimationProcessor().getBone("shoulder_plate");
			if (plate != null) {
				plate.setHidden(!castoff.hasShoulderPlate());
			}
		}
		if (entity instanceof DiverEntity diver) {
			// Aucune animation ne cache ces os : la fêlure n'apparaît qu'en panique, la tornade que pendant l'aspiration
			setVisible("helmet_crack", diver.isPanicking());
			DiverEntity.Action action = diver.action();
			setVisible("vortex", action == DiverEntity.Action.SUCK_START || action == DiverEntity.Action.SUCK
					|| action == DiverEntity.Action.SUCK_END);
		}
		if (entity instanceof GatekeeperEntity gatekeeper) {
			// La porte réapparaîtrait dans « idle » ou « death » ; la masquer emporte ses morceaux et la fissure
			boolean door = gatekeeper.door() != GatekeeperEntity.Door.BROKEN;
			setVisible("door_shield", door);
			setVisible("crack", door && gatekeeper.isDoorCracked());
		}
		EntityModelData look = state.getData(DataTickets.ENTITY_MODEL_DATA);
		var head = getAnimationProcessor().getBone("head");
		if (look == null || head == null || entity.isDead()) {
			return;
		}
		if (StunClient.isStunned(entity)) {
			// Les modèles GeckoLib tournent en sens inverse des modèles vanilla sur X et Y
			float time = entity.age + state.getPartialTick();
			head.setRotX(head.getRotX() - StunHead.pitch(time));
			head.setRotY(head.getRotY() - StunHead.yaw(time));
			head.setRotZ(StunHead.roll(time));
			return;
		}
		// Le regard s'ajoute à la pose de l'animation au lieu de la remplacer
		head.setRotX(head.getRotX() + look.headPitch() * MathHelper.RADIANS_PER_DEGREE);
		head.setRotY(head.getRotY() + look.netHeadYaw() * MathHelper.RADIANS_PER_DEGREE);
	}

	private void setVisible(String name, boolean visible) {
		var bone = getAnimationProcessor().getBone(name);
		if (bone != null) {
			bone.setHidden(!visible);
		}
	}
}
