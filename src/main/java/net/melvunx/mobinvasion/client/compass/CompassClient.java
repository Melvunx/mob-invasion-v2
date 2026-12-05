package net.melvunx.mobinvasion.client.compass;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.compass.CompassMode;
import net.melvunx.mobinvasion.item.compass.CompassNeedle;
import net.melvunx.mobinvasion.item.compass.CompassTarget;
import net.melvunx.mobinvasion.item.compass.DimensionalCompassItem;
import net.melvunx.mobinvasion.network.CompassTargetsPayload;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

import java.util.Optional;

/** Côté client de la boussole : cibles reçues du serveur, aiguille et cartouche à l'écran. */
public final class CompassClient {
	private static CompassTargetsPayload targets = CompassTargetsPayload.EMPTY;

	private CompassClient() {
	}

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(CompassTargetsPayload.ID, (payload, context) -> targets = payload);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> targets = CompassTargetsPayload.EMPTY);
		ModelPredicateProviderRegistry.register(ModItems.DIMENSIONAL_COMPASS, MobInvasion.id("needle"),
				(stack, world, entity, seed) -> CompassNeedle.predicate(needle(stack, entity)));
		HudRenderCallback.EVENT.register(new CompassHud()::render);
	}

	static Optional<CompassTarget> target(CompassMode mode) {
		return mode == CompassMode.INVASION ? targets.invasion() : targets.twin();
	}

	/** Seule la boussole du joueur local s'allume : au sol, dans un cadre ou chez les autres, elle reste éteinte. */
	private static int needle(ItemStack stack, LivingEntity holder) {
		if (holder == null || holder != MinecraftClient.getInstance().player) {
			return CompassNeedle.OFF;
		}
		return target(DimensionalCompassItem.mode(stack))
				.map(target -> CompassNeedle.state(target.kind(), CompassNeedle.direction(holder.getYaw(),
						target.pos().getX() + 0.5 - holder.getX(), target.pos().getZ() + 0.5 - holder.getZ())))
				.orElse(CompassNeedle.OFF);
	}
}
