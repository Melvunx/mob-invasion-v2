package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.BeaconItem;
import net.melvunx.mobinvasion.item.InvocationAmuletItem;
import net.melvunx.mobinvasion.item.RecallStoneItem;
import net.melvunx.mobinvasion.item.compass.DimensionalCompassItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** Enregistrement des objets du mod et de son onglet créatif. */
public final class ModItems {
	public static final Item PORTAL_SHARD = register("portal_shard",
			new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
	public static final Item DIMENSIONAL_BEACON = register("dimensional_beacon",
			new BeaconItem(new Item.Settings().rarity(Rarity.RARE)));
	public static final Item INVOCATION_AMULET = register("invocation_amulet",
			new InvocationAmuletItem(new Item.Settings().rarity(Rarity.RARE).maxCount(16)));

	public static final Item RECALL_STONE = register("recall_stone",
			new RecallStoneItem(new Item.Settings().rarity(Rarity.RARE).maxCount(16)));

	public static final Item DIMENSIONAL_COMPASS = register("dimensional_compass",
			new DimensionalCompassItem(new Item.Settings().rarity(Rarity.UNCOMMON).maxCount(1)));

	public static final String ITEM_GROUP_TRANSLATION_KEY = "itemGroup." + MobInvasion.MOD_ID;

	public static final ItemGroup ITEM_GROUP = Registry.register(Registries.ITEM_GROUP, MobInvasion.id("main"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(PORTAL_SHARD))
					.displayName(Text.translatable(ITEM_GROUP_TRANSLATION_KEY))
					.entries((context, entries) -> {
						entries.add(PORTAL_SHARD);
						entries.add(DIMENSIONAL_BEACON);
						entries.add(INVOCATION_AMULET);
						entries.add(RECALL_STONE);
						entries.add(DIMENSIONAL_COMPASS);
					})
					.build());

	private ModItems() {
	}

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, MobInvasion.id(name), item);
	}

	/** Appelée à l'initialisation : charger la classe suffit à exécuter les champs statiques. */
	public static void register() {
	}
}
