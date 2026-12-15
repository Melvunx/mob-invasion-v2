package net.melvunx.mobinvasion.travel;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

import java.util.Optional;

/** Sol sûr à l'arrivée, aux coordonnées converties comme pour un portail vanilla (×8 ou ÷8). */
final class NetherArrival {
	/** Rayon de recherche autour du point converti. */
	private static final int RADIUS = 16;
	/** Dans le Nether, on reste sous le plafond de bedrock et au-dessus du fond des lacs de lave. */
	private static final int NETHER_MIN_Y = 32;
	private static final int NETHER_MAX_Y = 120;

	private NetherArrival() {
	}

	/** Parcourt des anneaux de plus en plus larges : l'arrivée est la plus proche possible du point visé. */
	static Optional<Vec3d> find(ServerWorld from, ServerWorld to, Vec3d origin) {
		double scale = DimensionType.getCoordinateScaleFactor(from.getDimension(), to.getDimension());
		BlockPos center = to.getWorldBorder().clamp(origin.x * scale, origin.y, origin.z * scale);
		for (int radius = 0; radius <= RADIUS; radius++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
						continue;
					}
					Optional<BlockPos> pos = column(to, center.add(dx, 0, dz), center.getY());
					if (pos.isPresent()) {
						return pos.map(Vec3d::ofBottomCenter);
					}
				}
			}
		}
		return Optional.empty();
	}

	private static Optional<BlockPos> column(ServerWorld world, BlockPos column, int wantedY) {
		// Charge le chunk (génération comprise) avant de le lire
		world.getChunk(column);
		if (world.getRegistryKey() != World.NETHER) {
			BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
			return isSafe(world, top) ? Optional.of(top) : Optional.empty();
		}
		// Le Nether a des étages : on prend le sol le plus proche de la hauteur d'où l'on vient
		int start = Math.clamp(wantedY, NETHER_MIN_Y, NETHER_MAX_Y);
		for (int offset = 0; offset <= NETHER_MAX_Y - NETHER_MIN_Y; offset++) {
			for (int y : new int[]{start - offset, start + offset}) {
				BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
				if (y >= NETHER_MIN_Y && y <= NETHER_MAX_Y && isSafe(world, pos)) {
					return Optional.of(pos);
				}
			}
		}
		return Optional.empty();
	}

	/** Rayon de la recherche autour d'un point précis (point de mort). */
	private static final int NEAR_RADIUS = 8;

	/**
	 * Cherche un endroit sûr au plus près de {@code aim}, en trois dimensions : un joueur mort dans une grotte doit
	 * revenir dans la grotte, pas à la surface. Les coordonnées ne sont pas converties.
	 */
	static Optional<Vec3d> findNear(ServerWorld world, BlockPos aim) {
		for (int radius = 0; radius <= NEAR_RADIUS; radius++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dy = -radius; dy <= radius; dy++) {
					for (int dz = -radius; dz <= radius; dz++) {
						if (Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz)) != radius) {
							continue;
						}
						BlockPos pos = aim.add(dx, dy, dz);
						// Charge le chunk (génération comprise) avant de le lire
						world.getChunk(pos);
						if (pos.getY() > world.getBottomY() && pos.getY() < world.getTopY() - 2
								&& isSafeNear(world, pos)) {
							return Optional.of(Vec3d.ofBottomCenter(pos));
						}
					}
				}
			}
		}
		return Optional.empty();
	}

	/** Comme {@link #isSafe}, mais l'eau est permise : on peut être mort en mer. La lave et le feu restent exclus. */
	static boolean isSafeNear(ServerWorld world, BlockPos feet) {
		BlockPos below = feet.down();
		BlockState ground = world.getBlockState(below);
		boolean standable = ground.isSideSolidFullSquare(world, below, Direction.UP) && !ground.isOf(Blocks.MAGMA_BLOCK)
				|| ground.getFluidState().isIn(FluidTags.WATER);
		return standable && isFreeOrWater(world, feet) && isFreeOrWater(world, feet.up());
	}

	private static boolean isFreeOrWater(ServerWorld world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		return state.getCollisionShape(world, pos).isEmpty()
				&& (state.getFluidState().isEmpty() || state.getFluidState().isIn(FluidTags.WATER))
				&& !state.isOf(Blocks.FIRE) && !state.isOf(Blocks.SOUL_FIRE) && !state.isOf(Blocks.POWDER_SNOW);
	}

	static boolean isSafe(ServerWorld world, BlockPos feet) {
		BlockPos below = feet.down();
		BlockState ground = world.getBlockState(below);
		return ground.isSideSolidFullSquare(world, below, Direction.UP)
				&& !ground.isOf(Blocks.MAGMA_BLOCK)
				&& isFree(world, feet) && isFree(world, feet.up());
	}

	private static boolean isFree(ServerWorld world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		return state.getCollisionShape(world, pos).isEmpty() && state.getFluidState().isEmpty()
				&& !state.isOf(Blocks.FIRE) && !state.isOf(Blocks.SOUL_FIRE) && !state.isOf(Blocks.POWDER_SNOW);
	}
}
