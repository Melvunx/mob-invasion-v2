package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.client.RibStance;
import net.melvunx.mobinvasion.item.TwoHandedItem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vue de l'extérieur, un joueur qui tient un objet à deux mains n'a rien dans la seconde. De même pendant un geste
 * du Lance-côtes (le bouclier est alors dessiné dans le dos par {@code StowedShieldFeature}).
 */
@Mixin(HeldItemFeatureRenderer.class)
public abstract class HeldItemFeatureRendererMixin {
	@Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
	private void mobinvasion$hideOffHandItem(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
			Arm arm, MatrixStack matrices, VertexConsumerProvider vertices, int light, CallbackInfo ci) {
		if (entity instanceof PlayerEntity && arm != entity.getMainArm() && TwoHandedItem.isHeldBy(entity)) {
			ci.cancel();
			return;
		}
		if (RibStance.hidesItem(entity, arm, stack)) {
			ci.cancel();
		}
	}
}
