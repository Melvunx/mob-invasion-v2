package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.RibAmmoItem;
import net.melvunx.mobinvasion.item.RibLauncher;
import net.melvunx.mobinvasion.item.RibLauncherItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Le tambour du Lance-côtes : un modèle à part, dessiné par-dessus le corps de l'arme dans le même repère. Il
 * montre le type de munition, et pendant la recharge l'ancien sort par le bas puis le nouveau remonte. Comme le
 * mouvement est dans le repère de l'arme, il vaut à la première comme à la troisième personne.
 */
public final class RibDrumClient {
	private static final float TICKS_PER_SECOND = 20;
	/** Temps de la recharge, en secondes. */
	private static final float PULL_START = 0.4F;
	private static final float PULL_END = 0.7F;
	private static final float PUSH_START = 0.9F;
	private static final float PUSH_END = 1.2F;
	private static final float LOCK_END = 1.35F;
	/** Au-delà de la fin du geste, on garde le nouveau tambour le temps que le serveur mette l'objet à jour. */
	private static final float KEEP_UNTIL = 2.1F;
	/** Course du tambour, en pixels du modèle (16 = un bloc). */
	private static final float DROP = 7;
	private static final float SEAT = 1.5F;
	/** Axe du tambour dans le modèle. */
	private static final float AXIS_X = 8 / 16.0F;
	private static final float AXIS_Z = 11 / 16.0F;

	/** Les recharges en cours, par joueur (le sien comme ceux des autres). */
	private static final Map<PlayerEntity, Reload> RELOADS = new WeakHashMap<>();
	/** Qui tient l'objet en train d'être dessiné ; null dans l'inventaire, au sol, etc. */
	private static LivingEntity holder;

	private record Reload(int startAge, Arm arm) {
	}

	/** Le tambour à dessiner : son modèle, son décalage (pixels) et sa rotation autour de l'axe (degrés). */
	public record Drum(BakedModel model, float down, float toward, float spin) {
		public void transform(MatrixStack matrices) {
			matrices.translate(AXIS_X, -down / 16, AXIS_Z + toward / 16);
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
			matrices.translate(-AXIS_X, 0, -AXIS_Z);
		}
	}

	private RibDrumClient() {
	}

	static void register() {
		// Ces modèles ne sont ceux d'aucun objet : il faut demander au jeu de les charger
		ModelLoadingPlugin.register(plugin -> {
			plugin.addModels(id("empty"));
			for (RibAmmoItem.Kind kind : RibAmmoItem.Kind.values()) {
				// Un tambour pas encore livré n'est pas demandé : on montrera le vide à sa place
				Identifier model = id(name(kind));
				if (MinecraftClient.getInstance().getResourceManager()
						.getResource(MobInvasion.id("models/" + model.getPath() + ".json")).isPresent()) {
					plugin.addModels(model);
				}
			}
		});
	}

	/** Une animation du joueur vient d'arriver : la recharge démarre, toute autre animation l'interrompt. */
	static void onGesture(PlayerEntity player, Identifier animation, Arm arm) {
		if (animation.equals(RibLauncher.RELOAD)) {
			RELOADS.put(player, new Reload(player.age, arm));
		} else {
			RELOADS.remove(player);
		}
	}

	public static void setHolder(LivingEntity entity) {
		holder = entity;
	}

	/** @return le tambour à dessiner sur cet objet, ou null s'il n'y en a pas à cet instant */
	public static Drum drum(ItemStack stack, ModelTransformationMode mode) {
		if (!(stack.getItem() instanceof RibLauncherItem)) {
			return null;
		}
		List<Integer> loaded = RibLauncherItem.drum(stack);
		RibAmmoItem.Kind current = loaded.isEmpty() ? null : RibAmmoItem.Kind.byOrdinal(loaded.getFirst());
		Drum still = new Drum(model(current), 0, 0, 0);
		if (!(holder instanceof PlayerEntity player)) {
			return still;
		}
		Reload reload = RELOADS.get(player);
		if (reload == null || reload.arm() != arm(mode)) {
			return still;
		}
		float time = (player.age - reload.startAge()
				+ MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false)) / TICKS_PER_SECOND;
		if (time >= KEEP_UNTIL) {
			RELOADS.remove(player);
			return still;
		}
		if (time < PULL_START) {
			return still;
		}
		if (time < PULL_END) {
			float out = (time - PULL_START) / (PULL_END - PULL_START);
			return new Drum(model(current), DROP * out * out, 2 * out, 0);
		}
		if (time < PUSH_START) {
			return null;
		}
		BakedModel next = model(RibLauncher.nextKind(player, stack));
		if (time < PUSH_END) {
			float in = (time - PUSH_START) / (PUSH_END - PUSH_START);
			return new Drum(next, MathHelper.lerp(in, DROP, SEAT), 2 * (1 - in), 90);
		}
		// Enclenchement : le tambour finit de monter en tournant d'un quart de tour
		float lock = Math.min(1, (time - PUSH_END) / (LOCK_END - PUSH_END));
		return new Drum(next, SEAT * (1 - lock), 0, 90 * (1 - lock));
	}

	/** Le bras qui tient l'objet dessiné ; null hors des mains. */
	private static Arm arm(ModelTransformationMode mode) {
		return switch (mode) {
			case FIRST_PERSON_LEFT_HAND, THIRD_PERSON_LEFT_HAND -> Arm.LEFT;
			case FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_RIGHT_HAND -> Arm.RIGHT;
			default -> null;
		};
	}

	private static BakedModel model(RibAmmoItem.Kind kind) {
		BakedModelManager manager = MinecraftClient.getInstance().getBakedModelManager();
		BakedModel model = kind == null ? null : manager.getModel(id(name(kind)));
		return model != null ? model : manager.getModel(id("empty"));
	}

	private static String name(RibAmmoItem.Kind kind) {
		return kind.name().toLowerCase(java.util.Locale.ROOT);
	}

	private static Identifier id(String variant) {
		return MobInvasion.id("item/rib_launcher_drum_" + variant);
	}
}
