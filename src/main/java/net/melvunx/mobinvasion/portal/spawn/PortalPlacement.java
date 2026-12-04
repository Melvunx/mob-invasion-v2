package net.melvunx.mobinvasion.portal.spawn;

import net.melvunx.mobinvasion.portal.PortalType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;

/** Vérifie qu'un portail tient à un endroit donné. */
public final class PortalPlacement {
	private PortalPlacement() {
	}

	/** Un emplacement validé et l'orientation (alignée sur les blocs) pour laquelle il a été vérifié. */
	public record Spot(BlockPos pos, Direction facing) {
		public float yaw() {
			return facing.asRotation();
		}
	}

	public static boolean isChunkLoaded(ServerWorld world, int x, int z) {
		return world.isChunkLoaded(ChunkSectionPos.getSectionCoord(x), ChunkSectionPos.getSectionCoord(z));
	}

	/** Orientation cardinale qui tourne la face avant d'un portail placé en {@code pos} vers {@code target}. */
	public static Direction facingToward(BlockPos pos, BlockPos target) {
		int dx = target.getX() - pos.getX();
		int dz = target.getZ() - pos.getZ();
		if (Math.abs(dx) > Math.abs(dz)) {
			return dx > 0 ? Direction.EAST : Direction.WEST;
		}
		return dz > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	/**
	 * Vrai si le sol est plat sur toute l'emprise du portail (largeur de l'arche × profondeur des racines)
	 * et si la place au-dessus est libre.
	 */
	public static boolean canPlace(ServerWorld world, EntityType<?> entityType, PortalType type, BlockPos pos, Direction facing) {
		if (!world.getWorldBorder().contains(pos)) {
			return false;
		}
		Direction side = facing.rotateYClockwise();
		int halfWidth = type.groundWidth() / 2;
		int halfDepth = type.groundDepth() / 2;
		for (int across = -halfWidth; across <= halfWidth; across++) {
			for (int along = -halfDepth; along <= halfDepth; along++) {
				if (!isFlatGround(world, pos.offset(side, across).offset(facing, along))) {
					return false;
				}
			}
		}
		Box box = entityType.getDimensions().getBoxAt(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		return world.isSpaceEmpty(box) && !world.containsFluid(box);
	}

	/** Un bloc plein dessous, et rien qui dépasse ni liquide au niveau du portail (herbes et fleurs admises). */
	private static boolean isFlatGround(ServerWorld world, BlockPos pos) {
		BlockPos floor = pos.down();
		if (!world.getBlockState(floor).isSideSolidFullSquare(world, floor, Direction.UP)) {
			return false;
		}
		BlockState state = world.getBlockState(pos);
		return state.getCollisionShape(world, pos).isEmpty() && state.getFluidState().isEmpty();
	}
}
