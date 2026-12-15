package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.animatable.GeoItem;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Dégainage de la foreuse : tant qu'elle n'est pas en main depuis assez longtemps, elle ne mine pas et ne blesse
 * pas. Client et serveur tiennent chacun leur compte à partir du même changement d'objet : en solo ils tournent
 * dans le même programme, d'où deux tables.
 */
public final class DrillEquip {
	/** Le serveur apprend le changement d'objet avec un léger retard : il ne doit pas refuser ce que le client accepte. */
	private static final int SERVER_TOLERANCE_TICKS = 2;

	private static final Map<UUID, State> SERVER = new HashMap<>();
	private static final Map<UUID, State> CLIENT = new HashMap<>();

	private static final class State {
		private final long drillId;
		private final ItemStack drill;
		/** La foreuse rangée juste avant, ou {@code null} si on n'en tenait pas. */
		private final ItemStack previous;
		private int remaining;

		private State(long drillId, ItemStack drill, ItemStack previous, int remaining) {
			this.drillId = drillId;
			this.drill = drill;
			this.previous = previous;
			this.remaining = remaining;
		}
	}

	private DrillEquip() {
	}

	/** À appeler une fois par tick pour chaque joueur, sur les deux côtés. */
	public static void tick(PlayerEntity player) {
		Map<UUID, State> states = states(player);
		ItemStack stack = player.getMainHandStack();
		if (!(stack.getItem() instanceof PortableDrillItem)) {
			states.remove(player.getUuid());
			return;
		}
		long id = GeoItem.getId(stack);
		State state = states.get(player.getUuid());
		if (state != null && state.drillId == id) {
			state.remaining = Math.max(0, state.remaining - 1);
			return;
		}
		ModConfig config = ModConfig.get();
		int ticks = config.drillDrawTicks();
		// D'une foreuse à l'autre, il faut d'abord ranger la première
		if (state != null && ticks > 0) {
			ticks += config.drillHolsterTicks();
		}
		if (!player.getWorld().isClient()) {
			ticks = Math.max(0, ticks - SERVER_TOLERANCE_TICKS);
		}
		states.put(player.getUuid(), new State(id, stack, state == null ? null : state.drill, ticks));
	}

	public static void forget(UUID player) {
		SERVER.remove(player);
	}

	public static void clearClient() {
		CLIENT.clear();
	}

	/** Vrai si le joueur tient une foreuse qu'il n'a pas fini de dégainer. */
	public static boolean isDrawing(PlayerEntity player) {
		ItemStack stack = player.getMainHandStack();
		if (!(stack.getItem() instanceof PortableDrillItem) || ModConfig.get().drillDrawTicks() == 0) {
			return false;
		}
		State state = states(player).get(player.getUuid());
		return state == null || state.drillId != GeoItem.getId(stack) || state.remaining > 0;
	}

	/** @return avancement du dégainage, de 0 (pas encore commencé) à 1 (foreuse en position) */
	public static float progress(LivingEntity entity, float tickDelta) {
		int total = ModConfig.get().drillDrawTicks();
		if (!(entity instanceof PlayerEntity player) || total == 0) {
			return 1.0F;
		}
		State state = states(player).get(player.getUuid());
		if (state == null || state.drillId != GeoItem.getId(player.getMainHandStack())) {
			return 0.0F;
		}
		return state.remaining == 0 ? 1.0F
				: 1.0F - MathHelper.clamp((state.remaining - tickDelta) / total, 0.0F, 1.0F);
	}

	/**
	 * Hauteur de la foreuse à l'écran, de 0 (en position) à 1 (basse). D'une foreuse à l'autre, l'ancienne
	 * descend d'abord ; la nouvelle monte ensuite, lourdement : départ lent, puis arrivée freinée sur les
	 * 80 premiers pour cent.
	 */
	public static float lowering(LivingEntity entity, float tickDelta) {
		if (!(entity instanceof PlayerEntity player) || ModConfig.get().drillDrawTicks() == 0) {
			return 0.0F;
		}
		State state = states(player).get(player.getUuid());
		if (state != null && state.drillId != GeoItem.getId(player.getMainHandStack())) {
			// Changement pas encore compté : l'ancienne foreuse est toujours en position
			return 0.0F;
		}
		int holster = ModConfig.get().drillHolsterTicks();
		int beforeDraw = state == null ? 0 : state.remaining - ModConfig.get().drillDrawTicks();
		if (beforeDraw > 0 && state.previous != null) {
			return MathHelper.clamp((holster - beforeDraw + tickDelta) / holster, 0.0F, 1.0F);
		}
		float rise = Math.min(1.0F, progress(player, tickDelta) / 0.8F);
		return 1.0F - rise * rise * (3.0F - 2.0F * rise);
	}

	/** @return la foreuse à dessiner : l'ancienne tant qu'on la range, sinon celle en main */
	public static ItemStack shownDrill(PlayerEntity player) {
		ItemStack held = player.getMainHandStack();
		State state = states(player).get(player.getUuid());
		if (state == null) {
			return held;
		}
		if (state.drillId != GeoItem.getId(held)) {
			return state.drill;
		}
		return state.previous != null && state.remaining > ModConfig.get().drillDrawTicks() ? state.previous : held;
	}

	private static Map<UUID, State> states(PlayerEntity player) {
		return player.getWorld().isClient() ? CLIENT : SERVER;
	}
}
