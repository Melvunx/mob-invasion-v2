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
 * devant), tangage et lacet en degrés. Pivot : la poignée.
 */
final class HeldKeyframes {
	private HeldKeyframes() {
	}

	/** @return {@code false} si le geste est fini (rien n'a été appliqué). */
	static boolean apply(float[][] keys, float time, Arm arm, MatrixStack matrices) {
		if (time < 0 || time >= keys[keys.length - 1][0]) {
			return false;
		}
		int next = 1;
		while (keys[next][0] < time) {
			next++;
		}
		float[] from = keys[next - 1];
		float[] to = keys[next];
		float t = smooth((time - from[0]) / (to[0] - from[0]));
		float[] value = new float[6];
		for (int i = 1; i < 6; i++) {
			value[i] = MathHelper.lerp(t, from[i], to[i]);
		}
		// « Vers le centre » : vers la gauche en main droite, vers la droite en main gauche ; le lacet suit le même sens
		int side = arm == Arm.LEFT ? 1 : -1;
		matrices.translate(side * value[1], value[2], value[3]);
		// Tangage négatif : la pointe part vers l'avant
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(value[4]));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * value[5]));
		return true;
	}

	/** Départ et arrivée en douceur. */
	private static float smooth(float t) {
		return t * t * (3 - 2 * t);
	}
}
