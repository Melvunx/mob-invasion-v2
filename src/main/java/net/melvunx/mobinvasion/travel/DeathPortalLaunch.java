package net.melvunx.mobinvasion.travel;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.DeathPortalItem;
import net.melvunx.mobinvasion.item.NetherIgniterItem;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Ouverture du portail du Portail de point de mort : tout est vérifié au clic, rien n'est dépensé si une condition
 * manque. Le portail est à usage unique et réservé au joueur qui l'a ouvert.
 */
public final class DeathPortalLaunch {
	/** Distance entre le joueur et le portail : il lui reste un pas à faire pour entrer. */
	private static final double DISTANCE = 2.0;
	private static final int TICKS_PER_SECOND = 20;
	private static final int TICKS_PER_MINUTE = 1200;

	/** Ce qui a été vérifié au clic ; le portail s'ouvre plus tard, à l'instant prévu par l'animation. */
	public record Plan(ServerWorld world, Vec3d pos, float yaw, ServerWorld destination, Vec3d arrival, BlockPos aim) {
	}

	/** Soit un plan, soit la clé du message de refus. */
	public record Check(Plan plan, String refusal) {
	}

	private DeathPortalLaunch() {
	}

	public static Check prepare(ServerPlayerEntity player) {
		if (TeleportCheck.isUnstable(player)) {
			return refuse(TeleportCheck.Result.UNSTABLE.translationKey());
		}
		DeathPoints.Point point = DeathPoints.recent(player.server, player.getUuid());
		if (point == null) {
			return refuse(DeathPortalItem.NO_RECENT_DEATH_KEY);
		}
		ServerWorld destination = player.server.getWorld(point.dimension());
		if (destination == null) {
			return refuse(DeathPortalItem.NO_ARRIVAL_KEY);
		}
		ServerWorld world = player.getServerWorld();
		Vec3d pos = player.getPos().add(Vec3d.fromPolar(0, player.getYaw()).multiply(DISTANCE));
		float yaw = player.getYaw() + 180.0F;
		if (!world.isSpaceEmpty(NetherIgniterPortalEntity.room(pos, yaw, DeathPortalEntity.WIDTH, DeathPortalEntity.HEIGHT))) {
			return refuse(NetherIgniterItem.NO_ROOM_KEY);
		}
		Vec3d arrival = NetherArrival.findNear(destination, point.pos()).orElse(null);
		if (arrival == null) {
			return refuse(DeathPortalItem.NO_ARRIVAL_KEY);
		}
		return new Check(new Plan(world, pos, yaw, destination, arrival, point.pos()), null);
	}

	private static Check refuse(String key) {
		return new Check(null, key);
	}

	/** Fait apparaître le portail : fermé dès que son propriétaire l'a franchi, suivi d'une période d'instabilité. */
	public static void open(ServerPlayerEntity player, Plan plan) {
		ModConfig config = ModConfig.get();
		long expire = plan.world.getTime() + (long) config.deathPortalOpenSeconds() * TICKS_PER_SECOND;
		NetherIgniterPortalEntity.open(ModEntities.DEATH_PORTAL, plan.world, plan.pos, plan.yaw, plan.destination, plan.arrival, plan.aim,
				expire, 0, player.getUuid(), crossing -> crossing.addStatusEffect(new StatusEffectInstance(
						ModEffects.DIMENSIONAL_INSTABILITY,
						config.deathPortalInstabilityMinutes() * TICKS_PER_MINUTE, 0, false, true, true)));
		plan.world.playSound(null, plan.pos.x, plan.pos.y, plan.pos.z,
				SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.PLAYERS, 0.5F, 1.0F);
	}
}
