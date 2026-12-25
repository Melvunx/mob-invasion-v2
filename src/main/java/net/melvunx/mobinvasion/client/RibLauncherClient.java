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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Le Lance-côtes vu par son porteur : le choix du modèle (chargé ou vide) et le geste en première personne. Comme
 * pour la hache, la ligne de temps vient des messages d'animation envoyés par le serveur ({@link RibLauncher}).
 */
public final class RibLauncherClient {
	private static final float TICKS_PER_SECOND = 20;
	/**
	 * Visée « à travers la fourche » : l'arme vient vers le centre, monte et se rapproche de l'œil. Le temps des deux
	 * tables est la part d'armement (0 à 1), pas des secondes. Valeurs à régler en jeu ; colonnes : voir
	 * {@link HeldKeyframes}.
	 * Le lacet de -105° annule celui du display du modèle : à pleine charge, les deux pointes de la fourche sont à la
	 * même distance du visage. Ce qui doit bouger dans le repère de l'écran (recul, tremblement) s'applique donc
	 * <b>avant</b> cette table.
	 */
	private static final float[][] DRAW = {
			{0.00F, 0.00F, 0.00F, 0.00F, 0, 0, 0},
			{0.55F, 0.05F, 0.08F, 0.02F, 0, -63, 0},
			{1.00F, 0.06F, 0.12F, 0.07F, 0, -105, 0}
	};
	/** Recul au tir, ajouté à la pose où l'on a lâché : vers l'avant d'abord (les câbles claquent), puis retour. */
	private static final float[][] RECOIL = {
			{0.00F, 0, 0, 0, 0, 0},
			{0.05F, 0, 0.03F, -0.18F, -6, 0},
			{0.14F, 0, -0.02F, 0.08F, 10, 0},
			{0.45F, 0, 0, 0, 0, 0}
	};
	/** Tremblement à pleine charge, en blocs. */
	private static final float TREMBLE = 0.004F;
	/**
	 * Recharge : l'arme monte et bascule pour montrer le tambour, encaisse un à-coup quand il s'enclenche, puis
	 * revient. Les temps suivent ceux de {@link RibDrumClient}.
	 */
	private static final float[][] RELOAD = {
			{0.00F, 0, 0, 0, 0, 0, 0},
			{0.40F, 0.10F, 0.12F, -0.05F, 15, -30, 20},
			{1.15F, 0.10F, 0.12F, -0.05F, 15, -30, 20},
			{1.25F, 0.10F, 0.16F, -0.05F, 8, -30, 20},
			{1.40F, 0.10F, 0.12F, -0.05F, 15, -30, 20},
			{1.80F, 0, 0, 0, 0, 0, 0}
	};

	private enum Phase {NONE, AIM, SHOOT, RELOAD}

	private static Phase phase = Phase.NONE;
	private static int phaseStart;
	private static Arm phaseArm = Arm.RIGHT;
	/** Dernier armement vu (0 à 1) : le recul part de cette pose, sans saut. */
	private static float lastDraw;

	private RibLauncherClient() {
	}

	static void register() {
		// « pulling » et « pull », comme l'arc vanilla : le JSON du modèle s'en sert pour les câbles étirés
		ModelPredicateProviderRegistry.register(ModItems.RIB_LAUNCHER, MobInvasion.id("pulling"),
				(stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getActiveItem() == stack
						? 1.0F : 0.0F);
		ModelPredicateProviderRegistry.register(ModItems.RIB_LAUNCHER, MobInvasion.id("pull"),
				(stack, world, entity, seed) -> entity == null || entity.getActiveItem() != stack ? 0.0F
						: (float) entity.getItemUseTime() / RibLauncher.drawTicks(entity.getWorld(), stack));
		// Le « predicate » loaded du JSON du modèle : 0 sans munition, ce qui montre le modèle vide
		ModelPredicateProviderRegistry.register(ModItems.RIB_LAUNCHER, MobInvasion.id("loaded"),
				(stack, world, entity, seed) -> RibLauncherItem.drum(stack).isEmpty() ? 0.0F : 1.0F);
	}

	/**
	 * Part d'armement du joueur, de 0 à 1, ou -1 s'il ne vise pas. Lue directement sur l'usage en cours, et non sur
	 * le message du serveur : la pose suit le clic sans latence.
	 */
	public static float draw(PlayerEntity player, float tickDelta) {
		if (!player.isUsingItem() || !(player.getActiveItem().getItem() instanceof RibLauncherItem)) {
			return -1;
		}
		return Math.min(1.0F, (player.getItemUseTime() + tickDelta) / RibLauncher.drawTicks(player.getWorld(), player.getActiveItem()));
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
		if (!(stack.getItem() instanceof RibLauncherItem) || player != MinecraftClient.getInstance().player) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		float draw = draw(player, tickDelta);
		if (draw >= 0 && player.getActiveHand() == hand) {
			lastDraw = draw;
			if (draw >= 1) {
				float ticks = player.age + tickDelta;
				matrices.translate(TREMBLE * MathHelper.sin(ticks * 2.3F), TREMBLE * MathHelper.sin(ticks * 3.1F), 0);
			}
			HeldKeyframes.apply(DRAW, draw, arm, matrices, true);
			return;
		}
		if (phase == Phase.NONE || arm != phaseArm) {
			return;
		}
		float time = (player.age - phaseStart + tickDelta) / TICKS_PER_SECOND;
		switch (phase) {
			case SHOOT -> {
				// La pose de visée s'efface pendant que le recul se joue
				float left = 1 - MathHelper.clamp(time / RECOIL[RECOIL.length - 1][0], 0, 1);
				HeldKeyframes.apply(RECOIL, time, arm, matrices);
				HeldKeyframes.apply(DRAW, lastDraw * left, arm, matrices, true);
			}
			case RELOAD -> HeldKeyframes.apply(RELOAD, time, arm, matrices);
			default -> {
			}
		}
	}
}
