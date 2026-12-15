package net.melvunx.mobinvasion.client;

import net.minecraft.util.math.MathHelper;

/** La tête d'une entité étourdie dessine lentement un cercle. Angles en radians, communs à tous les modèles. */
public final class StunHead {
	/** Radians par tick : un tour en environ 2 s. */
	private static final float SPEED = 0.16F;

	private StunHead() {
	}

	public static float pitch(float time) {
		return 0.2F + MathHelper.cos(time * SPEED) * 0.2F;
	}

	public static float yaw(float time) {
		return MathHelper.sin(time * SPEED) * 0.3F;
	}

	public static float roll(float time) {
		return MathHelper.sin(time * SPEED) * 0.25F;
	}
}
