package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.mob.ModZombieEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Rendu commun des zombies du mod. */
public class ZombieMobRenderer<T extends ModZombieEntity> extends GeoEntityRenderer<T> {
	public ZombieMobRenderer(EntityRendererFactory.Context context, float shadow) {
		super(context, new ZombieMobModel<>());
		shadowRadius = shadow;
	}

	/** L'animation couche elle-même le corps : pas de bascule vanilla en plus. */
	@Override
	protected float getDeathMaxRotation(T animatable) {
		return 0;
	}
}
