package net.melvunx.mobinvasion.client;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.easing.EasingType;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.PortableDrillItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector3f;

/**
 * Marche lourde quand on avance avec la foreuse en marche : animation PAL vue de l'extérieur, et en première
 * personne un creux à chaque pas, au même rythme.
 */
final class DrillWalk {
	private static final Identifier LAYER = MobInvasion.id("drill_walk_layer");
	/** player_animations/portable_drill.json. */
	private static final Identifier WALK = MobInvasion.id("drill_walk");
	/** Sous la couche des gestes (1500) : un coup joué pendant la marche passe devant. */
	private static final int PRIORITY = 1000;
	private static final int FADE_TICKS = 4;
	/** En dessous, les jambes sont pratiquement à l'arrêt. */
	private static final float MIN_LIMB_SPEED = 0.1F;

	/** Imposés par l'animation : un cycle d'une seconde, deux pas, le corps au plus bas à 0,1 s. */
	private static final float CYCLE_TICKS = 20;
	private static final float LOWEST_TICK = 2;
	/** Première personne, en blocs. */
	private static final float DIP = 0.05F;
	private static final float SWAY = 0.02F;
	/** Part gagnée ou perdue par tick à l'entrée et à la sortie de la marche. */
	private static final float WEIGHT_STEP = 1.0F / FADE_TICKS;

	/** Marche du joueur local : durée en ticks, et présence de l'effet en première personne (0 à 1). */
	private static int localTicks;
	private static float weight;
	private static float previousWeight;

	private DrillWalk() {
	}

	static void register() {
		PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, PRIORITY,
				player -> new PlayerAnimationController(player, (controller, data, setter) -> PlayState.STOP));
		ClientTickEvents.END_CLIENT_TICK.register(DrillWalk::tick);
	}

	/** Décalage à ajouter à la foreuse et aux mains du joueur local, en blocs. */
	static Vector3f firstPersonOffset(float tickDelta) {
		float strength = MathHelper.lerp(tickDelta, previousWeight, weight);
		if (strength <= 0) {
			return new Vector3f();
		}
		float time = localTicks + tickDelta;
		// Un creux par pas (deux par cycle), un balancement d'un côté puis de l'autre par cycle
		float dip = (MathHelper.cos((time - LOWEST_TICK) / (CYCLE_TICKS / 2) * MathHelper.TAU) + 1) / 2;
		float sway = MathHelper.sin(time / CYCLE_TICKS * MathHelper.TAU);
		return new Vector3f(SWAY * sway, -DIP * dip, 0).mul(strength);
	}

	private static void tick(MinecraftClient client) {
		if (client.world == null) {
			weight = previousWeight = 0;
			return;
		}
		boolean localWalking = false;
		for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
			boolean walking = isWalking(player);
			if (player == client.player) {
				localWalking = walking;
			}
			if (!(PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof PlayerAnimationController controller)) {
				continue;
			}
			if (walking && !controller.isActive()) {
				controller.replaceAnimationWithFade(
						AbstractFadeModifier.standardFadeIn(FADE_TICKS, EasingType.EASE_IN_OUT_SINE), WALK, true);
			} else if (!walking && controller.isActive()) {
				controller.stopTriggeredAnimation();
				controller.stop();
			}
		}
		previousWeight = weight;
		if (localWalking) {
			// Le cycle repart du début à chaque nouvelle marche, comme l'animation
			localTicks = weight == 0 ? 0 : localTicks + 1;
			weight = Math.min(1, weight + WEIGHT_STEP);
		} else {
			localTicks++;
			weight = Math.max(0, weight - WEIGHT_STEP);
		}
	}

	private static boolean isWalking(AbstractClientPlayerEntity player) {
		return player.getMainHandStack().getItem() instanceof PortableDrillItem
				&& DrillClient.isAnimating(player.getMainHandStack())
				&& player.limbAnimator.getSpeed() > MIN_LIMB_SPEED
				&& player.isOnGround() && !player.isInSneakingPose() && !player.isSwimming() && !player.hasVehicle()
				&& !player.isSpectator();
	}
}
