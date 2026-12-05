package net.melvunx.mobinvasion.portal;

/** Raison de la fermeture d'un portail, transmise à {@link PortalEntity#beginClosing}. */
public enum CloseReason {
	/** Dernière vague terminée : mobs tous sortis (naturel) ou tous tués (rituel). */
	COMPLETED,
	DAYBREAK,
	COMMAND,
	/** Portail rituel et difficulté passée en Paisible. */
	PEACEFUL,
	/** Le boss est sorti : le portail disparaît mais l'invasion continue. */
	BOSS_RELEASED
}
