package net.melvunx.mobinvasion.travel;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.NetherIgniterItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Ouverture du portail de l'Allumeur : vérifie tout au moment du clic, puis fait apparaître le portail au recul de
 * l'animation. L'attente est trop courte pour être sauvegardée : un arrêt du serveur à cet instant la perd.
 */
public final class NetherIgniterLaunch {
	/** Instant du recul dans l'animation « use ». */
	private static final int RECOIL_TICKS = 12;
	/** Distance entre le joueur et le portail : il lui reste un pas à faire pour entrer. */
	private static final double DISTANCE = 2.0;
	private static final int TICKS_PER_SECOND = 20;

	private record Pending(ServerWorld world, Vec3d pos, float yaw, ServerWorld destination, long time) {
	}

	private static final List<Pending> PENDING = new ArrayList<>();

	private NetherIgniterLaunch() {
	}

	/**
	 * Programme l'ouverture devant le joueur.
	 *
	 * @return la clé du message de refus, ou {@code null} si le portail va s'ouvrir
	 */
	@Nullable
	public static String prepare(ServerPlayerEntity player) {
		if (TeleportCheck.isUnstable(player)) {
			return TeleportCheck.Result.UNSTABLE.translationKey();
		}
		ServerWorld world = player.getServerWorld();
		ServerWorld destination = destination(world);
		if (destination == null) {
			return NetherIgniterItem.WRONG_DIMENSION_KEY;
		}
		Vec3d pos = player.getPos().add(Vec3d.fromPolar(0, player.getYaw()).multiply(DISTANCE));
		float yaw = player.getYaw() + 180.0F;
		if (!world.isSpaceEmpty(NetherIgniterPortalEntity.room(pos, yaw,
				NetherIgniterPortalEntity.WIDTH, NetherIgniterPortalEntity.HEIGHT))) {
			return NetherIgniterItem.NO_ROOM_KEY;
		}
		// Vérifié avant de consommer quoi que ce soit : au-dessus d'un océan de lave, il n'y a pas d'arrivée
		if (NetherArrival.find(world, destination, pos).isEmpty()) {
			return NetherIgniterItem.NO_ARRIVAL_KEY;
		}
		PENDING.add(new Pending(world, pos, yaw, destination, world.getTime() + RECOIL_TICKS));
		return null;
	}

	/** Overworld → Nether, Nether → Overworld ; aucune destination ailleurs, ou si le Nether est désactivé. */
	@Nullable
	private static ServerWorld destination(ServerWorld world) {
		MinecraftServer server = world.getServer();
		if (world.getRegistryKey() == World.OVERWORLD) {
			return server.getWorld(World.NETHER);
		}
		return world.getRegistryKey() == World.NETHER ? server.getOverworld() : null;
	}

	public static void tick(MinecraftServer server) {
		Iterator<Pending> iterator = PENDING.iterator();
		while (iterator.hasNext()) {
			Pending pending = iterator.next();
			if (pending.world.getTime() < pending.time) {
				continue;
			}
			iterator.remove();
			long unused = (long) ModConfig.get().netherIgniterUnusedSeconds() * TICKS_PER_SECOND;
			NetherIgniterPortalEntity.open(pending.world, pending.pos, pending.yaw,
					pending.destination, pending.world.getTime() + unused);
			pending.world.playSound(null, pending.pos.x, pending.pos.y, pending.pos.z,
					SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.PLAYERS, 0.5F, 1.4F);
		}
	}

	public static void clear() {
		PENDING.clear();
	}
}
