package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.item.RisenShovelItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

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
		if (player == null) {
			return vanilla;
		}
		// preferredHand vaut null tant que le joueur n'a rien swingé : même repli que vanilla
		Hand hand = player.preferredHand != null ? player.preferredHand : Hand.MAIN_HAND;
		return player.getStackInHand(hand).getItem() instanceof RisenShovelItem ? 0 : vanilla;
	}

	/** Appelée par le mixin juste avant que vanilla dessine l'objet tenu. */
	public static void transform(AbstractClientPlayerEntity player, Hand hand, ItemStack stack, float tickDelta,
								 MatrixStack matrices) {
		if (!(stack.getItem() instanceof RisenShovelItem) || player != MinecraftClient.getInstance().player) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		float time = (player.age - swingStart + tickDelta) / TICKS_PER_SECOND;
		if (arm != swingArm) {
			return;
		}
		HeldKeyframes.apply(SWING, time, arm, matrices);
	}
}
