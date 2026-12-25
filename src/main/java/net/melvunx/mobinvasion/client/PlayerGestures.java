package net.melvunx.mobinvasion.client;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.layered.modifier.AdjustmentModifier;
import com.zigythebird.playeranimcore.enums.PlayState;
import com.zigythebird.playeranimcore.math.Vec3f;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.DoorShieldBash;
import net.melvunx.mobinvasion.item.RibLauncher;
import net.melvunx.mobinvasion.item.RisenAxeWhirl;
import net.melvunx.mobinvasion.item.RisenBladeLunge;
import net.melvunx.mobinvasion.network.PlayerAnimationPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Gestes du joueur, joués par Player Animation Library quand le serveur le demande. Vue de l'extérieur
 * seulement : la première personne est gérée à part (PAL y afficherait un bras énorme).
 */
final class PlayerGestures {
	private static final Identifier LAYER = MobInvasion.id("gestures");
	/** PAL conseille 1500 et plus pour les actions de jeu : elles passent devant la marche et les émotes. */
	private static final int PRIORITY = 1500;
	private static final String LEFT_SUFFIX = "_left";

	/** Les joueurs dont le geste en cours pointe une arme : leurs bras suivent le regard. */
	private static final Set<PlayerEntity> AIMING = Collections.newSetFromMap(new WeakHashMap<>());

	private PlayerGestures() {
	}

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(PlayerGestures::faceForward);
		// Une « couche » d'animation par joueur, au repos tant qu'on ne lui demande rien
		PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, PRIORITY, player -> {
			PlayerAnimationController layer = new PlayerAnimationController(player,
					(controller, data, setter) -> PlayState.STOP);
			// Ajoute l'inclinaison du regard aux bras, comme vanilla le fait pour l'arc
			layer.addModifierLast(new AimGazeModifier(bone -> followGaze((PlayerEntity) player, layer, bone)));
			return layer;
		});
		ClientPlayNetworking.registerGlobalReceiver(PlayerAnimationPayload.ID, (payload, context) -> {
			if (context.player().getWorld().getEntityById(payload.entityId()) instanceof AbstractClientPlayerEntity player) {
				play(player, payload.animation(), payload.leftArm());
				RibStance.onGesture(player, payload.animation(), payload.leftArm() ? Arm.LEFT : Arm.RIGHT);
				RibDrumClient.onGesture(player, payload.animation(), payload.leftArm() ? Arm.LEFT : Arm.RIGHT);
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

	private static Optional<AdjustmentModifier.PartModifier> followGaze(PlayerEntity player,
			PlayerAnimationController layer, String bone) {
		if (!layer.isActive() || !(bone.equals("right_arm") || bone.equals("left_arm"))) {
			return Optional.empty();
		}
		float pitch = AIMING.contains(player) ? player.getPitch() * MathHelper.RADIANS_PER_DEGREE : 0;
		float roll = 0;
		// Le bras libre passe en plus le bouclier dans le dos
		RibStance.Stow stow = RibStance.stow(player, MinecraftClient.getInstance().getRenderTickCounter()
				.getTickDelta(false));
		if (stow != null && !stow.returning()
				&& bone.equals(stow.freeArm() == Arm.LEFT ? "left_arm" : "right_arm")) {
			pitch += stow.armPitch();
			roll = stow.armRoll();
		}
		if (pitch == 0 && roll == 0) {
			return Optional.empty();
		}
		return Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(pitch, 0, roll), new Vec3f(0, 0, 0)));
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
		if (animation.equals(RibLauncher.AIM) || animation.equals(RibLauncher.SHOOT)) {
			AIMING.add(player);
		} else {
			AIMING.remove(player);
		}
		if (animation.equals(RisenAxeWhirl.STOP)) {
			controller.stopTriggeredAnimation();
			return;
		}
		controller.triggerAnimation(leftArm ? animation.withSuffixedPath(LEFT_SUFFIX) : animation);
	}
}
