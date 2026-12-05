package net.melvunx.mobinvasion.travel;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;

import java.util.Locale;

/** Conditions communes aux objets de téléportation. Côté serveur. */
public final class TeleportCheck {
	private static final int TICKS_PER_SECOND = 20;

	public enum Result {
		ALLOWED, UNSTABLE, RECENT_DAMAGE, TARGETED;

		public String translationKey() {
			return "message.mob-invasion.teleport." + name().toLowerCase(Locale.ROOT);
		}
	}

	private TeleportCheck() {
	}

	public static boolean isUnstable(net.minecraft.entity.LivingEntity entity) {
		return entity.hasStatusEffect(ModEffects.DIMENSIONAL_INSTABILITY);
	}

	/** Règle « hors combat » des pierres de rappel : elles servent à explorer, pas à fuir. */
	public static Result outOfCombat(ServerPlayerEntity player) {
		if (isUnstable(player)) {
			return Result.UNSTABLE;
		}
		ModConfig config = ModConfig.get();
		if (RecentDamage.ticksSince(player) < (long) config.recallCombatCooldownSeconds() * TICKS_PER_SECOND) {
			return Result.RECENT_DAMAGE;
		}
		double radius = config.recallCombatRadius();
		Box area = player.getBoundingBox().expand(radius);
		boolean targeted = !player.getServerWorld().getEntitiesByClass(MobEntity.class, area,
				mob -> mob.isAlive() && mob.getTarget() == player && mob.isInRange(player, radius)).isEmpty();
		return targeted ? Result.TARGETED : Result.ALLOWED;
	}
}
