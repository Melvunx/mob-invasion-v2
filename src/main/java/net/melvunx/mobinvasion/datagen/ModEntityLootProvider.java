package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.EnchantedCountIncreaseLootFunction;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.function.SetDamageLootFunction;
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
		consumer.accept(ModEntities.CASTOFF.getLootTableId(),
				rottenFlesh(lookup, 0, 2).pool(chance(ModItems.RUSTY_SCRAP, 0.40F))
						.pool(chance(ModItems.UNLIT_CYAN_LAMP, 0.10F)));
		consumer.accept(ModEntities.WOODLOUSE.getLootTableId(),
				rottenFlesh(lookup, 0, 1).pool(chance(ModItems.RUSTY_SCRAP, 0.25F))
						.pool(chance(ModItems.BUCKET_HELMET, 0.03F)));
		consumer.accept(ModEntities.SHOVELER.getLootTableId(),
				rottenFlesh(lookup, 1, 1)
						.pool(LootPool.builder().with(ItemEntry.builder(ModItems.QUARRY_CABLE)
								.apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(1, 2)))))
						.pool(chance(ModItems.CYAN_COIL, 0.20F))
						.pool(chance(ModItems.DRILL_HEAD, 0.05F)));
		// Le scaphandre abyssal tombe usé : il lui reste 25 à 50 % de sa durabilité
		consumer.accept(ModEntities.DIVER.getLootTableId(),
				rottenFlesh(lookup, 1, 1).pool(chance(ModItems.QUARRY_CABLE, 0.30F))
						.pool(LootPool.builder().with(ItemEntry.builder(ModItems.AIR_PIPE)
								.apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(1, 2)))))
						.pool(chance(ModItems.ABYSSAL_DIVING_HELMET, 0.05F).apply(
								SetDamageLootFunction.builder(UniformLootNumberProvider.create(0.25F, 0.5F)))));
		// Comme le scaphandre, le bouclier-porte tombe usé : il lui reste 25 à 50 % de sa durabilité
		consumer.accept(ModEntities.GATEKEEPER.getLootTableId(),
				rottenFlesh(lookup, 1, 2).pool(chance(ModItems.CYAN_COIL, 0.25F))
						.pool(LootPool.builder().with(ItemEntry.builder(ModItems.SLAG_PLATE)
								.apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(1, 2)))))
						.pool(chance(ModItems.DOOR_SHIELD, 0.05F).apply(
								SetDamageLootFunction.builder(UniformLootNumberProvider.create(0.25F, 0.5F)))));
	}

	/** Un objet lâché avec cette probabilité. */
	private static LootPool.Builder chance(Item item, float probability) {
		return LootPool.builder()
				.conditionally(RandomChanceLootCondition.builder(probability))
				.with(ItemEntry.builder(item));
	}

	private static LootTable.Builder rottenFlesh(RegistryWrapper.WrapperLookup lookup, int min, int max) {
		return LootTable.builder().pool(LootPool.builder()
				.with(ItemEntry.builder(Items.ROTTEN_FLESH)
						.apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(min, max)))
						.apply(EnchantedCountIncreaseLootFunction.builder(lookup,
								UniformLootNumberProvider.create(0, 1)))));
	}
}
