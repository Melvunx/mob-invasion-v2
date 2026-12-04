package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Calque lumineux (glowmask) visible des deux côtés : le vortex et les chairs sont des plans à une seule face. */
public class PortalGlowLayer extends AutoGlowingGeoLayer<PortalEntity> {
	public PortalGlowLayer(GeoRenderer<PortalEntity> renderer) {
		super(renderer);
	}

	@Override
	protected RenderLayer getRenderType(PortalEntity portal, @Nullable VertexConsumerProvider vertexConsumers) {
		return RenderLayer.getEntityTranslucentEmissive(AutoGlowingTexture.getEmissiveResource(getTextureResource(portal)));
	}
}
