package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.melvunx.mobinvasion.item.DrillExcavation;
import net.melvunx.mobinvasion.item.PortableDrillItem;
import net.melvunx.mobinvasion.mixin.client.WorldRendererAccessor;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.OverlayVertexConsumer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.BlockBreakingInfo;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/**
 * Fait trembler le bloc que la foreuse attaque. Le vrai bloc fait partie du maillage du chunk et ne peut pas
 * bouger : on dessine par-dessus une copie à peine plus grosse, qui le recouvre entièrement, et c'est elle
 * qui vibre.
 */
final class DrillBlockShake {
	/** Amplitude de la vibration, en blocs (0.015 = un quart de pixel). */
	private static final float AMPLITUDE = 0.015F;
	/** Assez pour que la copie cache toujours l'original, quel que soit son décalage. */
	private static final float SCALE = 1.0F + 2 * AMPLITUDE + 0.004F;

	private DrillBlockShake() {
	}

	static void register() {
		WorldRenderEvents.AFTER_ENTITIES.register(DrillBlockShake::render);
	}

	private static void render(WorldRenderContext context) {
		VertexConsumerProvider consumers = context.consumers();
		MatrixStack matrices = context.matrixStack();
		if (consumers == null || matrices == null) {
			return;
		}
		ClientWorld world = context.world();
		for (BlockBreakingInfo info : ((WorldRendererAccessor) context.worldRenderer()).mobinvasion$getBlockBreakingInfos().values()) {
			if (world.getEntityById(info.getActorId()) instanceof PlayerEntity player
					&& player.getMainHandStack().getItem() instanceof PortableDrillItem) {
				float tickDelta = context.tickCounter().getTickDelta(true);
				float time = world.getTime() % 24000 + tickDelta;
				Vec3d camera = context.camera().getPos();
				BlockPos center = info.getPos();
				renderShaking(world, center, info.getStage(), time, matrices, consumers, camera);
				// Avec Excavation, toute la zone tremble
				for (BlockPos pos : DrillExcavation.extraBlocks(player, world, center, world.getBlockState(center), tickDelta)) {
					renderShaking(world, pos, info.getStage(), time, matrices, consumers, camera);
				}
			}
		}
	}

	private static void renderShaking(ClientWorld world, BlockPos pos, int stage, float time, MatrixStack matrices,
									  VertexConsumerProvider consumers, Vec3d camera) {
		BlockState state = world.getBlockState(pos);
		// Les coffres et autres blocs dessinés par un renderer d'entité de bloc ne sont pas concernés
		if (state.getRenderType() != BlockRenderType.MODEL) {
			return;
		}
		// Chaque bloc a son décalage : deux copies voisines ne sont jamais exactement dans le même plan
		time += (pos.hashCode() & 15) * 0.7F;
		MinecraftClient client = MinecraftClient.getInstance();
		BlockRenderManager blocks = client.getBlockRenderManager();

		matrices.push();
		matrices.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
		// Trois fréquences sans rapport entre elles : le mouvement ne paraît pas régulier
		matrices.translate(
				0.5F + AMPLITUDE * MathHelper.sin(time * 2.9F),
				0.5F + AMPLITUDE * MathHelper.sin(time * 3.7F + 1.0F),
				0.5F + AMPLITUDE * MathHelper.sin(time * 2.3F + 2.0F));
		matrices.scale(SCALE, SCALE, SCALE);
		matrices.translate(-0.5F, -0.5F, -0.5F);

		blocks.getModelRenderer().render(world, blocks.getModel(state), state, pos, matrices,
				consumers.getBuffer(RenderLayers.getMovingBlockLayer(state)), true, Random.create(),
				state.getRenderingSeed(pos), OverlayTexture.DEFAULT_UV);

		// Les fissures vanilla sont cachées sous la copie : on les redessine dessus
		VertexConsumer cracks = new OverlayVertexConsumer(client.getBufferBuilders().getEffectVertexConsumers()
				.getBuffer(ModelLoader.BLOCK_DESTRUCTION_RENDER_LAYERS.get(stage)), matrices.peek(), 1.0F);
		blocks.renderDamage(state, pos, world, matrices, cracks);
		matrices.pop();
	}
}
