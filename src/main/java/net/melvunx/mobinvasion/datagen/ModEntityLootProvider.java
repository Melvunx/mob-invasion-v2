package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.EnchantedCountIncreaseLootFunction;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/** Butin des mobs du mod (MOB.md). Pillage ajoute au plus 1 objet par niveau. */
public class ModEntityLootProvider extends SimpleFabricLootTableProvider {
	private final CompletableFuture<RegistryWrapper.WrapperLookup> registries;

	public ModEntityLootProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, registries, LootContextTypes.ENTITY);
		this.registries = registries;
	}

	@Override
	public void accept(BiConsumer<RegistryKey<LootTable>, LootTable.Builder> consumer) {
		// Pillage est un enchantement en données depuis la 1.21 : il faut les registres pour le désigner
		RegistryWrapper.WrapperLookup lookup = registries.join();
		consumer.accept(ModEntities.CASTOFF.getLootTableId(), rottenFlesh(lookup, 2));
		consumer.accept(ModEntities.WOODLOUSE.getLootTableId(), rottenFlesh(lookup, 1));
	}

	private static LootTable.Builder rottenFlesh(RegistryWrapper.WrapperLookup lookup, int max) {
		return LootTable.builder().pool(LootPool.builder()
				.with(ItemEntry.builder(Items.ROTTEN_FLESH)
						.apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(0, max)))
						.apply(EnchantedCountIncreaseLootFunction.builder(lookup,
								UniformLootNumberProvider.create(0, 1)))));
	}
}
