package net.melvunx.mobinvasion.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.melvunx.mobinvasion.client.StunClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Trouble la vue du joueur étourdi avec le flou que le jeu utilise derrière ses menus. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Shadow
	@Nullable
	private PostEffectProcessor blurPostProcessor;

	/**
	 * Juste avant que le jeu reprenne la main sur l'image principale : le monde et la main sont dessinés,
	 * le HUD pas encore. Ce point n'est atteint que lorsqu'un monde est affiché.
	 */
	@Inject(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gl/Framebuffer;beginWrite(Z)V", ordinal = 0))
	private void mobInvasion$blurWhenStunned(RenderTickCounter tickCounter, boolean tick, CallbackInfo info) {
		float radius = StunClient.blurRadius(tickCounter.getTickDelta(false));
		// Sous 1, le shader arrondit à zéro : inutile de faire les six passes
		if (blurPostProcessor == null || radius < 1) {
			return;
		}
		RenderSystem.disableBlend();
		RenderSystem.disableDepthTest();
		RenderSystem.resetTextureMatrix();
		blurPostProcessor.setUniforms("Radius", radius);
		blurPostProcessor.render(tickCounter.getLastFrameDuration());
	}
}
