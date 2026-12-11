package net.melvunx.mobinvasion.travel;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Portail violet de l'Allumeur du Nether : 2 × 3 blocs, à sens unique. Il s'ouvre par paire : une entrée sur place
 * et une sortie à l'arrivée, qui montre d'où l'on vient mais ne se traverse pas. Le premier passage lance le délai
 * de fermeture des deux, pendant lequel d'autres joueurs peuvent suivre.
 */
public class NetherIgniterPortalEntity extends TemporaryPortalEntity {
	public static final float WIDTH = 2.0F;
	public static final float HEIGHT = 3.0F;
	/** Durée de l'animation close : 0,8 s. */
	private static final int CLOSE_TICKS = 16;
	/** Le modèle fait 2,5 × 3,5 avec la couronne ; marge pour les braises qui montent. */
	private static final double VISIBILITY_WIDTH = 4.0;
	private static final double VISIBILITY_HEIGHT = 4.5;
	private static final int TICKS_PER_SECOND = 20;
	private static final int MESSAGE_INTERVAL_TICKS = 20;
	/** Les voyageurs sortent devant le portail d'arrivée, pas au milieu du vortex. */
	private static final double EXIT_STEP = 1.2;
	/** Rayon du ticket de chunk : à partir de 2, les entités y sont animées. */
	private static final int TICKET_RADIUS = 3;

	/** Entrée seulement : la sortie n'a pas de destination, c'est ce qui la rend infranchissable. */
	@Nullable
	private ServerWorld destination;
	@Nullable
	private NetherIgniterPortalEntity exit;
	private boolean crossed;

	public NetherIgniterPortalEntity(EntityType<? extends NetherIgniterPortalEntity> type, World world) {
		super(type, world);
	}

	/**
	 * Crée l'entrée sur place et la sortie à l'arrivée. {@code yaw} est la direction de la face avant de l'entrée.
	 */
	public static void open(ServerWorld world, Vec3d pos, float yaw, ServerWorld destination, long expireTime) {
		NetherIgniterPortalEntity entrance = create(world, pos, yaw, expireTime);
		entrance.destination = destination;
		NetherArrival.find(world, destination, pos).ifPresent(arrival -> {
			// La sortie tourne sa face avant dans le sens de la marche
			entrance.exit = create(destination, arrival, yaw + 180.0F, expireTime);
			entrance.keepExitLoaded(destination);
			destination.spawnEntity(entrance.exit);
		});
		world.spawnEntity(entrance);
	}

	private static NetherIgniterPortalEntity create(ServerWorld world, Vec3d pos, float yaw, long expireTime) {
		NetherIgniterPortalEntity portal = new NetherIgniterPortalEntity(ModEntities.NETHER_IGNITER_PORTAL, world);
		portal.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, 0);
		portal.setExpireTime(expireTime);
		return portal;
	}

	/** Sans joueur à côté, le chunk de la sortie se déchargerait et elle disparaîtrait (jamais sauvegardée). */
	private void keepExitLoaded(ServerWorld target) {
		if (exit != null) {
			BlockPos pos = exit.getBlockPos();
			target.getChunkManager().addTicket(ChunkTicketType.PORTAL, new ChunkPos(pos), TICKET_RADIUS, pos);
		}
	}

	/** Volume qui doit être libre pour que le portail s'ouvre. */
	static Box room(Vec3d pos, float yaw) {
		Vec3d side = Vec3d.fromPolar(0, yaw + 90).multiply(WIDTH / 2 - 0.1);
		return new Box(pos.subtract(side), pos.add(side).add(0, HEIGHT - 0.1, 0)).expand(0.05, 0, 0.05);
	}

	@Override
	protected int closeTicks() {
		return CLOSE_TICKS;
	}

	@Override
	protected double visibilityWidth() {
		return VISIBILITY_WIDTH;
	}

	@Override
	protected double visibilityHeight() {
		return VISIBILITY_HEIGHT;
	}

	@Override
	protected void tickOpen(ServerWorld world) {
		if (destination == null) {
			return;
		}
		keepExitLoaded(destination);
		for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class,
				getBoundingBox().expand(WIDTH / 2), this::isCrossing)) {
			cross(world, destination, player);
		}
	}

	private void cross(ServerWorld world, ServerWorld target, ServerPlayerEntity player) {
		if (TeleportCheck.isUnstable(player)) {
			warn(player, TeleportCheck.Result.UNSTABLE.translationKey());
			return;
		}
		Vec3d arrival = arrival(world, target, player);
		if (arrival == null) {
			warn(player, net.melvunx.mobinvasion.item.NetherIgniterItem.NO_ARRIVAL_KEY);
			return;
		}
		world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_PORTAL_TRAVEL, SoundCategory.PLAYERS, 0.3F, 1.4F);
		player.stopRiding();
		player.teleport(target, arrival.x, arrival.y, arrival.z, player.getYaw(), player.getPitch());
		// Sinon une chute en cours blesserait à l'arrivée
		player.onLanding();
		if (!crossed) {
			crossed = true;
			long closeTime = world.getTime()
					+ (long) ModConfig.get().netherIgniterCloseDelaySeconds() * TICKS_PER_SECOND;
			setExpireTime(closeTime);
			if (exit != null) {
				exit.setExpireTime(closeTime);
			}
		}
	}

	/**
	 * Devant la sortie. Le terrain a pu changer depuis l'ouverture (lave, joueur) : on le revérifie, et on cherche
	 * ailleurs s'il n'est plus sûr.
	 */
	@Nullable
	private Vec3d arrival(ServerWorld world, ServerWorld target, ServerPlayerEntity player) {
		if (exit != null) {
			Vec3d front = exit.getPos().add(Vec3d.fromPolar(0, exit.getYaw()).multiply(EXIT_STEP));
			for (Vec3d spot : new Vec3d[]{front, exit.getPos()}) {
				if (NetherArrival.isSafe(target, BlockPos.ofFloored(spot))
						&& target.isSpaceEmpty(player, player.getDimensions(player.getPose()).getBoxAt(spot))) {
					return spot;
				}
			}
		}
		return NetherArrival.find(world, target, getPos()).orElse(null);
	}

	private static void warn(ServerPlayerEntity player, String key) {
		if (player.age % MESSAGE_INTERVAL_TICKS == 0) {
			player.sendMessage(Text.translatable(key).formatted(Formatting.RED), true);
		}
	}
}
