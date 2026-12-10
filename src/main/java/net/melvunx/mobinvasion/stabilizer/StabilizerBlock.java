package net.melvunx.mobinvasion.stabilizer;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/** Pylône qui protège la base des portails naturels tant qu'il brûle des fragments ({@code lit}). */
public class StabilizerBlock extends BlockWithEntity {
	public static final BooleanProperty LIT = Properties.LIT;
	/** Socle puis griffes et cristal. */
	private static final VoxelShape SHAPE = VoxelShapes.union(
			Block.createCuboidShape(1, 0, 1, 15, 2, 15), Block.createCuboidShape(2, 2, 2, 14, 14, 14));

	/** Le type du block entity est enregistré dans {@code registry/} : on le reçoit au lieu de le chercher. */
	private static Supplier<BlockEntityType<StabilizerBlockEntity>> entityType;

	public StabilizerBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(LIT, false));
	}

	public static void setEntityType(Supplier<BlockEntityType<StabilizerBlockEntity>> type) {
		entityType = type;
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return createCodec(StabilizerBlock::new);
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	/** {@link BlockWithEntity} est invisible par défaut ; ici le socle vient du modèle JSON. */
	@Override
	protected BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new StabilizerBlockEntity(entityType.get(), pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return world.isClient ? null : validateTicker(type, entityType.get(), StabilizerBlockEntity::serverTick);
	}

	@Override
	protected boolean hasComparatorOutput(BlockState state) {
		return true;
	}

	@Override
	protected int getComparatorOutput(BlockState state, World world, BlockPos pos) {
		return world.getBlockEntity(pos) instanceof StabilizerBlockEntity stabilizer ? stabilizer.comparatorOutput() : 0;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient && world.getBlockEntity(pos) instanceof StabilizerBlockEntity stabilizer) {
			player.openHandledScreen(stabilizer);
		}
		return ActionResult.success(world.isClient);
	}

	@Override
	protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
		// Aussi appelé quand « lit » change : on ne vide le contenu que si le bloc disparaît
		if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof StabilizerBlockEntity stabilizer) {
			ItemScatterer.spawn(world, pos, stabilizer.getInventory());
			world.updateComparators(pos, this);
		}
		super.onStateReplaced(state, world, pos, newState, moved);
	}
}
