package net.melvunx.mobinvasion.client;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.DoorShieldBash;
import net.melvunx.mobinvasion.item.RisenAxeWhirl;
import net.melvunx.mobinvasion.item.RisenBladeLunge;
import net.melvunx.mobinvasion.network.PlayerAnimationPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

/**
 * Gestes du joueur, joués par Player Animation Library quand le serveur le demande. Vue de l'extérieur
 * seulement : la première personne est gérée à part (PAL y afficherait un bras énorme).
 */
final class PlayerGestures {
	private static final Identifier LAYER = MobInvasion.id("gestures");
	/** PAL conseille 1500 et plus pour les actions de jeu : elles passent devant la marche et les émotes. */
	private static final int PRIORITY = 1500;
	private static final String LEFT_SUFFIX = "_left";

	private PlayerGestures() {
	}

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(PlayerGestures::faceForward);
		// Une « couche » d'animation par joueur, au repos tant qu'on ne lui demande rien
		PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, PRIORITY,
				player -> new PlayerAnimationController(player, (controller, data, setter) -> PlayState.STOP));
		ClientPlayNetworking.registerGlobalReceiver(PlayerAnimationPayload.ID, (payload, context) -> {
			if (context.player().getWorld().getEntityById(payload.entityId()) instanceof AbstractClientPlayerEntity player) {
				play(player, payload.animation(), payload.leftArm());
				if (player == context.player() && payload.animation().equals(DoorShieldBash.ANIMATION)) {
					DoorShieldFirstPerson.startBash(payload.leftArm() ? Arm.LEFT : Arm.RIGHT, player.age);
				}
				if (player == context.player()) {
					Arm gestureArm = payload.leftArm() ? Arm.LEFT : Arm.RIGHT;
					RisenAxeClient.onGesture(payload.animation(), gestureArm, player.age);
					RibLauncherClient.onGesture(payload.animation(), gestureArm, player.age);
				}
				if (player == context.player() && payload.animation().equals(RisenBladeLunge.ANIMATION)) {
					RisenBladeClient.startLunge(payload.leftArm() ? Arm.LEFT : Arm.RIGHT, player.age);
				}
			}
		});
	}

	/**
	 * Pendant un geste, le torse suit le regard, comme vanilla le fait pendant un coup de bras : sinon le bras
	 * part de travers quand le corps est resté tourné.
	 */
	private static void faceForward(MinecraftClient client) {
		if (client.world == null) {
			return;
		}
		for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
			if (PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof PlayerAnimationController controller
					&& controller.isActive()) {
				player.setBodyYaw(player.getHeadYaw());
			}
		}
	}

	/** Geste joué sur place (sans passer par le serveur) : le coup de pelle suit le swing que le client voit déjà. */
	static void playLocal(AbstractClientPlayerEntity player, Identifier animation, boolean leftArm) {
		play(player, animation, leftArm);
	}

	private static void play(AbstractClientPlayerEntity player, Identifier animation, boolean leftArm) {
		if (!(PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof PlayerAnimationController controller)) {
			return;
		}
		if (animation.equals(RisenAxeWhirl.STOP)) {
			controller.stopTriggeredAnimation();
			return;
		}
		controller.triggerAnimation(leftArm ? animation.withSuffixedPath(LEFT_SUFFIX) : animation);
	}
}
