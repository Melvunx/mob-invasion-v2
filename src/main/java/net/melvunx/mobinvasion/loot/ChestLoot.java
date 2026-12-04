package net.melvunx.mobinvasion.loot;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.entry.LootTableEntry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Ajout des fragments et des balises aux coffres de donjons et de structures. */
public final class ChestLoot {
	/** Contenus ajoutés : générés par datagen, modifiables par un datapack. */
	public static final RegistryKey<LootTable> PORTAL_SHARD_CHEST = inject("portal_shard_chest");
	public static final RegistryKey<LootTable> BEACON_CHEST = inject("dimensional_beacon_chest");
	public static final RegistryKey<LootTable> BEACON_VAULT = inject("dimensional_beacon_vault");

	private static final Set<RegistryKey<LootTable>> SHARD_TARGETS = Set.of(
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

	private static final Set<RegistryKey<LootTable>> BEACON_CHEST_TARGETS = Set.of(
			LootTables.ANCIENT_CITY_CHEST,
			LootTables.BASTION_TREASURE_CHEST);

	// La table « unique » n'est tirée que par une partie des coffres-forts : sa chance est plus élevée
	private static final Set<RegistryKey<LootTable>> BEACON_VAULT_TARGETS = Set.of(
			LootTables.TRIAL_CHAMBERS_REWARD_UNIQUE_CHEST,
			LootTables.TRIAL_CHAMBERS_REWARD_OMINOUS_UNIQUE_CHEST);

	private ChestLoot() {
	}

	private static RegistryKey<LootTable> inject(String name) {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, MobInvasion.id("inject/" + name));
	}

	/** Les « pools » à ajouter à une table vanilla (aucun si elle ne nous concerne pas). */
	public static List<LootPool.Builder> poolsFor(RegistryKey<LootTable> table) {
		List<LootPool.Builder> pools = new ArrayList<>();
		if (SHARD_TARGETS.contains(table)) {
			pools.add(reference(PORTAL_SHARD_CHEST));
		}
		if (BEACON_CHEST_TARGETS.contains(table)) {
			pools.add(reference(BEACON_CHEST));
		}
		if (BEACON_VAULT_TARGETS.contains(table)) {
			pools.add(reference(BEACON_VAULT));
		}
		return pools;
	}

	private static LootPool.Builder reference(RegistryKey<LootTable> table) {
		return LootPool.builder().with(LootTableEntry.builder(table));
	}
}
