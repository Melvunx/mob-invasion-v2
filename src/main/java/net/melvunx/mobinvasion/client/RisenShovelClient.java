package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.item.RisenShovelItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * Le coup de la Pelle du déterré : à chaque swing, animation PAL vue de l'extérieur, et à la première
 * personne un geste lourd qui remplace le balancement vanilla (qui s'additionnerait sinon).
 */
public final class RisenShovelClient {
	private static final float TICKS_PER_SECOND = 20;
	/**
	 * Valeurs de la session Item (simulées, à régler en jeu) : temps en secondes, puis vers le centre, vers le
	 * haut, profondeur en blocs (négatif : devant), tangage et lacet en degrés. Pivot : la poignée.
	 */
	private static final float[][] SWING = {
			{0.00F, 0, 0, 0, 0, 0},
			{0.12F, -0.02F, 0.10F, 0.04F, 8, 0},
			{0.22F, 0.10F, -0.10F, -0.35F, -105, 8},
			{0.30F, 0.08F, -0.06F, -0.28F, -95, 6},
			{0.40F, 0.03F, -0.02F, -0.10F, -50, 2},
			{0.52F, 0, 0, 0, 0, 0}
	};

	private static int swingStart = Integer.MIN_VALUE;
	private static Arm swingArm;

	private RisenShovelClient() {
	}

	/** Un joueur commence un swing avec la pelle dans cette main : on joue le coup. */
	public static void onSwing(AbstractClientPlayerEntity player, Hand hand) {
		if (!(player.getStackInHand(hand).getItem() instanceof RisenShovelItem)) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		PlayerGestures.playLocal(player, RisenShovelItem.SWING_ANIMATION, arm == Arm.LEFT);
		if (player == MinecraftClient.getInstance().player) {
			swingStart = player.age;
			swingArm = arm;
		}
	}

	/** Pendant un coup de pelle, vanilla ne balance plus l'objet : le geste ci-dessous le remplace. */
	public static float swingProgress(float vanilla) {
		AbstractClientPlayerEntity player = MinecraftClient.getInstance().player;
		return player != null && player.getStackInHand(player.preferredHand).getItem() instanceof RisenShovelItem
				? 0 : vanilla;
	}

	/** Appelée par le mixin juste avant que vanilla dessine l'objet tenu. */
	public static void transform(AbstractClientPlayerEntity player, Hand hand, ItemStack stack, float tickDelta,
								 MatrixStack matrices) {
		if (!(stack.getItem() instanceof RisenShovelItem) || player != MinecraftClient.getInstance().player) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		float time = (player.age - swingStart + tickDelta) / TICKS_PER_SECOND;
		if (arm != swingArm || time < 0 || time >= SWING[SWING.length - 1][0]) {
			return;
		}
		int next = 1;
		while (SWING[next][0] < time) {
			next++;
		}
		float[] from = SWING[next - 1];
		float[] to = SWING[next];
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
	}

	/** Départ et arrivée en douceur. */
	private static float smooth(float t) {
		return t * t * (3 - 2 * t);
	}
}
