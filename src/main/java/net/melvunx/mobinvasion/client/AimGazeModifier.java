package net.melvunx.mobinvasion.client;

import com.zigythebird.playeranimcore.animation.layered.modifier.AdjustmentModifier;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import org.joml.Matrix3f;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.function.Function;

/**
 * Incline les deux bras avec le regard pendant la visée, comme un seul bloc autour de la ligne des épaules.
 * <p>
 * Additionner l'inclinaison à l'angle X (ce que fait AdjustmentModifier) ne suffit pas : un os applique X
 * <em>avant</em> Y et Z. Sur un bras très tourné (le bras gauche qui tient la corde), l'axe n'est alors plus
 * celui des épaules et le bras part sur le côté. Ici la rotation du regard est appliquée <em>après</em> celle
 * de l'animation.
 */
final class AimGazeModifier extends AdjustmentModifier {
	AimGazeModifier(Function<String, Optional<PartModifier>> source) {
		super(source);
	}

	@Override
	protected void transformBone(PlayerAnimBone bone, PartModifier modifier, float fade) {
		float pitch = modifier.rotation().x() * fade;
		float roll = modifier.rotation().z() * fade;

		// Rotation finale = regard × animation (ordre ZYX des ModelPart), puis retour en angles
		Vector3f angles = new Matrix3f().rotationZ(roll).rotateX(pitch)
				.mul(new Matrix3f().rotationZYX(bone.getRotZ(), bone.getRotY(), bone.getRotX()))
				.getEulerAnglesZYX(new Vector3f());
		bone.updateRotation(angles.x, angles.y, angles.z);

		// Le décalage du bras tourne avec lui. L'axe Y des animations est l'inverse de celui du modèle.
		Vector3f offset = new Vector3f(bone.getPosX(), -bone.getPosY(), bone.getPosZ()).rotateX(pitch);
		bone.updatePosition(offset.x, -offset.y, offset.z);
	}
}
