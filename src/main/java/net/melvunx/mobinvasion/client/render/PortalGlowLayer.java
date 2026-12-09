package net.melvunx.mobinvasion.client.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Calque lumineux (glowmask) visible des deux côtés : le vortex et les chairs sont des plans à une seule face. */
public class PortalGlowLayer<T extends GeoAnimatable> extends AutoGlowingGeoLayer<T> {
	public PortalGlowLayer(GeoRenderer<T> renderer) {
		super(renderer);
	}

	@Override
	protected RenderLayer getRenderType(T portal, @Nullable VertexConsumerProvider vertexConsumers) {
		return RenderLayer.getEntityTranslucentEmissive(AutoGlowingTexture.getEmissiveResource(getTextureResource(portal)));
	}
}
