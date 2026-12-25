package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.melvunx.mobinvasion.item.DoorShieldBash;
import net.melvunx.mobinvasion.item.RibLauncher;
import net.melvunx.mobinvasion.item.RisenAxeWhirl;
import net.melvunx.mobinvasion.item.RisenBladeLunge;
import net.melvunx.mobinvasion.item.StuckShards;
import net.melvunx.mobinvasion.network.StuckShardsPayload;
import net.melvunx.mobinvasion.item.DrillWork;
import net.melvunx.mobinvasion.item.compass.CompassTargets;
import net.melvunx.mobinvasion.network.CompassTargetsPayload;
import net.melvunx.mobinvasion.network.DeathPortalPayload;
import net.melvunx.mobinvasion.network.DoorShieldBashPayload;
import net.melvunx.mobinvasion.network.DrillInputPayload;
import net.melvunx.mobinvasion.network.PlayerAnimationPayload;
import net.melvunx.mobinvasion.network.RibReloadPayload;
import net.melvunx.mobinvasion.network.RibSelectPayload;
import net.melvunx.mobinvasion.network.ShieldCooldownPayload;
import net.melvunx.mobinvasion.network.StunPayload;
import net.melvunx.mobinvasion.effect.Stun;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.LivingEntity;
import net.melvunx.mobinvasion.travel.DeathPoints;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.HashSet;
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
		PayloadTypeRegistry.playS2C().register(PlayerAnimationPayload.ID, PlayerAnimationPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(StunPayload.ID, StunPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ShieldCooldownPayload.ID, ShieldCooldownPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(StuckShardsPayload.ID, StuckShardsPayload.CODEC);
		EntityTrackingEvents.START_TRACKING.register((entity, player) -> {
			if (entity instanceof LivingEntity living) {
				StuckShards.onStartTracking(living, player);
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> StuckShards.onDeath(entity));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> Stun.reset());
		PayloadTypeRegistry.playC2S().register(DrillInputPayload.ID, DrillInputPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(DrillInputPayload.ID,
				(payload, context) -> DrillWork.setPressing(context.player(), payload.pressing()));
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(DrillWork::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> DrillWork.forget(handler.player.getUuid()));
		PayloadTypeRegistry.playC2S().register(DoorShieldBashPayload.ID, DoorShieldBashPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(DoorShieldBashPayload.ID,
				(payload, context) -> DoorShieldBash.start(context.player()));
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(DoorShieldBash::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> DoorShieldBash.forget(handler.player.getUuid()));
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(RisenBladeLunge::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> RisenBladeLunge.forget(handler.player.getUuid()));
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(RisenAxeWhirl::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> RisenAxeWhirl.forget(handler.player.getUuid()));
		PayloadTypeRegistry.playC2S().register(RibReloadPayload.ID, RibReloadPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(RibReloadPayload.ID,
				(payload, context) -> RibLauncher.requestReload(context.player()));
		PayloadTypeRegistry.playC2S().register(RibSelectPayload.ID, RibSelectPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(RibSelectPayload.ID,
				(payload, context) -> RibLauncher.select(context.player(), payload.kind()));
		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(RibLauncher::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> RibLauncher.forget(handler.player.getUuid()));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> DeathPoints.sync(handler.player));
		ServerTickEvents.END_SERVER_TICK.register(ModNetworking::sendCompassTargets);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SENT.remove(handler.player.getUuid()));
	}

	/** Montre le geste d'un joueur à lui-même et à tous ceux qui le voient. */
	public static void playAnimation(ServerPlayerEntity player, Identifier animation, Hand hand) {
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		PlayerAnimationPayload payload = new PlayerAnimationPayload(player.getId(), animation, arm == Arm.LEFT);
		Set<ServerPlayerEntity> viewers = new HashSet<>(PlayerLookup.tracking(player));
		viewers.add(player);
		for (ServerPlayerEntity viewer : viewers) {
			if (ServerPlayNetworking.canSend(viewer, PlayerAnimationPayload.ID)) {
				ServerPlayNetworking.send(viewer, payload);
			}
		}
	}

	public static void sendShieldCooldown(ServerPlayerEntity player, int ticks) {
		if (ServerPlayNetworking.canSend(player, ShieldCooldownPayload.ID)) {
			ServerPlayNetworking.send(player, new ShieldCooldownPayload(ticks));
		}
	}

	/** Prévient ceux qui voient l'entité (et le joueur lui-même) qu'elle est étourdie. */
	public static void sendStun(LivingEntity entity, int ticks) {
		StunPayload payload = new StunPayload(entity.getId(), ticks);
		Set<ServerPlayerEntity> viewers = new HashSet<>(PlayerLookup.tracking(entity));
		if (entity instanceof ServerPlayerEntity self) {
			viewers.add(self);
		}
		for (ServerPlayerEntity viewer : viewers) {
			if (ServerPlayNetworking.canSend(viewer, StunPayload.ID)) {
				ServerPlayNetworking.send(viewer, payload);
			}
		}
	}

	/** À tous ceux qui voient l'entité, elle comprise si c'est un joueur. */
	public static void sendStuckShards(LivingEntity entity, StuckShardsPayload payload) {
		Set<ServerPlayerEntity> viewers = new HashSet<>(PlayerLookup.tracking(entity));
		if (entity instanceof ServerPlayerEntity self) {
			viewers.add(self);
		}
		viewers.forEach(viewer -> sendStuckShards(viewer, payload));
	}

	public static void sendStuckShards(ServerPlayerEntity viewer, StuckShardsPayload payload) {
		if (ServerPlayNetworking.canSend(viewer, StuckShardsPayload.ID)) {
			ServerPlayNetworking.send(viewer, payload);
		}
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
