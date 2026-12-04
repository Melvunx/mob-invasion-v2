package net.melvunx.mobinvasion.portal.spawn;

import net.melvunx.mobinvasion.portal.PortalType;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;

import java.util.Optional;

/** Cherche une poche d'air sombre sous la surface, près d'un joueur sous terre. */
public final class CavePositionFinder {
	private static final int ATTEMPTS = 64;
	private static final int MIN_DISTANCE = 10;
	private static final int MAX_DISTANCE = 32;
	private static final int VERTICAL_RANGE = 8;
	private static final int MAX_BLOCK_LIGHT = 7;
	private static final int MIN_DEPTH = 8;

	private CavePositionFinder() {
	}

	/** Assez profond sous la surface et sans vue sur le ciel. */
	public static boolean isUnderground(ServerWorld world, BlockPos pos) {
		return !world.isSkyVisible(pos)
				&& pos.getY() < world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) - MIN_DEPTH;
	}

	public static Optional<PortalPlacement.Spot> find(ServerWorld world, EntityType<?> entityType, PortalType type,
													   BlockPos center) {
		for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
			float angle = world.random.nextFloat() * MathHelper.TAU;
			int distance = MathHelper.nextInt(world.random, MIN_DISTANCE, MAX_DISTANCE);
			int x = center.getX() + Math.round(MathHelper.cos(angle) * distance);
			int z = center.getZ() + Math.round(MathHelper.sin(angle) * distance);
			if (!PortalPlacement.isChunkLoaded(world, x, z)) {
				continue;
			}
			// On part d'une hauteur proche du joueur et on descend jusqu'au premier sol
			int startY = center.getY() + MathHelper.nextInt(world.random, 0, VERTICAL_RANGE);
			BlockPos.Mutable pos = new BlockPos.Mutable(x, startY, z);
			for (int step = 0; step < VERTICAL_RANGE * 2; step++, pos.move(0, -1, 0)) {
				Direction facing = PortalPlacement.facingToward(pos, center);
				if (isUnderground(world, pos)
						&& world.getLightLevel(LightType.BLOCK, pos) <= MAX_BLOCK_LIGHT
						&& PortalPlacement.canPlace(world, entityType, type, pos, facing)) {
					return Optional.of(new PortalPlacement.Spot(pos.toImmutable(), facing));
				}
			}
		}
		return Optional.empty();
	}
}
