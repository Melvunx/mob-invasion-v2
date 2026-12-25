package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.client.RibDrumClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dessine le tambour du Lance-côtes par-dessus l'arme, partout où vanilla dessine l'objet. */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
	private static final String WITH_ENTITY = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/world/World;III)V";
	private static final String WITH_MODEL = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V";

	@Shadow
	private void renderBakedItemModel(BakedModel model, ItemStack stack, int light, int overlay, MatrixStack matrices,
									  VertexConsumer vertices) {
		throw new AssertionError();
	}

	// L'objet tenu passe par cette méthode : on y retient son porteur, pour savoir s'il recharge
	@Inject(method = WITH_ENTITY, at = @At("HEAD"))
	private void mobinvasion$rememberHolder(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
											boolean leftHanded, MatrixStack matrices, VertexConsumerProvider vertices,
											World world, int light, int overlay, int seed, CallbackInfo ci) {
		RibDrumClient.setHolder(entity);
	}

	@Inject(method = WITH_ENTITY, at = @At("RETURN"))
	private void mobinvasion$forgetHolder(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
										  boolean leftHanded, MatrixStack matrices, VertexConsumerProvider vertices,
										  World world, int light, int overlay, int seed, CallbackInfo ci) {
		RibDrumClient.setHolder(null);
	}

	// Juste avant le pop() : la pile de matrices porte encore le placement de l'arme
	@Inject(method = WITH_MODEL, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/util/math/MatrixStack;pop()V"))
	private void mobinvasion$drawRibDrum(ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
										 MatrixStack matrices, VertexConsumerProvider vertices, int light, int overlay,
										 BakedModel model, CallbackInfo ci) {
		RibDrumClient.Drum drum = RibDrumClient.drum(stack, mode);
		if (drum == null) {
			return;
		}
		matrices.push();
		drum.transform(matrices);
		VertexConsumer consumer = ItemRenderer.getDirectItemGlintConsumer(vertices,
				RenderLayers.getItemLayer(stack, true), true, stack.hasGlint());
		renderBakedItemModel(drum.model(), stack, light, overlay, matrices, consumer);
		matrices.pop();
	}
}
