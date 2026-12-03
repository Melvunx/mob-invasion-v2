package net.melvunx.mobinvasion.portal.spawn;

import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;

import java.util.Optional;

/** Cherche un emplacement à ciel ouvert, assez loin du joueur pour qu'il ait le temps de se préparer. */
public final class SurfacePositionFinder {
	private static final int ATTEMPTS = 24;
	private static final int MIN_DISTANCE = 24;
	private static final int MAX_DISTANCE = 48;

	private SurfacePositionFinder() {
	}

	public static Optional<BlockPos> find(ServerWorld world, EntityType<?> type, BlockPos center) {
		for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
			float angle = world.random.nextFloat() * MathHelper.TAU;
			int distance = MathHelper.nextInt(world.random, MIN_DISTANCE, MAX_DISTANCE);
			int x = center.getX() + Math.round(MathHelper.cos(angle) * distance);
			int z = center.getZ() + Math.round(MathHelper.sin(angle) * distance);
			if (!PortalPlacement.isChunkLoaded(world, x, z)) {
				continue;
			}
			BlockPos pos = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			if (PortalPlacement.canPlace(world, type, pos)) {
				return Optional.of(pos);
			}
		}
		return Optional.empty();
	}
}
