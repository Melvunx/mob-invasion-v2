package net.melvunx.mobinvasion.registry;

import java.util.List;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemGroups;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.DispenserBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.item.BeaconItem;
import net.melvunx.mobinvasion.item.BoundRecallItem;
import net.melvunx.mobinvasion.item.DeathPortalItem;
import net.melvunx.mobinvasion.item.DivingHelmetItem;
import net.melvunx.mobinvasion.item.DoorShieldItem;
import net.melvunx.mobinvasion.item.GeoHelmetItem;
import net.melvunx.mobinvasion.item.InvocationAmuletItem;
import net.melvunx.mobinvasion.item.NetherIgniterItem;
import net.melvunx.mobinvasion.item.PortableDrillItem;
import net.minecraft.item.PickaxeItem;
import net.melvunx.mobinvasion.item.RecallStoneItem;
import net.melvunx.mobinvasion.item.RibAmmoItem;
import net.melvunx.mobinvasion.item.RibLauncherItem;
import net.melvunx.mobinvasion.item.RisenAxeItem;
import net.melvunx.mobinvasion.item.RisenBladeItem;
import net.melvunx.mobinvasion.item.RisenShovelItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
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
	public static final Item UNLIT_CYAN_LAMP = register("unlit_cyan_lamp", new Item(new Item.Settings()));
	public static final Item CYAN_COIL = register("cyan_coil", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));

	/** Butin du Plongeur et matériau de son casque (cuit à partir de la ferraille). */
	public static final Item AIR_PIPE = register("air_pipe", new Item(new Item.Settings()));
	public static final Item STEEL_PLATE = register("steel_plate", new Item(new Item.Settings()));

	/** Casques de plongée : le simple se fabrique, l'abyssal ne tombe que du Plongeur. */
	public static final Item DIVING_HELMET = register("diving_helmet",
			new DivingHelmetItem(ModArmorMaterials.DIVING, 1, false, new Item.Settings().maxDamage(120)));
	public static final Item ABYSSAL_DIVING_HELMET = register("abyssal_diving_helmet", new DivingHelmetItem(
			ModArmorMaterials.ABYSSAL, 2, true, new Item.Settings().maxDamage(160).rarity(Rarity.RARE)));

	/** Le seau du Cloporte, à porter : protège peu, sans effet. */
	public static final Item BUCKET_HELMET = register("bucket_helmet",
			new GeoHelmetItem(ModArmorMaterials.BUCKET, new Item.Settings().maxDamage(55)));

	/** Foreuse portative et ses pièces : la tête tombe du Pelleteur, le reste se fabrique. */
	public static final Item DRILL_HEAD = register("drill_head", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
	public static final Item DRILL_MOTOR = register("drill_motor", new Item(new Item.Settings()));
	public static final Item DRILL_HANDLE = register("drill_handle", new Item(new Item.Settings()));
	public static final Item CYAN_LAMP = register("cyan_lamp", new Item(new Item.Settings()));
	public static final Item PORTABLE_DRILL = register("portable_drill", new PortableDrillItem(new Item.Settings()
			.attributeModifiers(PickaxeItem.createAttributeModifiers(ModToolMaterials.DRILL, 1.0F, -2.8F))
			.rarity(Rarity.UNCOMMON)));

	/** Armes des guerriers déterrés : craftables, et lâchées usées par leurs porteurs. */
	public static final Item RISEN_SHOVEL = register("risen_shovel", new RisenShovelItem(ModToolMaterials.RISEN,
			new Item.Settings().maxDamage(ModToolMaterials.RISEN.getDurability())
					.attributeModifiers(ShovelItem.createAttributeModifiers(ModToolMaterials.RISEN, 1.5F, -3.0F))
					.rarity(Rarity.UNCOMMON)));

	public static final Item RISEN_BLADE = register("risen_blade", new RisenBladeItem(ModToolMaterials.RISEN,
			new Item.Settings().maxDamage(ModToolMaterials.RISEN.getDurability())
					.attributeModifiers(SwordItem.createAttributeModifiers(ModToolMaterials.RISEN, 3, -2.4F))
					.rarity(Rarity.UNCOMMON)));

	public static final Item RISEN_AXE = register("risen_axe", new RisenAxeItem(ModToolMaterials.RISEN,
			new Item.Settings().maxDamage(ModToolMaterials.RISEN.getDurability())
					.attributeModifiers(AxeItem.createAttributeModifiers(ModToolMaterials.RISEN, 5.0F, -3.0F))
					.rarity(Rarity.UNCOMMON)));

	/** Lance-côtes et ses munitions : arme à distance à tambour, éclats d'os, de ferraille ou de bobine. */
	public static final Item BONE_SHARD = register("bone_shard", new RibAmmoItem(RibAmmoItem.Kind.BONE, new Item.Settings()));
	public static final Item SCRAP_SHARD = register("scrap_shard", new RibAmmoItem(RibAmmoItem.Kind.SCRAP, new Item.Settings()));
	public static final Item COIL_SHARD = register("coil_shard",
			new RibAmmoItem(RibAmmoItem.Kind.COIL, new Item.Settings().rarity(Rarity.UNCOMMON)));
	public static final Item RIB_LAUNCHER = register("rib_launcher", new RibLauncherItem(
			new Item.Settings().maxDamage(ModToolMaterials.RISEN.getDurability()).maxCount(1).rarity(Rarity.UNCOMMON)));

	/** Œufs d'apparition des zombies du mod : couleur de fond puis couleur des taches, reprises de leur texture. */
	public static final Item CASTOFF_SPAWN_EGG = spawnEgg("castoff", ModEntities.CASTOFF, 0x9A9187, 0xCC7220);
	public static final Item WOODLOUSE_SPAWN_EGG = spawnEgg("woodlouse", ModEntities.WOODLOUSE, 0x5B6472, 0xC9A227);
	public static final Item SHOVELER_SPAWN_EGG = spawnEgg("shoveler", ModEntities.SHOVELER, 0x8C6A45, 0x37D6E0);
	public static final Item DIVER_SPAWN_EGG = spawnEgg("diver", ModEntities.DIVER, 0x46596B, 0xD0975A);
	public static final Item GATEKEEPER_SPAWN_EGG = spawnEgg("gatekeeper", ModEntities.GATEKEEPER, 0xD6A21E, 0x6B4A32);
	public static final List<Item> SPAWN_EGGS =
			List.of(CASTOFF_SPAWN_EGG, WOODLOUSE_SPAWN_EGG, SHOVELER_SPAWN_EGG, DIVER_SPAWN_EGG, GATEKEEPER_SPAWN_EGG);

	/** Butin du Garde-porte : la plaque sert à fabriquer et réparer son bouclier. */
	public static final Item SLAG_PLATE = register("slag_plate", new Item(new Item.Settings()));
	public static final Item DOOR_SHIELD = register("door_shield", new DoorShieldItem(
			new Item.Settings().maxDamage(DoorShieldItem.DURABILITY).rarity(Rarity.UNCOMMON)));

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
						entries.add(UNLIT_CYAN_LAMP);
						entries.add(AIR_PIPE);
						entries.add(STEEL_PLATE);
						entries.add(DIVING_HELMET);
						entries.add(ABYSSAL_DIVING_HELMET);
						entries.add(BUCKET_HELMET);
						entries.add(CYAN_LAMP);
						entries.add(DRILL_HEAD);
						entries.add(DRILL_MOTOR);
						entries.add(DRILL_HANDLE);
						entries.add(PORTABLE_DRILL);
						entries.add(SLAG_PLATE);
						entries.add(DOOR_SHIELD);
						entries.add(RISEN_SHOVEL);
						entries.add(RISEN_BLADE);
						entries.add(RISEN_AXE);
						entries.add(RIB_LAUNCHER);
						entries.add(BONE_SHARD);
						entries.add(SCRAP_SHARD);
						entries.add(COIL_SHARD);
						SPAWN_EGGS.forEach(entries::add);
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

	private static Item spawnEgg(String mob, EntityType<? extends MobEntity> type, int primary, int secondary) {
		return register(mob + "_spawn_egg", new SpawnEggItem(type, primary, secondary, new Item.Settings()));
	}

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, MobInvasion.id(name), item);
	}

	/** Appelée à l'initialisation : charger la classe suffit à exécuter les champs statiques. */
	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> SPAWN_EGGS.forEach(entries::add));
		// Vanilla n'apprend aux distributeurs que ses propres œufs : on reprend le même comportement pour les nôtres
		DispenserBehavior vanillaEgg = DispenserBlock.BEHAVIORS.get(Items.ZOMBIE_SPAWN_EGG);
		SPAWN_EGGS.forEach(egg -> DispenserBlock.registerBehavior(egg, vanillaEgg));
	}
}
