package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.client.DoorShieldClient;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Voile de recharge sur l'icône du Bouclier-porte, identique à celui que vanilla dessine pour ses objets. */
@Mixin(DrawContext.class)
public abstract class DrawContextMixin {
	@Inject(method = "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
			at = @At("TAIL"))
	private void mobInvasion$shieldCooldown(TextRenderer textRenderer, ItemStack stack, int x, int y,
			@Nullable String countOverride, CallbackInfo info) {
		MinecraftClient client = MinecraftClient.getInstance();
		// Désactivé par une hache, vanilla dessine déjà son propre voile
		if (!stack.isOf(ModItems.DOOR_SHIELD) || client.player == null
				|| client.player.getItemCooldownManager().isCoolingDown(ModItems.DOOR_SHIELD)) {
			return;
		}
		float progress = DoorShieldClient.cooldownProgress(client.getRenderTickCounter().getTickDelta(true));
		if (progress > 0) {
			int top = y + MathHelper.floor(16.0F * (1.0F - progress));
			((DrawContext) (Object) this).fill(RenderLayer.getGuiOverlay(), x, top,
					x + 16, top + MathHelper.ceil(16.0F * progress), Integer.MAX_VALUE);
		}
	}
}
