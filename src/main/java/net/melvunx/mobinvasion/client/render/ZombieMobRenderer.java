package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.mob.ModZombieEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Rendu commun des zombies du mod. */
public class ZombieMobRenderer<T extends ModZombieEntity> extends GeoEntityRenderer<T> {
	/** @param glowing le mob a un fichier {@code <texture>_glowmask.png} par texture (bobine du Pelleteur) */
	public ZombieMobRenderer(EntityRendererFactory.Context context, float shadow, boolean glowing) {
		super(context, new ZombieMobModel<>());
		shadowRadius = shadow;
		if (glowing) {
			addRenderLayer(new AutoGlowingGeoLayer<>(this));
		}
	}

	/** L'animation couche elle-même le corps : pas de bascule vanilla en plus. */
	@Override
	protected float getDeathMaxRotation(T animatable) {
		return 0;
	}
}
