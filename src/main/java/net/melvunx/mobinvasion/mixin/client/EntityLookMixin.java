package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.effect.Stun;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Un joueur étourdi ne peut plus tourner la tête : la souris est ignorée. */
@Mixin(Entity.class)
public abstract class EntityLookMixin {
	@Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
	private void mobInvasion$lockStunnedCamera(double deltaX, double deltaY, CallbackInfo info) {
		if ((Object) this instanceof ClientPlayerEntity player && Stun.isStunned(player)) {
			info.cancel();
		}
	}
}
