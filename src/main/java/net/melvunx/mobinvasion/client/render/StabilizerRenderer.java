package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.stabilizer.StabilizerBlock;
import net.melvunx.mobinvasion.stabilizer.StabilizerBlockEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/** Cristal du stabilisateur (le socle vient du modèle de bloc JSON). Lumineux seulement allumé. */
public class StabilizerRenderer extends GeoBlockRenderer<StabilizerBlockEntity> {
	public StabilizerRenderer() {
		super(new Model());
		addRenderLayer(new PortalGlowLayer<>(this) {
			@Override
			public void render(MatrixStack matrices, StabilizerBlockEntity stabilizer, BakedGeoModel model,
							   RenderLayer renderType, VertexConsumerProvider consumers, VertexConsumer buffer,
							   float partialTick, int light, int overlay) {
				if (isLit(stabilizer)) {
					super.render(matrices, stabilizer, model, renderType, consumers, buffer, partialTick, light, overlay);
				}
			}
		});
	}

	private static boolean isLit(StabilizerBlockEntity stabilizer) {
		return stabilizer.getCachedState().get(StabilizerBlock.LIT);
	}

	private static class Model extends GeoModel<StabilizerBlockEntity> {
		private static final Identifier GEO = MobInvasion.id("geo/block/stabilizer.geo.json");
		private static final Identifier ANIMATION = MobInvasion.id("animations/block/stabilizer.animation.json");
		private static final Identifier TEXTURE = MobInvasion.id("textures/block/stabilizer_crystal.png");
		private static final Identifier LIT_TEXTURE = MobInvasion.id("textures/block/stabilizer_crystal_lit.png");

		@Override
		public Identifier getModelResource(StabilizerBlockEntity stabilizer) {
			return GEO;
		}

		@Override
		public Identifier getTextureResource(StabilizerBlockEntity stabilizer) {
			return isLit(stabilizer) ? LIT_TEXTURE : TEXTURE;
		}

		@Override
		public Identifier getAnimationResource(StabilizerBlockEntity stabilizer) {
			return ANIMATION;
		}
	}
}
