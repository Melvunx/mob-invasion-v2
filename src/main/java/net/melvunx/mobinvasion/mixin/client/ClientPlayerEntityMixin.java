package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.client.DoorShieldClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le déplacement du joueur est calculé par son client : c'est ici qu'on le ralentit. */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
	@Inject(method = "tickMovement", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/input/Input;tick(ZF)V", shift = At.Shift.AFTER))
	private void mobInvasion$heavyShield(CallbackInfo info) {
		DoorShieldClient.slowDown((ClientPlayerEntity) (Object) this);
	}
}
