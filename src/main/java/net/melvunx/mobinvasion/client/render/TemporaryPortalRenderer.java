package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.travel.TemporaryPortalEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Rendu des portails du rappel lié et de l'Allumeur : même principe que le portail zombie (glowmask, faces arrière
 * non masquées, car le vortex et la couronne sont des plans à une seule face).
 */
public class TemporaryPortalRenderer extends GeoEntityRenderer<TemporaryPortalEntity> {
	public TemporaryPortalRenderer(EntityRendererFactory.Context context) {
		super(context, new TemporaryPortalModel());
		addRenderLayer(new PortalGlowLayer<>(this));
	}

	@Override
	public RenderLayer getRenderType(TemporaryPortalEntity portal, Identifier texture,
									 @Nullable VertexConsumerProvider vertexConsumers, float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}

	@Override
	protected void applyRotations(TemporaryPortalEntity portal, MatrixStack matrices, float ageInTicks, float rotationYaw,
								  float partialTick, float nativeScale) {
		// GeckoLib passe un yaw nul pour les entités non vivantes : on fournit celui du portail
		super.applyRotations(portal, matrices, ageInTicks, portal.getYaw(), partialTick, nativeScale);
	}
}
