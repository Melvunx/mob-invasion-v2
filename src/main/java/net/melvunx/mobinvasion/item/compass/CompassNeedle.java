package net.melvunx.mobinvasion.item.compass;

import net.minecraft.util.math.MathHelper;

/**
 * État affiché par l'aiguille, partagé entre le datagen (modèles) et le client (prédicat).
 * 0 = éteinte ; puis 32 directions par couleur. Direction 00 = devant, sens horaire.
 */
public final class CompassNeedle {
	public static final int DIRECTIONS = 32;
	public static final int OFF = 0;
	/** Diviseur du prédicat de modèle : une puissance de 2, pour des seuils exacts en virgule flottante. */
	private static final float PREDICATE_SCALE = 128;

	private CompassNeedle() {
	}

	public static int state(CompassTarget.Kind kind, int direction) {
		return 1 + kind.ordinal() * DIRECTIONS + direction;
	}

	public static float predicate(int state) {
		return state / PREDICATE_SCALE;
	}

	/** @param yaw regard du porteur ; {@code dx}, {@code dz} vecteur vers la cible */
	public static int direction(float yaw, double dx, double dz) {
		double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
		double relative = MathHelper.wrapDegrees(targetYaw - yaw);
		return Math.floorMod((int) Math.round(relative / (360.0 / DIRECTIONS)), DIRECTIONS);
	}
}
