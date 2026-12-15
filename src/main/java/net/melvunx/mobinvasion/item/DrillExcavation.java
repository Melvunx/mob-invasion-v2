package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldEvents;

import java.util.ArrayList;
import java.util.List;

/**
 * Enchantement Excavation de la foreuse : niveau I 2 × 1 blocs, II 2 × 2, III 3 × 3, dans le plan de la face
 * visée. S'accroupir mine un seul bloc.
 */
public final class DrillExcavation {
	/** Marge de visée : l'orientation connue du serveur (et des autres clients) a un léger retard. */
	private static final double AIM_MARGIN = 1.0;

	/** Vrai pendant qu'on casse les blocs voisins : leur casse ne doit pas en entraîner d'autres. */
	private static boolean breaking;

	private DrillExcavation() {
	}

	/**
	 * Les blocs cassés en plus de {@code center}. Sert au serveur pour les casser, et au client pour les faire
	 * trembler : les deux doivent désigner les mêmes.
	 */
	public static List<BlockPos> extraBlocks(PlayerEntity player, BlockView world, BlockPos center, BlockState state,
											 float tickDelta) {
		ItemStack stack = player.getMainHandStack();
		if (!(stack.getItem() instanceof PortableDrillItem) || player.isSneaking() || !stack.isSuitableFor(state)) {
			return List.of();
		}
		int level = ModEnchantments.level(ModEnchantments.DRILL_EXCAVATION, stack);
		if (level == 0) {
			return List.of();
		}
		Vec3d eye = player.getCameraPosVec(tickDelta);
		Vec3d end = eye.add(player.getRotationVec(tickDelta).multiply(player.getBlockInteractionRange() + AIM_MARGIN));
		BlockHitResult hit = VoxelShapes.fullCube().raycast(eye, end, center);
		if (hit == null) {
			return List.of();
		}

		// Les deux axes du plan de la face visée. Au sol ou au plafond, le « haut » est devant le joueur
		Direction face = hit.getSide();
		Direction up = face.getAxis().isVertical() ? player.getHorizontalFacing() : Direction.UP;
		Direction right = face.getAxis().isVertical() ? up.rotateYClockwise() : face.rotateYClockwise();

		// Sur une largeur paire il n'y a pas de centre : la zone s'étend du côté du bloc que l'on vise
		Vec3d aim = hit.getPos().subtract(Vec3d.ofCenter(center));
		int upSide = aim.dotProduct(Vec3d.of(up.getVector())) >= 0 ? 1 : -1;
		int rightSide = aim.dotProduct(Vec3d.of(right.getVector())) >= 0 ? 1 : -1;
		int[] heights = level >= 3 ? new int[]{-1, 0, 1} : new int[]{0, upSide};
		int[] widths = level >= 3 ? new int[]{-1, 0, 1} : level == 2 ? new int[]{0, rightSide} : new int[]{0};

		List<BlockPos> blocks = new ArrayList<>();
		for (int height : heights) {
			for (int width : widths) {
				BlockPos pos = center.offset(up, height).offset(right, width);
				if (!pos.equals(center) && canExcavate(stack, world, pos)) {
					blocks.add(pos);
				}
			}
		}
		return blocks;
	}

	/** Seulement ce qu'une pioche en fer récolte, et jamais un bloc à contenu (four, générateur de monstres…). */
	private static boolean canExcavate(ItemStack stack, BlockView world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		return !state.hasBlockEntity() && state.getHardness(world, pos) >= 0 && stack.isSuitableFor(state);
	}

	/** Appelée après la casse d'un bloc par un joueur. */
	public static void afterBreak(ServerWorld world, ServerPlayerEntity player, BlockPos center, BlockState state) {
		if (breaking) {
			return;
		}
		breaking = true;
		try {
			for (BlockPos pos : extraBlocks(player, world, center, state, 1.0F)) {
				// La foreuse peut se casser en route ; la protection du spawn s'applique à chaque bloc
				if (!(player.getMainHandStack().getItem() instanceof PortableDrillItem)
						|| !world.canPlayerModifyAt(player, pos)) {
					continue;
				}
				BlockState broken = world.getBlockState(pos);
				// Même chemin qu'une casse à la main : butin (Fortune, Toucher de soie), usure et XP suivent
				if (player.interactionManager.tryBreakBlock(pos)) {
					// Le jeu suppose que le client du mineur a déjà joué la casse : pas pour ces blocs-là
					player.networkHandler.sendPacket(new WorldEventS2CPacket(
							WorldEvents.BLOCK_BROKEN, pos, Block.getRawIdFromState(broken), false));
				}
			}
		} finally {
			breaking = false;
		}
	}
}
