package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.melvunx.mobinvasion.item.DrillWork;
import net.melvunx.mobinvasion.item.compass.CompassTargets;
import net.melvunx.mobinvasion.network.CompassTargetsPayload;
import net.melvunx.mobinvasion.network.DeathPortalPayload;
import net.melvunx.mobinvasion.network.DrillInputPayload;
import net.melvunx.mobinvasion.travel.DeathPoints;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Paquets du mod et leur envoi (API réseau Fabric). */
public final class ModNetworking {
	private static final int COMPASS_INTERVAL_TICKS = 10;

	/** Dernier envoi à chaque joueur : on ne renvoie que ce qui change. */
	private static final Map<UUID, CompassTargetsPayload> SENT = new HashMap<>();

	private ModNetworking() {
	}

	public static void register() {
		PayloadTypeRegistry.playS2C().register(CompassTargetsPayload.ID, CompassTargetsPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(DeathPortalPayload.ID, DeathPortalPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(DrillInputPayload.ID, DrillInputPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(DrillInputPayload.ID,
				(payload, context) -> DrillWork.setPressing(context.player(), payload.pressing()));
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(DrillWork::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> DrillWork.forget(handler.player.getUuid()));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> DeathPoints.sync(handler.player));
		ServerTickEvents.END_SERVER_TICK.register(ModNetworking::sendCompassTargets);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SENT.remove(handler.player.getUuid()));
	}

	private static void sendCompassTargets(MinecraftServer server) {
		if (server.getTicks() % COMPASS_INTERVAL_TICKS != 0) {
			return;
		}
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			if (!player.getInventory().containsAny(Set.of(ModItems.DIMENSIONAL_COMPASS))
					|| !ServerPlayNetworking.canSend(player, CompassTargetsPayload.ID)) {
				continue;
			}
			CompassTargetsPayload payload = new CompassTargetsPayload(
					CompassTargets.nearestInvasion(player), CompassTargets.nearestTwin(player));
			if (!payload.equals(SENT.put(player.getUuid(), payload))) {
				ServerPlayNetworking.send(player, payload);
			}
		}
	}
}
