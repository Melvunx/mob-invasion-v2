package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.melvunx.mobinvasion.client.render.DeathPortalRenderer;
import net.melvunx.mobinvasion.item.DeathPortalItem;
import net.melvunx.mobinvasion.network.DeathPortalPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.client.world.ClientWorld;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

/** Côté client du Portail de point de mort : le serveur donne la fin du délai, le client en déduit l'état de la montre. */
public final class DeathPortalClient {
	private static DeathPortalPayload payload = new DeathPortalPayload(DeathPortalPayload.NONE, 0);

	private DeathPortalClient() {
	}

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(DeathPortalPayload.ID, (received, context) -> payload = received);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
				payload = new DeathPortalPayload(DeathPortalPayload.NONE, 0));
		DeathPortalItem.setClientHooks(DeathPortalClient::state, (item, consumer) -> consumer.accept(new GeoRenderProvider() {
			private DeathPortalRenderer renderer;

			@Override
			public BuiltinModelItemRenderer getGeoItemRenderer() {
				// Créé au premier rendu : le jeu n'a pas fini de charger avant
				if (renderer == null) {
					renderer = new DeathPortalRenderer();
				}
				return renderer;
			}
		}));
	}

	private static DeathPortalItem.State state() {
		ClientWorld world = MinecraftClient.getInstance().world;
		if (world == null || payload.expireTime() == DeathPortalPayload.NONE) {
			return DeathPortalItem.State.EXPIRED;
		}
		long remaining = payload.expireTime() - world.getTime();
		if (remaining <= 0) {
			return DeathPortalItem.State.EXPIRED;
		}
		return remaining < payload.urgentTicks() ? DeathPortalItem.State.URGENT : DeathPortalItem.State.READY;
	}
}
