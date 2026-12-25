package net.melvunx.mobinvasion.mixin;

import net.melvunx.mobinvasion.item.BonusHits;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Le jeu n'appelle {@code addCritParticles} que pour un coup critique qui a porté : c'est le seul endroit commun à
 * Fabric où l'on sait qu'un coup est critique (aucun événement de l'API ne le dit). On vise {@code ServerPlayerEntity} :
 * il remplace la méthode de {@code PlayerEntity} sans l'appeler.
 */
@Mixin(ServerPlayerEntity.class)
public abstract class PlayerCritMixin {
	@Inject(method = "addCritParticles", at = @At("HEAD"))
	private void mobInvasion$onCrit(Entity target, CallbackInfo ci) {
		BonusHits.onCrit((ServerPlayerEntity) (Object) this, target);
	}
}
