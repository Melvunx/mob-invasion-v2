package net.melvunx.mobinvasion.effect;

/** Un mob qui a des actions en cours hors de ses objectifs (coup en préparation, par exemple). */
public interface Interruptible {
	void interrupt();
}
