package net.melvunx.mobinvasion.portal.spawn;

import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;

/** Vérifie qu'un portail tient à un endroit donné. */
public final class PortalPlacement {
	// Le sol doit porter le centre et quatre points autour : pas de portail suspendu au bord d'une falaise
	private static final int SUPPORT_RADIUS = 1;

	private PortalPlacement() {
	}

	public static boolean isChunkLoaded(ServerWorld world, int x, int z) {
		return world.isChunkLoaded(ChunkSectionPos.getSectionCoord(x), ChunkSectionPos.getSectionCoord(z));
	}

	public static boolean canPlace(ServerWorld world, EntityType<?> type, BlockPos pos) {
		if (!world.getWorldBorder().contains(pos)) {
			return false;
		}
		BlockPos floor = pos.down();
		for (BlockPos support : new BlockPos[]{floor, floor.east(SUPPORT_RADIUS), floor.west(SUPPORT_RADIUS),
				floor.north(SUPPORT_RADIUS), floor.south(SUPPORT_RADIUS)}) {
			if (!world.getBlockState(support).isSideSolidFullSquare(world, support, Direction.UP)) {
				return false;
			}
		}
		Box box = type.getDimensions().getBoxAt(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		return world.isSpaceEmpty(box) && !world.containsFluid(box);
	}
}
