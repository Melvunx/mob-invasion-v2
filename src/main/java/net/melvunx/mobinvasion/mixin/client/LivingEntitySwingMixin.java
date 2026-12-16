package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.client.RisenShovelClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Repère le début de chaque swing d'un joueur : le client le voit pour tous (le sien par le clic, ceux des
 * autres par le paquet d'animation du serveur), ce qui évite un paquet de plus pour le coup de pelle.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntitySwingMixin {
	@Shadow
	public boolean handSwinging;
	@Shadow
	public int handSwingTicks;

	@Shadow
	protected abstract int getHandSwingDuration();

	@Inject(method = "swingHand(Lnet/minecraft/util/Hand;Z)V", at = @At("HEAD"))
	private void mobinvasion$onSwing(Hand hand, boolean fromServerPlayer, CallbackInfo ci) {
		// Même condition que vanilla pour démarrer un nouveau swing : sinon on rejouerait le geste en plein coup
		boolean starting = !handSwinging || handSwingTicks >= getHandSwingDuration() / 2 || handSwingTicks < 0;
		if (starting && (Object) this instanceof AbstractClientPlayerEntity player) {
			RisenShovelClient.onSwing(player, hand);
		}
	}
}
