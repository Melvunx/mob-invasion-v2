package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.item.BeaconItem;
import net.melvunx.mobinvasion.item.BoundRecallItem;
import net.melvunx.mobinvasion.item.DeathPortalItem;
import net.melvunx.mobinvasion.item.InvocationAmuletItem;
import net.melvunx.mobinvasion.item.NetherIgniterItem;
import net.melvunx.mobinvasion.item.RecallStoneItem;
import net.melvunx.mobinvasion.item.compass.DimensionalCompassItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.BlockItem;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** Enregistrement des objets du mod et de son onglet créatif. */
public final class ModItems {
	public static final Item PORTAL_SHARD = register("portal_shard",
			new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
	public static final Item DIMENSIONAL_BEACON = register("dimensional_beacon",
			new BeaconItem(new Item.Settings().rarity(Rarity.RARE)));
	public static final Item INFERNAL_BEACON = register("infernal_beacon",
			new BeaconItem(new Item.Settings().rarity(Rarity.RARE)));
	public static final Item NETHER_IGNITER = register("nether_igniter",
			new NetherIgniterItem(new Item.Settings().rarity(Rarity.RARE).maxDamage(NetherIgniterItem.DURABILITY)));
	public static final Item INVOCATION_AMULET = register("invocation_amulet",
			new InvocationAmuletItem(new Item.Settings().rarity(Rarity.RARE).maxCount(16)));

	/** Matériaux lâchés par les zombies de la horde (ITEM.md §3) : aucun usage tant que leurs recettes n'existent pas. */
	public static final Item RUSTY_SCRAP = register("rusty_scrap", new Item(new Item.Settings()));
	public static final Item QUARRY_CABLE = register("quarry_cable", new Item(new Item.Settings()));
	public static final Item CYAN_COIL = register("cyan_coil", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));

	public static final Item RECALL_STONE = register("recall_stone",
			new RecallStoneItem(new Item.Settings().rarity(Rarity.RARE).maxCount(16)));

	public static final Item BOUND_RECALL = register("bound_recall",
			new BoundRecallItem(new Item.Settings().rarity(Rarity.RARE).maxDamage(BoundRecallItem.DURABILITY)));

	public static final Item DEATH_PORTAL = register("death_portal",
			new DeathPortalItem(new Item.Settings().rarity(Rarity.RARE).maxCount(1)));

	public static final Item DIMENSIONAL_COMPASS = register("dimensional_compass",
			new DimensionalCompassItem(new Item.Settings().rarity(Rarity.UNCOMMON).maxCount(1)));

	public static final Item STABILIZER = register("stabilizer",
			new BlockItem(ModBlocks.STABILIZER, new Item.Settings().rarity(Rarity.UNCOMMON)));

	public static final String ITEM_GROUP_TRANSLATION_KEY = "itemGroup." + MobInvasion.MOD_ID;

	public static final ItemGroup ITEM_GROUP = Registry.register(Registries.ITEM_GROUP, MobInvasion.id("main"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(PORTAL_SHARD))
					.displayName(Text.translatable(ITEM_GROUP_TRANSLATION_KEY))
					.entries((context, entries) -> {
						entries.add(PORTAL_SHARD);
						entries.add(DIMENSIONAL_BEACON);
						entries.add(INFERNAL_BEACON);
						entries.add(INVOCATION_AMULET);
						entries.add(RECALL_STONE);
						entries.add(BOUND_RECALL);
						entries.add(NETHER_IGNITER);
						entries.add(DEATH_PORTAL);
						entries.add(DIMENSIONAL_COMPASS);
						entries.add(STABILIZER);
						entries.add(RUSTY_SCRAP);
						entries.add(QUARRY_CABLE);
						entries.add(CYAN_COIL);
						addEnchantedBooks(context, entries);
					})
					.build());

	/** Un livre par enchantement et par niveau, pour les tester sans table ni commande. */
	private static void addEnchantedBooks(ItemGroup.DisplayContext context, ItemGroup.Entries entries) {
		context.lookup().getOptionalWrapper(RegistryKeys.ENCHANTMENT).ifPresent(enchantments -> {
			for (RegistryKey<Enchantment> key : ModEnchantments.ALL) {
				enchantments.getOptional(key).ifPresent(entry -> {
					for (int level = 1; level <= entry.value().getMaxLevel(); level++) {
						entries.add(EnchantedBookItem.forEnchantment(new EnchantmentLevelEntry(entry, level)));
					}
				});
			}
		});
	}

	private ModItems() {
	}

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, MobInvasion.id(name), item);
	}

	/** Appelée à l'initialisation : charger la classe suffit à exécuter les champs statiques. */
	public static void register() {
	}
}
