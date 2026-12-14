package net.melvunx.mobinvasion.mixin;

import net.melvunx.mobinvasion.effect.Stun;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.EndermanEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un enderman étourdi ne se téléporte pas, même quand on le frappe : toutes ses téléportations passent ici. */
@Mixin(EndermanEntity.class)
public abstract class EndermanStunMixin {
	@Inject(method = "teleportTo(DDD)Z", at = @At("HEAD"), cancellable = true)
	private void mobInvasion$stayStunned(double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
		if (Stun.isStunned((LivingEntity) (Object) this)) {
			info.setReturnValue(false);
		}
	}
}
