package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.item.RisenShovelItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;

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

	/**
	 * Creuser, vu du porteur : la pelle passe à plat (lacet 90° autour du manche, puis tangage vers l'avant : la
	 * partie plate devient parallèle au sol), s'enfonce, puis la terre est jetée par-dessus l'épaule.
	 */
	private static final float[][] DIG = {
			{0.00F, 0, 0, 0, 0, 0},
			{0.09F, 0.00F, 0.08F, 0.04F, -45, 40},
			{0.18F, 0.05F, -0.12F, -0.18F, -100, 90},
			{0.25F, 0.05F, -0.13F, -0.18F, -104, 90},
			{0.37F, -0.08F, 0.14F, 0.06F, -40, 90},
			{0.50F, 0, 0, 0, 0, 0}
	};
	/** Durée du geste en première personne (0,5 s) : assez court pour suivre le rythme du minage. */
	private static final int DIG_FIRST_PERSON_TICKS = 10;
	/** Durée de l'animation vue des autres (1,0 s) : plus lente, pour rester lisible. */
	private static final int DIG_TICKS = 20;

	private static int swingStart = Integer.MIN_VALUE;
	private static Arm swingArm;
	private static boolean swingIsDig;
	/** Âge du joueur au dernier départ d'un geste de creusage : un nouveau swing de minage ne le relance pas. */
	private static final java.util.Map<java.util.UUID, Integer> DIG_STARTS = new java.util.HashMap<>();

	private RisenShovelClient() {
	}

	/** Un joueur commence un swing avec la pelle dans cette main : on joue le coup. */
	public static void onSwing(AbstractClientPlayerEntity player, Hand hand) {
		if (!(player.getStackInHand(hand).getItem() instanceof RisenShovelItem)) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		boolean dig = isDigging(player);
		boolean playGesture = true;
		if (dig) {
			// Casser un bloc fait swinguer toutes les 2-3 ticks : le geste de creusage va jusqu'au bout avant de recommencer
			Integer started = DIG_STARTS.get(player.getUuid());
			playGesture = started == null || player.age < started || player.age - started >= DIG_TICKS;
			if (playGesture) {
				DIG_STARTS.put(player.getUuid(), player.age);
			}
		}
		if (playGesture) {
			PlayerGestures.playLocal(player, dig ? RisenShovelItem.DIG_ANIMATION : RisenShovelItem.SWING_ANIMATION,
					arm == Arm.LEFT);
		}
		if (player == MinecraftClient.getInstance().player) {
			// Le geste en première personne est plus court que celui des autres : il redémarre à son propre rythme
			boolean running = dig && swingIsDig && swingArm == arm && player.age >= swingStart
					&& player.age - swingStart < DIG_FIRST_PERSON_TICKS;
			if (!running) {
				swingIsDig = dig;
				swingArm = arm;
				swingStart = player.age;
			}
		}
	}

	/** Le coup vise un bloc (on creuse) plutôt qu'un mob ou le vide (on frappe). */
	private static boolean isDigging(AbstractClientPlayerEntity player) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (player == client.player) {
			return client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.BLOCK;
		}
		return player.raycast(player.getBlockInteractionRange(), 1.0F, false).getType() == HitResult.Type.BLOCK;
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
		HeldKeyframes.apply(swingIsDig ? DIG : SWING, time, arm, matrices);
	}
}
