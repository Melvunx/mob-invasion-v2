package net.melvunx.mobinvasion.portal;

/** Raison de la fermeture d'un portail, transmise à {@link PortalEntity#beginClosing}. */
public enum CloseReason {
	/** Dernier mob de la dernière vague sorti. */
	COMPLETED,
	DAYBREAK,
	COMMAND
}
