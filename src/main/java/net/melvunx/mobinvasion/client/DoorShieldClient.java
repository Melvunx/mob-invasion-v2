package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.DoorShieldItem;
import net.melvunx.mobinvasion.network.DoorShieldBashPayload;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Identifier;

/** Le Bouclier-porte côté client : modèle de blocage, clic gauche pendant le blocage, lenteur. */
public final class DoorShieldClient {
	private DoorShieldClient() {
	}

	static void register() {
		// Le "predicate" blocking du JSON du modèle : vanilla ne le déclare que pour son propre bouclier
		ModelPredicateProviderRegistry.register(ModItems.DOOR_SHIELD, Identifier.ofVanilla("blocking"),
				(stack, world, entity, seed) ->
						entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0F : 0.0F);
		// Au début du tick, avant vanilla : pendant qu'on utilise un objet, il jette les clics gauches
		ClientTickEvents.START_CLIENT_TICK.register(DoorShieldClient::readAttackKey);
		DoorShieldFirstPerson.register();
	}

	private static void readAttackKey(MinecraftClient client) {
		if (client.player == null || client.currentScreen != null || !isRaised(client.player)) {
			return;
		}
		boolean pressed = false;
		while (client.options.attackKey.wasPressed()) {
			pressed = true;
		}
		if (pressed && ClientPlayNetworking.canSend(DoorShieldBashPayload.ID)) {
			ClientPlayNetworking.send(new DoorShieldBashPayload());
		}
	}

	/** Appelée par le mixin, après la lecture des touches de déplacement. */
	public static void slowDown(ClientPlayerEntity player) {
		if (isRaised(player) && !player.hasVehicle()) {
			float factor = 1.0F - (float) ModConfig.get().doorShieldBlockSlowdown();
			player.input.movementForward *= factor;
			player.input.movementSideways *= factor;
		}
	}

	private static boolean isRaised(ClientPlayerEntity player) {
		return player.isUsingItem() && player.getActiveItem().getItem() instanceof DoorShieldItem;
	}
}
