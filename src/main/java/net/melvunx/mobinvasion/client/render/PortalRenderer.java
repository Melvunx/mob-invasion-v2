package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PortalRenderer extends GeoEntityRenderer<PortalEntity> {
	public PortalRenderer(EntityRendererFactory.Context context) {
		super(context, new PortalModel());
		addRenderLayer(new PortalGlowLayer<>(this));
	}

	@Override
	public RenderLayer getRenderType(PortalEntity portal, Identifier texture, @Nullable VertexConsumerProvider vertexConsumers,
									 float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}

	@Override
	protected void applyRotations(PortalEntity portal, MatrixStack matrices, float ageInTicks, float rotationYaw,
								  float partialTick, float nativeScale) {
		// GeckoLib passe un yaw nul pour les entités non vivantes : on fournit celui du portail
		super.applyRotations(portal, matrices, ageInTicks, portal.getYaw(), partialTick, nativeScale);
	}
}
