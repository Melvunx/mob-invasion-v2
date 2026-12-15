package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.item.PortableDrillItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector2f;

/** Vibration des bras pendant que la foreuse tourne, commune à la première et à la troisième personne. */
public final class DrillTremble {
	/** Radians par tick : deux rythmes sans rapport simple, pour que la secousse ne paraisse pas tourner en rond. */
	private static final float SIDE_SPEED = 2.9F;
	private static final float UP_SPEED = 3.7F;

	private DrillTremble() {
	}

	/** Vrai si la foreuse tenue par ce joueur est en marche. */
	public static boolean isActive(LivingEntity entity) {
		return entity instanceof PlayerEntity player && player.getMainHandStack().getItem() instanceof PortableDrillItem
				&& DrillClient.isAnimating(player.getMainHandStack());
	}

	/**
	 * @param time âge de l'entité en ticks, fraction comprise
	 * @return décalage (côté, haut) entre -1 et 1 ; chaque joueur est décalé pour ne pas vibrer à l'unisson
	 */
	public static Vector2f offset(float time, int entityId) {
		return new Vector2f(MathHelper.sin(time * SIDE_SPEED + entityId), MathHelper.sin(time * UP_SPEED + entityId));
	}
}
