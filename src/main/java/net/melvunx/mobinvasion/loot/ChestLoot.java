package net.melvunx.mobinvasion.loot;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.entry.LootTableEntry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

import java.util.Set;

/** Ajout des fragments de portail aux coffres de donjons et de structures. */
public final class ChestLoot {
	/** Contenu ajouté : généré par datagen, modifiable par un datapack. */
	public static final RegistryKey<LootTable> PORTAL_SHARD_CHEST =
			RegistryKey.of(RegistryKeys.LOOT_TABLE, MobInvasion.id("inject/portal_shard_chest"));

	private static final Set<RegistryKey<LootTable>> TARGETS = Set.of(
			LootTables.SIMPLE_DUNGEON_CHEST,
			LootTables.ABANDONED_MINESHAFT_CHEST,
			LootTables.STRONGHOLD_CORRIDOR_CHEST,
			LootTables.STRONGHOLD_CROSSING_CHEST,
			LootTables.DESERT_PYRAMID_CHEST,
			LootTables.JUNGLE_TEMPLE_CHEST,
			LootTables.WOODLAND_MANSION_CHEST,
			LootTables.NETHER_BRIDGE_CHEST,
			LootTables.BASTION_OTHER_CHEST,
			LootTables.BASTION_TREASURE_CHEST,
			LootTables.ANCIENT_CITY_CHEST,
			LootTables.TRIAL_CHAMBERS_CORRIDOR_CHEST);

	private ChestLoot() {
	}

	public static boolean isTarget(RegistryKey<LootTable> table) {
		return TARGETS.contains(table);
	}

	public static LootPool.Builder shardPool() {
		return LootPool.builder().with(LootTableEntry.builder(PORTAL_SHARD_CHEST));
	}
}
