package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.item.RisenBladeItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

/**
 * La Fente de la Lame du déterré vue par son porteur. Vue de l'extérieur, c'est l'animation PAL envoyée par le
 * serveur ({@link PlayerGestures}) ; ici, le geste de l'objet en première personne, déclenché par ce même message.
 */
public final class RisenBladeClient {
	private static final float TICKS_PER_SECOND = 20;
	/**
	 * Valeurs de la session Item (simulées, à régler en jeu : si l'écran est trop écrasé, mettre −80° au lieu de
	 * −88° à l'impact). Colonnes : voir {@link HeldKeyframes}.
	 */
	private static final float[][] LUNGE = {
			{0.00F, 0, 0, 0, 0, 0},
			{0.50F, -0.02F, -0.03F, 0.10F, 10, 0},
			{0.62F, 0.12F, 0.03F, -0.12F, -42, 6},
			{0.75F, 0.26F, 0.08F, -0.30F, -88, 14},
			{1.20F, 0.24F, 0.07F, -0.28F, -84, 13},
			{1.45F, 0.22F, 0.06F, -0.26F, -80, 12},
			{1.80F, 0, 0, 0, 0, 0}
	};

	private static int lungeStart = Integer.MIN_VALUE;
	private static Arm lungeArm;

	private RisenBladeClient() {
	}

	/** Le serveur vient de lancer la Fente du joueur local. */
	static void startLunge(Arm arm, int age) {
		lungeArm = arm;
		lungeStart = age;
	}

	/** Appelée par le mixin juste avant que vanilla dessine l'objet tenu. */
	public static void transform(AbstractClientPlayerEntity player, Hand hand, ItemStack stack, float tickDelta,
								 MatrixStack matrices) {
		if (!(stack.getItem() instanceof RisenBladeItem) || player != MinecraftClient.getInstance().player) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		if (arm == lungeArm) {
			HeldKeyframes.apply(LUNGE, (player.age - lungeStart + tickDelta) / TICKS_PER_SECOND, arm, matrices);
		}
	}
}
