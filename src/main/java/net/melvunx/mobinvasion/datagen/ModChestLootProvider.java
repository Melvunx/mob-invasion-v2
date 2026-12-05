package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.melvunx.mobinvasion.loot.ChestLoot;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.reward.RewardChest;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.entry.LeafEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class ModChestLootProvider extends SimpleFabricLootTableProvider {
	private static final float SHARD_CHANCE = 0.2F;
	private static final float MIN_SHARDS = 1;
	private static final float MAX_SHARDS = 2;
	private static final float BEACON_CHEST_CHANCE = 0.15F;
	private static final float BEACON_VAULT_CHANCE = 0.4F;
	private static final float REWARD_BEACON_CHANCE = 0.1F;

	public ModChestLootProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, registries, LootContextTypes.CHEST);
	}

	@Override
	public void accept(BiConsumer<RegistryKey<LootTable>, LootTable.Builder> consumer) {
		consumer.accept(ChestLoot.PORTAL_SHARD_CHEST, LootTable.builder().pool(LootPool.builder()
				.conditionally(RandomChanceLootCondition.builder(SHARD_CHANCE))
				.with(ItemEntry.builder(ModItems.PORTAL_SHARD)
						.apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(MIN_SHARDS, MAX_SHARDS))))));
		consumer.accept(ChestLoot.BEACON_CHEST, beacon(BEACON_CHEST_CHANCE));
		consumer.accept(ChestLoot.BEACON_VAULT, beacon(BEACON_VAULT_CHANCE));
		consumer.accept(RewardChest.RITUAL_REWARD, ritualReward());
	}

	/** Coffre d'un rituel réussi : des fragments assurés, du butin, et une petite chance de balise. */
	private static LootTable.Builder ritualReward() {
		return LootTable.builder()
				.pool(LootPool.builder().with(stack(ModItems.PORTAL_SHARD, 3, 5)))
				.pool(LootPool.builder().rolls(UniformLootNumberProvider.create(3, 5))
						.with(stack(Items.IRON_INGOT, 3, 8).weight(30))
						.with(stack(Items.GOLD_INGOT, 2, 6).weight(25))
						.with(stack(Items.EMERALD, 2, 6).weight(20))
						.with(stack(Items.ENDER_PEARL, 1, 3).weight(12))
						.with(stack(Items.DIAMOND, 1, 2).weight(10))
						.with(stack(Items.GOLDEN_APPLE, 1, 1).weight(3)))
				.pool(LootPool.builder()
						.conditionally(RandomChanceLootCondition.builder(REWARD_BEACON_CHANCE))
						.with(ItemEntry.builder(ModItems.DIMENSIONAL_BEACON)));
	}

	private static LeafEntry.Builder<?> stack(ItemConvertible item, float min, float max) {
		return ItemEntry.builder(item).apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(min, max)));
	}

	private static LootTable.Builder beacon(float chance) {
		return LootTable.builder().pool(LootPool.builder()
				.conditionally(RandomChanceLootCondition.builder(chance))
				.with(ItemEntry.builder(ModItems.DIMENSIONAL_BEACON)));
	}
}
