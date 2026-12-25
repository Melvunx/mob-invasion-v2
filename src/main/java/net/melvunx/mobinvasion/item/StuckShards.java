package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.network.StuckShardsPayload;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Ce qui est planté dans les êtres vivants, côté serveur. Rien n'est sauvegardé : décharger l'entité ou relancer
 * le monde retire les éclats.
 */
public final class StuckShards {
	/** Rayon de la surface du corps, en part de la largeur de la boîte : les modèles sont plus fins que leur boîte. */
	private static final double BODY_RADIUS = 0.25;
	private static final double HEIGHT_MARGIN = 0.1;
	/** Demi-largeur de la tête et du torse, profondeur du torse, en parts de la largeur de la boîte. */
	private static final double HEAD_HALF = 0.42;
	private static final double BODY_HALF_DEPTH = 0.21;
	/** Hauteur, en part de la boîte, à partir de laquelle on est sur la tête. */
	private static final double HEAD_START = 0.75;
	private static final double MARK_HALF = 0.1;
	/** La marque est posée juste devant la peau, pour ne pas scintiller avec elle. */
	private static final double MARK_LIFT = 0.01;

	private static final Map<LivingEntity, List<Entry>> ENTRIES = new WeakHashMap<>();

	/** @param expiresAt heure du monde, ou {@link Long#MAX_VALUE} */
	private record Entry(int kind, boolean mark, Vec3d offset, Vec3d direction, long expiresAt) {
	}

	private StuckShards() {
	}

	/**
	 * @param at     point touché sur la boîte de la cible
	 * @param flight sens du tir
	 */
	public static void add(LivingEntity target, RibAmmoItem.Kind kind, boolean mark, Vec3d at, Vec3d flight) {
		ModConfig config = ModConfig.get();
		int max = mark ? config.rib().markMax() : config.rib().stuckMax();
		double seconds = mark ? config.rib().markSeconds() : config.rib().stuckPlayerSeconds();
		if (max <= 0 || !target.isAlive()) {
			return;
		}
		// Sur un mob, un projectile reste jusqu'à sa mort
		boolean permanent = !mark && !(target instanceof PlayerEntity);

		float yaw = target.bodyYaw * MathHelper.RADIANS_PER_DEGREE;
		Vec3d offset = at.subtract(target.getPos()).rotateY(yaw);
		Vec3d travel = flight.normalize().rotateY(yaw);
		double height = MathHelper.clamp(offset.y, HEIGHT_MARGIN, target.getHeight() - HEIGHT_MARGIN);
		Vec3d local;
		Vec3d direction;
		if (mark) {
			Face face = face(target, offset, travel, height);
			local = face.point();
			direction = face.normal();
		} else {
			// La boîte déborde du modèle : on ramène le point près de l'axe du corps
			double side = Math.sqrt(offset.x * offset.x + offset.z * offset.z);
			double radius = target.getWidth() * BODY_RADIUS;
			double scale = side > radius ? radius / side : 1;
			local = new Vec3d(offset.x * scale, height, offset.z * scale);
			direction = travel;
		}

		long now = target.getWorld().getTime();
		List<Entry> entries = ENTRIES.computeIfAbsent(target, key -> new ArrayList<>());
		entries.removeIf(entry -> entry.expiresAt() <= now);
		entries.add(new Entry(kind.ordinal(), mark, local, direction,
				permanent ? Long.MAX_VALUE : now + Math.round(seconds * 20)));
		// Le plus ancien du même genre cède sa place
		long count = entries.stream().filter(entry -> entry.mark() == mark).count();
		for (int i = 0; count > max && i < entries.size(); ) {
			if (entries.get(i).mark() == mark) {
				entries.remove(i);
				count--;
			} else {
				i++;
			}
		}
		ModNetworking.sendStuckShards(target, payload(target));
	}

	private record Face(Vec3d point, Vec3d normal) {
	}

	/**
	 * La face du corps par laquelle le tir entre (avant, arrière ou côté), pour y poser la marque bien à plat. Le
	 * corps est pris pour un pavé, plus mince que large sous la tête, comme celui d'un humanoïde.
	 */
	private static Face face(LivingEntity target, Vec3d offset, Vec3d travel, double height) {
		double halfWidth = target.getWidth() * HEAD_HALF;
		double halfDepth = height > target.getHeight() * HEAD_START ? halfWidth : target.getWidth() * BODY_HALF_DEPTH;
		// Instant où la trajectoire franchit chacun des deux plans tournés vers le tireur : la face est le dernier
		double toSide = travel.x == 0 ? Double.NEGATIVE_INFINITY
				: (-Math.signum(travel.x) * halfWidth - offset.x) / travel.x;
		double toFront = travel.z == 0 ? Double.NEGATIVE_INFINITY
				: (-Math.signum(travel.z) * halfDepth - offset.z) / travel.z;
		if (toFront >= toSide) {
			double x = clamp(offset.x + travel.x * toFront, halfWidth - MARK_HALF);
			double z = -Math.signum(travel.z) * (halfDepth + MARK_LIFT);
			return new Face(new Vec3d(x, height, z), new Vec3d(0, 0, -Math.signum(travel.z)));
		}
		double z = clamp(offset.z + travel.z * toSide, halfDepth - MARK_HALF);
		double x = -Math.signum(travel.x) * (halfWidth + MARK_LIFT);
		return new Face(new Vec3d(x, height, z), new Vec3d(-Math.signum(travel.x), 0, 0));
	}

	private static double clamp(double value, double limit) {
		double max = Math.max(0, limit);
		return MathHelper.clamp(value, -max, max);
	}

	/** Un joueur vient de voir cette entité : il lui faut ce qu'elle porte déjà. */
	public static void onStartTracking(LivingEntity entity, ServerPlayerEntity viewer) {
		if (ENTRIES.containsKey(entity)) {
			ModNetworking.sendStuckShards(viewer, payload(entity));
		}
	}

	/** Un joueur réapparaît avec le même numéro d'entité : il faut vider chez les clients. */
	public static void onDeath(LivingEntity entity) {
		if (ENTRIES.remove(entity) != null && entity instanceof PlayerEntity) {
			ModNetworking.sendStuckShards(entity, new StuckShardsPayload(entity.getId(), List.of()));
		}
	}

	private static StuckShardsPayload payload(LivingEntity entity) {
		long now = entity.getWorld().getTime();
		List<StuckShardsPayload.Shard> shards = new ArrayList<>();
		for (Entry entry : ENTRIES.getOrDefault(entity, List.of())) {
			if (entry.expiresAt() > now) {
				int ticks = entry.expiresAt() == Long.MAX_VALUE ? -1 : (int) (entry.expiresAt() - now);
				shards.add(new StuckShardsPayload.Shard(entry.kind(), entry.mark(), entry.offset(), entry.direction(), ticks));
			}
		}
		return new StuckShardsPayload(entity.getId(), shards);
	}
}
