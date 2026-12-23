package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/** Étiquettes d'objets du mod (générées par datagen). */
public final class ModItemTags {
	/** Objets qui acceptent Persistance dimensionnelle. */
	public static final TagKey<Item> ENCHANTABLE_DIMENSIONAL_PERSISTENCE = TagKey.of(RegistryKeys.ITEM,
			MobInvasion.id("enchantable/dimensional_persistence"));
	/** Objets qui acceptent Efficacité dimensionnelle. */
	public static final TagKey<Item> ENCHANTABLE_DIMENSIONAL_EFFICIENCY = TagKey.of(RegistryKeys.ITEM,
			MobInvasion.id("enchantable/dimensional_efficiency"));
	/** Objets qui acceptent Capacité dimensionnelle. */
	public static final TagKey<Item> ENCHANTABLE_DIMENSIONAL_CAPACITY = TagKey.of(RegistryKeys.ITEM,
			MobInvasion.id("enchantable/dimensional_capacity"));

	/** Objets qui acceptent les enchantements de foreuse. */
	public static final TagKey<Item> ENCHANTABLE_DRILL = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/drill"));
	public static final TagKey<Item> ENCHANTABLE_DOOR_SHIELD = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/door_shield"));
	/** Armes qui peuvent étourdir : le Bouclier-porte, plus tard le marteau. */
	public static final TagKey<Item> ENCHANTABLE_STUNNING = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/stunning"));

	/** Pelle du déterré : Sape profonde et Coup de grâce. */
	public static final TagKey<Item> ENCHANTABLE_RISEN_SHOVEL = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/risen_shovel"));

	/** Coup de grâce : toutes les pelles, vanilla comprises (étiquette vanilla des pelles). */
	public static final TagKey<Item> ENCHANTABLE_FINISHER = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/finisher"));

	/** Lame du déterré : Recul de fente et Fente acérée. */
	public static final TagKey<Item> ENCHANTABLE_RISEN_BLADE = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/risen_blade"));

	/** Hache du déterré : Tourbillon prolongé et Tornade. */
	public static final TagKey<Item> ENCHANTABLE_RISEN_AXE = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/risen_axe"));

	/** Lance-côtes : Portée osseuse, Éventail large, Concentration, Tambour étendu. */
	public static final TagKey<Item> ENCHANTABLE_RIB_LAUNCHER = TagKey.of(RegistryKeys.ITEM, MobInvasion.id("enchantable/rib_launcher"));

	private ModItemTags() {
	}
}
