package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.melvunx.mobinvasion.item.DoorShieldItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Le Bouclier-porte vu en première personne. Vanilla passe d'un coup du modèle au repos au modèle de blocage :
 * ici on glisse de l'un à l'autre (positions lues dans les deux JSON, donc réglables dans Blockbench), et on
 * ajoute l'élan du coup de bouclier.
 */
public final class DoorShieldFirstPerson {
	/** Vanilla ne bloque qu'après 5 ticks : le bouclier arrive en place quand il protège. */
	private static final float RAISE_TICKS = 5;
	private static final float LOWER_TICKS = 6;
	/** Coup de bouclier : temps en ticks, puis décalage vers le centre, vers le haut et en z (négatif : devant). */
	private static final float[][] BASH = {
			{0, 0, 0, 0},
			{2, -0.03F, -0.02F, 0.10F},
			{4, 0.10F, 0.06F, -0.25F},
			{6, 0.09F, 0.05F, -0.21F},
			{10, 0, 0, 0}
	};

	/** Avancement du blocage de chaque main, au tick précédent et au tick courant : 0 = repos, 1 = levé. */
	private static final float[] previous = new float[Hand.values().length];
	private static final float[] raised = new float[Hand.values().length];
	/** Position de blocage de chaque bras, retenue pour pouvoir en redescendre. */
	private static final Transformation[] blocking = new Transformation[Arm.values().length];
	private static Arm bashArm;
	private static int bashStart;

	private DoorShieldFirstPerson() {
	}

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(DoorShieldFirstPerson::tick);
	}

	static void startBash(Arm arm, int age) {
		bashArm = arm;
		bashStart = age;
	}

	private static void tick(MinecraftClient client) {
		ClientPlayerEntity player = client.player;
		if (player == null) {
			return;
		}
		for (Hand hand : Hand.values()) {
			int i = hand.ordinal();
			previous[i] = raised[i];
			if (!(player.getStackInHand(hand).getItem() instanceof DoorShieldItem)) {
				previous[i] = raised[i] = 0;
			} else if (player.isUsingItem() && player.getActiveHand() == hand) {
				raised[i] = Math.min(1, raised[i] + 1 / RAISE_TICKS);
			} else {
				raised[i] = Math.max(0, raised[i] - 1 / LOWER_TICKS);
			}
		}
	}

	/** Appelée par le mixin juste avant que vanilla dessine l'objet tenu. */
	public static void transform(AbstractClientPlayerEntity player, Hand hand, ItemStack stack, float tickDelta,
								 MatrixStack matrices) {
		if (!(stack.getItem() instanceof DoorShieldItem)) {
			return;
		}
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		boolean left = arm == Arm.LEFT;
		bash(player, arm, tickDelta, matrices);

		MinecraftClient client = MinecraftClient.getInstance();
		ModelTransformationMode mode = left ? ModelTransformationMode.FIRST_PERSON_LEFT_HAND
				: ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;
		// Celle que vanilla va appliquer (repos ou blocage), et celle du repos (sans porteur, pas de blocage)
		Transformation current = client.getItemRenderer().getModel(stack, player.getWorld(), player, 0)
				.getTransformation().getTransformation(mode);
		Transformation rest = client.getItemRenderer().getModel(stack, null, null, 0)
				.getTransformation().getTransformation(mode);
		if (!current.equals(rest)) {
			blocking[arm.ordinal()] = current;
		}
		Transformation block = blocking[arm.ordinal()];
		if (block == null) {
			return;
		}
		int i = hand.ordinal();
		float progress = MathHelper.lerp(tickDelta, previous[i], raised[i]);
		Transformation wanted = blend(rest, block, smooth(progress));
		// Vanilla appliquera « current » : on pose la position voulue puis on annule « current » à l'avance
		wanted.apply(left, matrices);
		undo(current, left, matrices);
	}

	private static void bash(AbstractClientPlayerEntity player, Arm arm, float tickDelta, MatrixStack matrices) {
		float time = player.age - bashStart + tickDelta;
		if (arm != bashArm || time < 0 || time >= BASH[BASH.length - 1][0]) {
			return;
		}
		int next = 1;
		while (BASH[next][0] < time) {
			next++;
		}
		float[] from = BASH[next - 1];
		float[] to = BASH[next];
		float t = smooth((time - from[0]) / (to[0] - from[0]));
		// « Vers le centre » : vers la gauche en main droite, vers la droite en main gauche
		int side = arm == Arm.LEFT ? 1 : -1;
		matrices.translate(side * MathHelper.lerp(t, from[1], to[1]), MathHelper.lerp(t, from[2], to[2]),
				MathHelper.lerp(t, from[3], to[3]));
	}

	/** Départ et arrivée en douceur. */
	private static float smooth(float t) {
		return t * t * (3 - 2 * t);
	}

	private static Transformation blend(Transformation from, Transformation to, float t) {
		return new Transformation(new Vector3f(from.rotation).lerp(to.rotation, t),
				new Vector3f(from.translation).lerp(to.translation, t), new Vector3f(from.scale).lerp(to.scale, t));
	}

	/** L'inverse de {@link Transformation#apply}, dans l'ordre inverse. */
	private static void undo(Transformation transformation, boolean left, MatrixStack matrices) {
		int side = left ? -1 : 1;
		Vector3f rotation = transformation.rotation;
		matrices.scale(1 / transformation.scale.x(), 1 / transformation.scale.y(), 1 / transformation.scale.z());
		matrices.multiply(new Quaternionf().rotationXYZ(rotation.x() * MathHelper.RADIANS_PER_DEGREE,
				side * rotation.y() * MathHelper.RADIANS_PER_DEGREE,
				side * rotation.z() * MathHelper.RADIANS_PER_DEGREE).conjugate());
		matrices.translate(-side * transformation.translation.x(), -transformation.translation.y(),
				-transformation.translation.z());
	}
}
