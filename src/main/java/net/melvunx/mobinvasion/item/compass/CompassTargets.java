package net.melvunx.mobinvasion.item.compass;

import net.melvunx.mobinvasion.portal.CompassIcon;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.portal.PortalRegistryState;
import net.melvunx.mobinvasion.portal.PortalType;
import net.melvunx.mobinvasion.portal.PortalTypes;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Optional;

/** Recherche, côté serveur, des portails que la boussole d'un joueur peut désigner. */
public final class CompassTargets {
	private CompassTargets() {
	}

	/**
	 * Portail d'invasion ou rituel (de n'importe quel joueur) le plus proche, dans la dimension du joueur
	 * et dans la limite de {@code compass_max_range}. Il vient de l'annuaire des portails : les chunks
	 * non chargés sont donc connus aussi.
	 */
	public static Optional<CompassTarget> nearestInvasion(ServerPlayerEntity player) {
		return PortalRegistryState.get(player.getServer())
				.nearest(player.getServerWorld(), player.getPos(), ModConfig.get().compassMaxRange())
				.map(found -> {
					PortalRegistryState.Entry entry = found.entry();
					return new CompassTarget(
							entry.ritual() ? CompassTarget.Kind.RITUAL : CompassTarget.Kind.INVASION,
							entry.pos(),
							PortalTypes.get(entry.portalType()).map(PortalType::compass).orElse(CompassIcon.UNKNOWN),
							entry.ritual() ? entry.activator() : Optional.empty());
				});
	}

	/** Réservé aux portails jumeaux. */
	public static Optional<CompassTarget> nearestTwin(ServerPlayerEntity player) {
		return Optional.empty();
	}
}
