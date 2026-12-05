package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.BeaconSignal;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Palier d'interférence des balises, d'après la distance entre le joueur local et le portail le plus proche.
 * Purement visuel : calculé par le client à partir des entités qu'il connaît.
 */
public class BeaconSignalDetector {
	/** Marge pour sortir d'un palier : évite le clignotement quand on reste sur un seuil. */
	private static final double HYSTERESIS = 1.0;

	private BeaconSignal signal = BeaconSignal.IDLE;

	public BeaconSignal signal() {
		return signal;
	}

	public void tick(MinecraftClient client) {
		signal = detect(client.player);
	}

	private BeaconSignal detect(PlayerEntity player) {
		if (player == null) {
			return BeaconSignal.IDLE;
		}
		ModConfig config = ModConfig.get();
		double radius = config.beaconInterferenceRadius();
		double openRadius = Math.min(config.beaconInterferenceOpenRadius(), radius);
		double nearest = player.getWorld()
				.getEntitiesByClass(PortalEntity.class, player.getBoundingBox().expand(radius + HYSTERESIS), portal -> true)
				.stream()
				.mapToDouble(player::distanceTo)
				.min()
				.orElse(Double.MAX_VALUE);

		if (nearest < openRadius + (signal == BeaconSignal.INTERFERENCE_OPEN ? HYSTERESIS : 0)) {
			return BeaconSignal.INTERFERENCE_OPEN;
		}
		if (nearest <= radius + (signal != BeaconSignal.IDLE ? HYSTERESIS : 0)) {
			return BeaconSignal.INTERFERENCE;
		}
		return BeaconSignal.IDLE;
	}
}
