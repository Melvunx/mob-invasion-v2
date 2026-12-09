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
	/** Objets qui acceptent Efficacité dimensionnelle (plus tard aussi l'Allumeur du Nether). */
	public static final TagKey<Item> ENCHANTABLE_DIMENSIONAL_EFFICIENCY = TagKey.of(RegistryKeys.ITEM,
			MobInvasion.id("enchantable/dimensional_efficiency"));
	/** Objets qui acceptent Capacité dimensionnelle. */
	public static final TagKey<Item> ENCHANTABLE_DIMENSIONAL_CAPACITY = TagKey.of(RegistryKeys.ITEM,
			MobInvasion.id("enchantable/dimensional_capacity"));

	private ModItemTags() {
	}
}
