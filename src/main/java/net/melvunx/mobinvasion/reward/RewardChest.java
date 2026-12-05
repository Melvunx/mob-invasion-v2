package net.melvunx.mobinvasion.reward;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

/**
 * Coffre de récompense d'un rituel. Un simple coffre vanilla avec une table de butin :
 * le contenu est tiré à la première ouverture, et un mod comme Lootr peut le reprendre.
 */
public final class RewardChest {
	public static final RegistryKey<LootTable> RITUAL_REWARD =
			RegistryKey.of(RegistryKeys.LOOT_TABLE, MobInvasion.id("chests/ritual_reward"));

	private static final int SEARCH_RADIUS = 3;
	private static final int PARTICLES = 60;

	private RewardChest() {
	}

	public static void place(ServerWorld world, BlockPos home, RegistryKey<LootTable> table) {
		Optional<BlockPos> spot = findSpot(world, home);
		if (spot.isEmpty()) {
			// Emplacement entièrement bâti : on ne casse rien, le butin tombe au sol
			scatter(world, home, table);
			return;
		}
		BlockPos pos = spot.get();
		world.setBlockState(pos, Blocks.CHEST.getDefaultState());
		if (world.getBlockEntity(pos) instanceof LootableContainerBlockEntity chest) {
			chest.setLootTable(table, world.random.nextLong());
		}
		world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
				PARTICLES, 0.4, 0.6, 0.4, 0.3);
		world.playSound(null, pos, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.BLOCKS, 0.4F, 1.6F);
	}

	/** Le bloc libre et posé sur un sol le plus proche de l'emplacement du portail. */
	private static Optional<BlockPos> findSpot(ServerWorld world, BlockPos home) {
		return BlockPos.findClosest(home, SEARCH_RADIUS, SEARCH_RADIUS, pos -> world.getBlockState(pos).isReplaceable()
				&& world.getFluidState(pos).isEmpty()
				&& world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), Direction.UP));
	}

	private static void scatter(ServerWorld world, BlockPos home, RegistryKey<LootTable> table) {
		LootContextParameterSet parameters = new LootContextParameterSet.Builder(world)
				.add(LootContextParameters.ORIGIN, Vec3d.ofCenter(home))
				.build(LootContextTypes.CHEST);
		world.getServer().getReloadableRegistries().getLootTable(table).generateLoot(parameters)
				.forEach(stack -> ItemScatterer.spawn(world, home.getX(), home.getY() + 1, home.getZ(), stack));
	}
}
