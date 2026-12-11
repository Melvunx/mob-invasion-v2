package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.mob.CastoffEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CastoffRenderer extends GeoEntityRenderer<CastoffEntity> {
	private static final float SHADOW_RADIUS = 0.5F;

	public CastoffRenderer(EntityRendererFactory.Context context) {
		super(context, new CastoffModel());
		shadowRadius = SHADOW_RADIUS;
	}

	/** L'animation couche elle-même le corps : pas de bascule vanilla en plus. */
	@Override
	protected float getDeathMaxRotation(CastoffEntity animatable) {
		return 0;
	}
}
