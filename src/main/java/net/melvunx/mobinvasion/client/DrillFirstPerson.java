package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.DrillEquip;
import net.melvunx.mobinvasion.item.PortableDrillItem;
import net.melvunx.mobinvasion.item.TwoHandedItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector2f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoItem;

/**
 * Première personne d'un objet à deux mains : vanilla dessine soit un bras, soit un objet, jamais les deux.
 * On dessine donc l'objet puis les deux bras, chaque main posée sur une poignée du modèle.
 */
public final class DrillFirstPerson {
	/** En pixels du modèle de la foreuse : le manche, puis la poignée en bois posée sur le carter. */
	private static final Vector3f MAIN_GRIP = new Vector3f(0.0F, -7.5F, 0.0F);
	private static final Vector3f SUPPORT_GRIP = new Vector3f(0.0F, -0.5F, 5.0F);
	/** D'où partent les bras, hors de l'écran (repère de la caméra, côté droitier). */
	private static final Vector3f MAIN_SHOULDER = new Vector3f(0.95F, -0.85F, -0.3F);
	private static final Vector3f SUPPORT_SHOULDER = new Vector3f(0.0F, -0.9F, -0.85F);
	/** Place de l'objet tenu, reprise de vanilla. */
	private static final float ITEM_X = 0.56F;
	private static final float ITEM_Y = -0.52F;
	private static final float ITEM_Z = -0.72F;
	/** Modèle du bras vanilla, en pixels : pivot, centre du poignet, inclinaison au repos (radians). */
	private static final float PIVOT_X = 5.0F;
	private static final float PIVOT_Y = 2.0F;
	private static final float HAND_Y = 9.5F;
	/** Un bras vanilla est deux fois plus épais que le manche : affiné, le poing l'entoure sans le masquer. */
	private static final float ARM_THICKNESS = 0.7F;
	private static final float WIDE_CENTER_X = 1.0F;
	private static final float SLIM_CENTER_X = 0.5F;
	private static final float IDLE_ROLL = 0.1F;

	/** Amplitude de la vibration, en blocs. */
	private static final float TREMBLE = 0.012F;

	/** Foreuse rangée : descente en blocs, et nez qui pique en radians. */
	private static final float LOWERED_DROP = 0.7F;
	private static final float LOWERED_TILT = 0.7F;
	/** Petit à-coup quand la foreuse arrive en place, sur les derniers 20 % du dégainage. */
	private static final float SETTLE_DIP = 0.05F;

	private static boolean drawingArm;

	private DrillFirstPerson() {
	}

	/** Vrai pendant le dessin d'un bras : la pose à deux mains de la 3e personne ne doit pas s'y appliquer. */
	public static boolean isDrawingArm() {
		return drawingArm;
	}

	/**
	 * La foreuse descend lentement quand on la range : vanilla baisse l'objet en trois ticks.
	 *
	 * @param step  variation prévue par vanilla de la hauteur de l'objet principal
	 * @param shown objet encore affiché en main principale
	 */
	public static float slowHolster(float step, ItemStack shown) {
		AbstractClientPlayerEntity player = MinecraftClient.getInstance().player;
		if (player == null || !(shown.getItem() instanceof PortableDrillItem) || isHeld(player, shown)) {
			return step;
		}
		return Math.max(step, -1.0F / ModConfig.get().drillHolsterTicks());
	}

	/** Vrai si cet objet affiché est bien la foreuse actuellement en main (et pas celle qu'on est en train de ranger). */
	private static boolean isHeld(AbstractClientPlayerEntity player, ItemStack shown) {
		ItemStack held = player.getMainHandStack();
		return held.getItem() instanceof PortableDrillItem && GeoItem.getId(held) == GeoItem.getId(shown);
	}

	/** @return vrai si on a pris en charge cette main à la place de vanilla. */
	public static boolean render(HeldItemRenderer renderer, AbstractClientPlayerEntity player, Hand hand,
			ItemStack stack, float tickDelta, float equipProgress, MatrixStack matrices,
			VertexConsumerProvider vertices, int light) {
		if (player.isUsingSpyglass()) {
			return false;
		}
		if (hand == Hand.OFF_HAND) {
			// Les deux mains sont prises : l'objet secondaire (le totem, qui reste actif) n'est pas affiché
			return TwoHandedItem.isHeldBy(player);
		}
		if (!(stack.getItem() instanceof TwoHandedItem)) {
			return false;
		}
		boolean leftHanded = player.getMainArm() == Arm.LEFT;
		float side = leftHanded ? -1.0F : 1.0F;
		ModelTransformationMode mode = leftHanded
				? ModelTransformationMode.FIRST_PERSON_LEFT_HAND
				: ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;

		matrices.push();
		// Foreuse en main : tout le passage (ranger l'ancienne, sortir la nouvelle) suit notre compteur, sans
		// dépendre de l'objet que vanilla affiche encore. Rangée au profit d'un autre objet : descente vanilla.
		float lowered = equipProgress;
		float dip = 0.0F;
		if (player.getMainHandStack().getItem() instanceof PortableDrillItem) {
			lowered = DrillEquip.lowering(player, tickDelta);
			stack = DrillEquip.shownDrill(player);
			float progress = DrillEquip.progress(player, tickDelta);
			if (progress > 0.8F) {
				dip = MathHelper.sin((progress - 0.8F) / 0.2F * MathHelper.PI) * SETTLE_DIP;
			}
		}
		// Pas de balancement comme une pioche : une foreuse reste en place, son animation la fait vibrer
		matrices.translate(side * ITEM_X, ITEM_Y - lowered * LOWERED_DROP - dip, ITEM_Z);
		// Les épaules restent fixes : seules la foreuse et les mains bougent, les bras vibrent donc avec elle
		Vector3f tremble = new Vector3f();
		if (DrillTremble.isActive(player)) {
			Vector2f offset = DrillTremble.offset(player.age + tickDelta, player.getId());
			tremble.set(offset.x * TREMBLE, offset.y * TREMBLE, 0.0F);
		}
		// Le poids à chaque pas suit le même chemin que la vibration : foreuse et mains bougent ensemble
		tremble.add(DrillWalk.firstPersonOffset(tickDelta));
		matrices.push();
		matrices.translate(tremble.x, tremble.y, tremble.z);
		matrices.multiply(RotationAxis.POSITIVE_X.rotation(-lowered * LOWERED_TILT));
		renderer.renderItem(player, stack, mode, leftHanded, matrices, vertices, light);
		matrices.pop();

		if (!player.isInvisible()) {
			MatrixStack grips = gripMatrix(player, stack, mode, leftHanded);
			Vector3f mainHand = grips.peek().getPositionMatrix().transformPosition(toBlocks(MAIN_GRIP))
					.rotateX(-lowered * LOWERED_TILT).add(tremble);
			Vector3f supportHand = grips.peek().getPositionMatrix().transformPosition(toBlocks(SUPPORT_GRIP))
					.rotateX(-lowered * LOWERED_TILT).add(tremble);
			// Les épaules sont fixes à l'écran : on retire le décalage de l'objet déjà appliqué
			drawArm(player, player.getMainArm(), shoulder(MAIN_SHOULDER, side), mainHand, matrices, vertices, light);
			drawArm(player, player.getMainArm().getOpposite(), shoulder(SUPPORT_SHOULDER, side), supportHand,
					matrices, vertices, light);
		}
		matrices.pop();
		return true;
	}

	/**
	 * Refait la transformation « display » du modèle pour savoir où tombent les poignées : retoucher
	 * models/item/portable_drill.json déplace ainsi les mains avec l'objet.
	 */
	private static MatrixStack gripMatrix(AbstractClientPlayerEntity player, ItemStack stack,
			ModelTransformationMode mode, boolean leftHanded) {
		MatrixStack grips = new MatrixStack();
		MinecraftClient.getInstance().getItemRenderer().getModel(stack, player.getWorld(), player, player.getId())
				.getTransformation().getTransformation(mode).apply(leftHanded, grips);
		return grips;
	}

	/** Pixels du modèle → blocs, avec le léger rehaussement que GeckoLib applique aux items. */
	private static Vector3f toBlocks(Vector3f pixels) {
		return new Vector3f(pixels).div(16.0F).add(0.0F, 0.01F, 0.0F);
	}

	private static Vector3f shoulder(Vector3f rightHanded, float side) {
		return new Vector3f(side * rightHanded.x - side * ITEM_X, rightHanded.y - ITEM_Y, rightHanded.z - ITEM_Z);
	}

	/** Dessine un bras du joueur orienté de l'épaule vers la main, le poignet exactement sur la poignée. */
	private static void drawArm(AbstractClientPlayerEntity player, Arm arm, Vector3f shoulder, Vector3f hand,
			MatrixStack matrices, VertexConsumerProvider vertices, int light) {
		boolean right = arm == Arm.RIGHT;
		float sign = right ? -1.0F : 1.0F;
		float center = player.getSkinTextures().model() == SkinTextures.Model.SLIM ? SLIM_CENTER_X : WIDE_CENTER_X;
		Quaternionf idle = new Quaternionf().rotationZ(right ? IDLE_ROLL : -IDLE_ROLL);
		Vector3f axis = idle.transform(new Vector3f(0.0F, 1.0F, 0.0F));
		Vector3f wrist = idle.transform(new Vector3f(sign * center, HAND_Y, 0.0F))
				.add(sign * PIVOT_X, PIVOT_Y, 0.0F)
				.div(16.0F);
		Vector3f direction = new Vector3f(hand).sub(shoulder).normalize();

		matrices.push();
		matrices.translate(hand.x, hand.y, hand.z);
		matrices.multiply(new Quaternionf().rotationTo(axis, direction));
		matrices.scale(ARM_THICKNESS, 1.0F, ARM_THICKNESS);
		matrices.translate(-wrist.x, -wrist.y, -wrist.z);
		PlayerEntityRenderer renderer = (PlayerEntityRenderer) MinecraftClient.getInstance()
				.getEntityRenderDispatcher().getRenderer(player);
		drawingArm = true;
		try {
			if (right) {
				renderer.renderRightArm(matrices, vertices, light, player);
			} else {
				renderer.renderLeftArm(matrices, vertices, light, player);
			}
		} finally {
			drawingArm = false;
		}
		matrices.pop();
	}
}
