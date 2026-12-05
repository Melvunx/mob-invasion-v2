package net.melvunx.mobinvasion.item;

/** Ce que capte une balise : détermine l'animation jouée. */
public enum BeaconSignal {
	IDLE("idle"),
	/** Portail d'invasion ou rituel à portée. */
	INTERFERENCE("interference"),
	/** Portail d'invasion ou rituel tout près : la balise s'ouvre. */
	INTERFERENCE_OPEN("interference_open"),
	/** Portail jumeau actif à portée (réservé : les portails jumeaux ne sont pas encore codés). */
	CALM("interference_calm");

	private final String animation;

	BeaconSignal(String animation) {
		this.animation = animation;
	}

	public String animation() {
		return animation;
	}
}
