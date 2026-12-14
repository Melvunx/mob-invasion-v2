package net.melvunx.mobinvasion.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.melvunx.mobinvasion.client.DrillFirstPerson;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remplace le rendu en première personne quand le joueur tient un objet à deux mains. */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
	@Shadow
	private ItemStack mainHand;

	/** Troisième « clamp » : la hauteur de l'objet principal hors d'un bateau qu'on rame. */
	@ModifyExpressionValue(method = "updateHeldItems", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/math/MathHelper;clamp(FFF)F", ordinal = 2))
	private float mobinvasion$holsterSlowly(float step) {
		return DrillFirstPerson.slowHolster(step, mainHand);
	}

	@Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
	private void mobinvasion$renderTwoHanded(AbstractClientPlayerEntity player, float tickDelta, float pitch,
			Hand hand, float swingProgress, ItemStack stack, float equipProgress, MatrixStack matrices,
			VertexConsumerProvider vertices, int light, CallbackInfo ci) {
		if (DrillFirstPerson.render((HeldItemRenderer) (Object) this, player, hand, stack, tickDelta,
				equipProgress, matrices, vertices, light)) {
			ci.cancel();
		}
	}
}
