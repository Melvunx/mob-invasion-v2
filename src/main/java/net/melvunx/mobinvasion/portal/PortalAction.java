package net.melvunx.mobinvasion.portal;

import net.minecraft.util.StringIdentifiable;

/** Moments d'un portail qui ont une ou plusieurs variantes d'animation. */
public enum PortalAction implements StringIdentifiable {
	OPEN("open"),
	CLOSE("close"),
	EMIT("emit"),
	WAVE_START("wave_start"),
	BOSS_EMERGE("boss_emerge");

	private final String id;

	PortalAction(String id) {
		this.id = id;
	}

	/** Les actions ponctuelles passent par les animations déclenchables ; open et close suivent la phase. */
	public boolean isTriggered() {
		return this != OPEN && this != CLOSE;
	}

	@Override
	public String asString() {
		return id;
	}
}
