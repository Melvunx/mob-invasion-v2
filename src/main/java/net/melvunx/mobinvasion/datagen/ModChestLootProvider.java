package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.melvunx.mobinvasion.loot.ChestLoot;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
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
	}

	private static LootTable.Builder beacon(float chance) {
		return LootTable.builder().pool(LootPool.builder()
				.conditionally(RandomChanceLootCondition.builder(chance))
				.with(ItemEntry.builder(ModItems.DIMENSIONAL_BEACON)));
	}
}
