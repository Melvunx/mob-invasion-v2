package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.RibLauncher;
import net.melvunx.mobinvasion.item.RibLauncherItem;
import net.melvunx.mobinvasion.item.RisenAxeWhirl;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

/**
 * Le Lance-côtes vu par son porteur : le choix du modèle (chargé ou vide) et le geste en première personne. Comme
 * pour la hache, la ligne de temps vient des messages d'animation envoyés par le serveur ({@link RibLauncher}).
 */
public final class RibLauncherClient {
	private static final float TICKS_PER_SECOND = 20;
	/** Valeurs estimées par la session Item, non simulées : à régler en jeu. Colonnes : voir {@link HeldKeyframes}. */
	private static final float[] AIM_POSE = {0.15F, 0, 0, -0.10F, 0, 0};
	private static final float[][] AIM = {{0, 0, 0, 0, 0, 0}, AIM_POSE};
	private static final float[][] SHOOT = {
			{0.00F, 0, 0, -0.10F, 0, 0},
			{0.05F, 0, 0.02F, 0.10F, 6, 0},
			{0.45F, 0, 0, 0, 0, 0}
	};
	private static final float[][] RELOAD = {
			{0.00F, 0, 0, 0, 0, 0},
			{0.60F, -0.10F, -0.05F, -0.15F, 25, -10},
			{1.20F, -0.10F, -0.05F, -0.15F, 25, -10},
			{1.80F, 0, 0, 0, 0, 0}
	};

	private enum Phase {NONE, AIM, SHOOT, RELOAD}

	private static Phase phase = Phase.NONE;
	private static int phaseStart;
	private static Arm phaseArm = Arm.RIGHT;

	private RibLauncherClient() {
	}

	static void register() {
		// Le « predicate » loaded du JSON du modèle : 0 sans munition, ce qui montre le modèle vide
		ModelPredicateProviderRegistry.register(ModItems.RIB_LAUNCHER, MobInvasion.id("loaded"),
				(stack, world, entity, seed) -> RibLauncherItem.drum(stack).isEmpty() ? 0.0F : 1.0F);
	}

	/** Un geste du joueur local vient d'arriver du serveur. */
	static void onGesture(Identifier animation, Arm arm, int age) {
		Phase next;
		if (animation.equals(RibLauncher.AIM)) {
			next = Phase.AIM;
		} else if (animation.equals(RibLauncher.SHOOT)) {
			next = Phase.SHOOT;
		} else if (animation.equals(RibLauncher.RELOAD)) {
			next = Phase.RELOAD;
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
		if (phase == Phase.NONE || !(stack.getItem() instanceof RibLauncherItem)
				|| player != MinecraftClient.getInstance().player) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		if (arm != phaseArm) {
			return;
		}
		float time = (player.age - phaseStart + tickDelta) / TICKS_PER_SECOND;
		switch (phase) {
			// La visée se tient tant que le serveur n'a pas envoyé le tir ou l'annulation
			case AIM -> HeldKeyframes.apply(AIM, time, arm, matrices, true);
			case SHOOT -> HeldKeyframes.apply(SHOOT, time, arm, matrices);
			case RELOAD -> HeldKeyframes.apply(RELOAD, time, arm, matrices);
			default -> {
			}
		}
	}
}
