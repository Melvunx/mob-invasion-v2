package net.melvunx.mobinvasion.portal;

import java.util.Locale;

/** Phases d'un portail, de son ouverture à sa disparition. */
public enum PortalPhase {
	OPENING,
	WAVE,
	BETWEEN_WAVES,
	BOSS,
	CLOSING;

	public String translationKey() {
		return "portal_phase.mob-invasion." + name().toLowerCase(Locale.ROOT);
	}
}
