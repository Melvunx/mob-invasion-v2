package net.melvunx.mobinvasion.item.compass;

import net.melvunx.mobinvasion.portal.CompassIcon;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.PortalOrigin;
import net.melvunx.mobinvasion.portal.PortalType;
import net.melvunx.mobinvasion.portal.PortalTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.TypeFilter;

import java.util.Comparator;
import java.util.Optional;

/** Recherche, côté serveur, des portails que la boussole d'un joueur peut désigner. */
public final class CompassTargets {
	private CompassTargets() {
	}

	/**
	 * Portail d'invasion ou rituel (de n'importe quel joueur) le plus proche, dans la dimension du joueur.
	 * Seuls les chunks chargés sont connus.
	 */
	public static Optional<CompassTarget> nearestInvasion(ServerPlayerEntity player) {
		return player.getServerWorld()
				.getEntitiesByType(TypeFilter.instanceOf(PortalEntity.class), portal -> !portal.isClosing())
				.stream()
				.min(Comparator.comparingDouble(player::squaredDistanceTo))
				.map(portal -> {
					boolean ritual = portal.getOrigin() == PortalOrigin.RITUAL;
					return new CompassTarget(
							ritual ? CompassTarget.Kind.RITUAL : CompassTarget.Kind.INVASION,
							portal.getBlockPos(),
							PortalTypes.get(portal.getPortalType()).map(PortalType::compass).orElse(CompassIcon.UNKNOWN),
							ritual ? Optional.ofNullable(portal.getActivator()) : Optional.empty());
				});
	}

	/** Réservé aux portails jumeaux. */
	public static Optional<CompassTarget> nearestTwin(ServerPlayerEntity player) {
		return Optional.empty();
	}
}
