package net.melvunx.mobinvasion.mixin;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Les traînées du mod remplacent la particule de balayage vanilla (les dégâts de zone, eux, restent). */
@Mixin(PlayerEntity.class)
public abstract class SweepParticlesMixin {
	@Inject(method = "spawnSweepAttackParticles", at = @At("HEAD"), cancellable = true)
	private void mobinvasion$hideVanillaSweep(CallbackInfo ci) {
		ci.cancel();
	}
}
