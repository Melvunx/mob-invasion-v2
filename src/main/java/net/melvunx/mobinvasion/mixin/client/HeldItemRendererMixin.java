package net.melvunx.mobinvasion.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.melvunx.mobinvasion.client.DoorShieldFirstPerson;
import net.melvunx.mobinvasion.client.DrillFirstPerson;
import net.melvunx.mobinvasion.client.RibLauncherClient;
import net.melvunx.mobinvasion.client.RisenAxeClient;
import net.melvunx.mobinvasion.client.RisenBladeClient;
import net.melvunx.mobinvasion.client.RisenShovelClient;
import net.melvunx.mobinvasion.item.DoorShieldItem;
import net.melvunx.mobinvasion.item.RibLauncherItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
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
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remplace le rendu en première personne quand le joueur tient un objet à deux mains. */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
	@Shadow
	private ItemStack mainHand;

	/**
	 * Clic droit maintenu sur un Lance-côtes vide : le jeu répète l'usage toutes les 4 ticks et ferait plonger
	 * l'arme à chaque fois pendant la recharge.
	 */
	@Inject(method = "resetEquipProgress", at = @At("HEAD"), cancellable = true)
	private void mobinvasion$keepEmptyLauncherUp(Hand hand, CallbackInfo ci) {
		ClientPlayerEntity player = MinecraftClient.getInstance().player;
		if (player != null && player.getStackInHand(hand).getItem() instanceof RibLauncherItem
				&& RibLauncherItem.drum(player.getStackInHand(hand)).isEmpty()) {
			ci.cancel();
		}
	}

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

	/** La Pelle du déterré a son propre coup : on retire le balancement vanilla pour ne pas les additionner. */
	@ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private float mobinvasion$replaceVanillaSwing(float swingProgress) {
		return RisenShovelClient.swingProgress(swingProgress);
	}

	@Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target =
			"Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
	private void mobinvasion$animateDoorShield(AbstractClientPlayerEntity player, float tickDelta, float pitch,
			Hand hand, float swingProgress, ItemStack stack, float equipProgress, MatrixStack matrices,
			VertexConsumerProvider vertices, int light, CallbackInfo ci) {
		DoorShieldFirstPerson.transform(player, hand, stack, tickDelta, matrices);
		RisenShovelClient.transform(player, hand, stack, tickDelta, matrices);
		RisenBladeClient.transform(player, hand, stack, tickDelta, matrices);
		RisenAxeClient.transform(player, hand, stack, tickDelta, matrices);
		RibLauncherClient.transform(player, hand, stack, tickDelta, matrices);
	}

	/** Lever le Bouclier-porte le ferait d'abord plonger sous l'écran, comme un objet qu'on change. */
	@Inject(method = "resetEquipProgress", at = @At("HEAD"), cancellable = true)
	private void mobinvasion$keepDoorShieldUp(Hand hand, CallbackInfo ci) {
		ClientPlayerEntity player = MinecraftClient.getInstance().player;
		if (player != null && player.getStackInHand(hand).getItem() instanceof DoorShieldItem) {
			ci.cancel();
		}
	}
}
