package net.melvunx.mobinvasion.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Au changement de dimension, le client recrée son joueur avec des recharges vides alors que le serveur garde les
 * siennes : l'objet refusait de servir sans rien afficher. On recopie les recharges sur le nouveau joueur.
 */
@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
	@Unique
	private ClientPlayerEntity mobinvasion$previousPlayer;

	@Inject(method = "onPlayerRespawn", at = @At("HEAD"))
	private void mobinvasion$rememberPlayer(PlayerRespawnS2CPacket packet, CallbackInfo info) {
		mobinvasion$previousPlayer = MinecraftClient.getInstance().player;
	}

	@Inject(method = "onPlayerRespawn", at = @At("TAIL"))
	private void mobinvasion$keepCooldowns(PlayerRespawnS2CPacket packet, CallbackInfo info) {
		ClientPlayerEntity previous = mobinvasion$previousPlayer;
		ClientPlayerEntity current = MinecraftClient.getInstance().player;
		mobinvasion$previousPlayer = null;
		// Ce drapeau n'est envoyé qu'au changement de dimension : après une mort, le serveur repart aussi de zéro
		if (previous == null || current == null || previous == current
				|| !packet.hasFlag(PlayerRespawnS2CPacket.KEEP_TRACKED_DATA)) {
			return;
		}
		ItemCooldownManager from = previous.getItemCooldownManager();
		ItemCooldownManager to = current.getItemCooldownManager();
		((ItemCooldownManagerAccessor) to).mobinvasion$setTick(((ItemCooldownManagerAccessor) from).mobinvasion$getTick());
		((ItemCooldownManagerAccessor) to).mobinvasion$getEntries()
				.putAll(((ItemCooldownManagerAccessor) from).mobinvasion$getEntries());
	}
}
