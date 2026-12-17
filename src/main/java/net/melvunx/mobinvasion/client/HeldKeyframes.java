package net.melvunx.mobinvasion.client;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * Applique à l'objet tenu en première personne un geste décrit par des images clés. Partagé par les armes du
 * déterré : chacune fournit sa table, et ce code fait l'interpolation et gère la main gauche.
 *
 * <p>Une ligne de la table : temps en secondes, vers le centre, vers le haut, profondeur en blocs (négatif :
 * devant), tangage, lacet et (facultatif) roulis en degrés. Pivot : la poignée.
 */
final class HeldKeyframes {
	private HeldKeyframes() {
	}

	/** @return {@code false} si le geste est fini (rien n'a été appliqué). */
	static boolean apply(float[][] keys, float time, Arm arm, MatrixStack matrices) {
		return apply(keys, time, arm, matrices, false);
	}

	/**
	 * @param hold garde la dernière pose une fois le temps dépassé (une charge qu'on tient), au lieu de s'arrêter
	 */
	static boolean apply(float[][] keys, float time, Arm arm, MatrixStack matrices, boolean hold) {
		return apply(keys, time, arm, matrices, hold, false);
	}

	/**
	 * @param linear interpole en ligne droite au lieu d'adoucir chaque segment : pour une rotation continue
	 *               (le tourbillon), l'adoucissement ferait pulser la vitesse à chaque image clé
	 */
	static boolean apply(float[][] keys, float time, Arm arm, MatrixStack matrices, boolean hold, boolean linear) {
		float end = keys[keys.length - 1][0];
		if (time < 0 || (time >= end && !hold)) {
			return false;
		}
		time = Math.min(time, end - 0.0001F);
		int next = 1;
		while (keys[next][0] < time) {
			next++;
		}
		float[] from = keys[next - 1];
		float[] to = keys[next];
		float t = (time - from[0]) / (to[0] - from[0]);
		if (!linear) {
			t = smooth(t);
		}
		float[] value = new float[7];
		for (int i = 1; i < from.length; i++) {
			value[i] = MathHelper.lerp(t, from[i], to[i]);
		}
		// « Vers le centre » : vers la gauche en main droite, vers la droite en main gauche ; le lacet suit le même sens
		int side = arm == Arm.LEFT ? 1 : -1;
		matrices.translate(side * value[1], value[2], value[3]);
		// Tangage négatif : la pointe part vers l'avant
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(value[4]));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * value[5]));
		// Roulis (colonne facultative) : même sens que le lacet
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * value[6]));
		return true;
	}

	/** Départ et arrivée en douceur. */
	private static float smooth(float t) {
		return t * t * (3 - 2 * t);
	}
}
