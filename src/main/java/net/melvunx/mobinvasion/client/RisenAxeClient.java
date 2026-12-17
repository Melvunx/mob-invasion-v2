package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.item.RisenAxeItem;
import net.melvunx.mobinvasion.item.RisenAxeWhirl;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

/**
 * Le Tourbillon vu par son porteur. La ligne de temps vient des mêmes messages que l'animation PAL
 * ({@link RisenAxeWhirl}) : chaque message démarre une phase, la suivante la remplace.
 */
public final class RisenAxeClient {
	private static final float TICKS_PER_SECOND = 20;
	private static final float LOOP_SECONDS = 0.44F;
	/** Colonnes : temps (s), centre, haut, profondeur, tangage°, lacet°, roulis° (voir {@link HeldKeyframes}). */
	private static final float[] HELD = {0, -0.06F, 0.10F, 0.12F, 16, -8, 0};
	/**
	 * Le tour vu du porteur : la hache reste à plat (roulis 90°, tangage fixe, donc la lame est horizontale) et
	 * c'est le lacet seul qui la fait tourner autour de la poignée, de 0° à 360° en un tour.
	 */
	private static final float CENTER = 0.30F;
	private static final float UP = 0.02F;
	private static final float DEPTH = -0.30F;
	private static final float PITCH = -12;
	private static final float ROLL = 90;

	private static float[] flat(float time, float yaw) {
		return new float[]{time, CENTER, UP, DEPTH, PITCH, yaw, ROLL};
	}

	/** Valeurs simulées par la session Item, les moins fiables : à régler en jeu. */
	private static final float[][] CHARGE = {
			{0.00F, 0, 0, 0, 0, 0, 0},
			{0.30F, -0.03F, 0.04F, 0.06F, 8, 0, 0},
			{0.70F, -0.05F, 0.08F, 0.10F, 14, -5, 0},
			{1.00F, -0.06F, 0.10F, 0.12F, 16, -8, 0}
	};
	private static final float[][] WHIRL = {
			{0.00F, -0.06F, 0.10F, 0.12F, 16, -8, 0},
			flat(0.11F, 0), flat(0.22F, 90), flat(0.33F, 180), flat(0.44F, 270),
			// 360° de lacet = identité : le tour se termine sans retour en arrière
			{0.55F, 0, 0, 0, 0, 360, 0}
	};
	/** Entrée de la boucle : de la pose de charge à la première pose du tour. */
	private static final float[][] START = {HELD, flat(0.11F, 0)};
	/** Un tour complet (0,44 s) à vitesse constante : 360° de lacet. */
	private static final float[][] LOOP = {
			flat(0.00F, 0), flat(0.11F, 90), flat(0.22F, 180), flat(0.33F, 270), flat(0.44F, 360)
	};
	/** Sortie : la hache finit son tour tout en revenant au repos. */
	private static final float[][] END = {
			flat(0.00F, 0), {0.33F, 0, 0, 0, 0, 360, 0}
	};

	private enum Phase {NONE, CHARGE, WHIRL, START, LOOP, END}

	private static Phase phase = Phase.NONE;
	private static int phaseStart;
	private static Arm phaseArm = Arm.RIGHT;

	private RisenAxeClient() {
	}

	/** Un geste du joueur local vient d'arriver du serveur : on avance la ligne de temps si c'est le nôtre. */
	static void onGesture(Identifier animation, Arm arm, int age) {
		Phase next;
		if (animation.equals(RisenAxeWhirl.CHARGE)) {
			next = Phase.CHARGE;
		} else if (animation.equals(RisenAxeWhirl.WHIRL)) {
			next = Phase.WHIRL;
		} else if (animation.equals(RisenAxeWhirl.WHIRL_START)) {
			next = Phase.START;
		} else if (animation.equals(RisenAxeWhirl.WHIRL_LOOP)) {
			next = Phase.LOOP;
		} else if (animation.equals(RisenAxeWhirl.WHIRL_END)) {
			next = Phase.END;
		} else if (animation.equals(RisenAxeWhirl.STOP)) {
			next = Phase.NONE;
		} else {
			return;
		}
		phase = next;
		phaseStart = age;
		phaseArm = arm;
	}

	/** Appelée par le mixin juste avant que vanilla dessine l'objet tenu. */
	public static void transform(AbstractClientPlayerEntity player, Hand hand, ItemStack stack, float tickDelta,
								 MatrixStack matrices) {
		if (phase == Phase.NONE || !(stack.getItem() instanceof RisenAxeItem)
				|| player != MinecraftClient.getInstance().player) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		if (arm != phaseArm) {
			return;
		}
		float time = (player.age - phaseStart + tickDelta) / TICKS_PER_SECOND;
		switch (phase) {
			case CHARGE -> HeldKeyframes.apply(CHARGE, time, arm, matrices, true);
			case WHIRL -> HeldKeyframes.apply(WHIRL, time, arm, matrices, false, true);
			case START -> HeldKeyframes.apply(START, time, arm, matrices, true);
			// La boucle tourne tant que le serveur n'a pas envoyé la sortie
			case LOOP -> HeldKeyframes.apply(LOOP, time % LOOP_SECONDS, arm, matrices, false, true);
			case END -> HeldKeyframes.apply(END, time, arm, matrices, false, true);
			default -> {
			}
		}
	}
}
