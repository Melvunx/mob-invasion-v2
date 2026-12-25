package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.client.RibWheelClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tant que la roue de munitions est ouverte, le mouvement de la souris la pilote au lieu de la caméra. On le prend
 * avant la sensibilité et l'inversion verticale, qui fausseraient la roue.
 */
@Mixin(Mouse.class)
public abstract class MouseMixin {
	@Shadow
	private double cursorDeltaX;
	@Shadow
	private double cursorDeltaY;

	@Inject(method = "updateMouse", at = @At("HEAD"))
	private void mobinvasion$steerWheel(double timeDelta, CallbackInfo ci) {
		if (RibWheelClient.isOpen()) {
			RibWheelClient.move(cursorDeltaX, cursorDeltaY);
			cursorDeltaX = 0;
			cursorDeltaY = 0;
		}
	}
}
