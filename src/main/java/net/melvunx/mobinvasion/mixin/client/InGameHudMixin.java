package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.item.DivingHelmetItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Voile de hublot des casques de plongée, dessiné avec les voiles vanilla (citrouille…), donc sous la barre d'objets.
 * L'événement HUD de Fabric en 1.21.1 dessine par-dessus tout le HUD : il faut un mixin.
 */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Shadow
	private void renderOverlay(DrawContext context, Identifier texture, float opacity) {
		throw new AssertionError();
	}

	@Inject(method = "renderMiscOverlays", at = @At("TAIL"))
	private void mobInvasion$renderDivingOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo info) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || !client.options.getPerspective().isFirstPerson()
				|| !(client.player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof DivingHelmetItem helmet)) {
			return;
		}
		Identifier id = Registries.ITEM.getId(helmet);
		renderOverlay(context, Identifier.of(id.getNamespace(), "textures/misc/" + id.getPath() + "_overlay.png"), 1.0F);
	}
}
