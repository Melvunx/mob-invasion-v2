package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Matières des casques du mod. Seul le casque existe : les autres pièces ne sont pas déclarées. */
public final class ModArmorMaterials {
	private static final int ENCHANTABILITY = 9;

	public static final RegistryEntry<ArmorMaterial> DIVING = register("diving", 2, () -> Ingredient.ofItems(ModItems.STEEL_PLATE));
	public static final RegistryEntry<ArmorMaterial> ABYSSAL = register("abyssal", 3, () -> Ingredient.ofItems(ModItems.STEEL_PLATE));
	public static final RegistryEntry<ArmorMaterial> BUCKET = register("bucket", 1,
			() -> Ingredient.ofItems(Items.IRON_INGOT));

	private ModArmorMaterials() {
	}

	private static RegistryEntry<ArmorMaterial> register(String name, int protection, Supplier<Ingredient> repair) {
		return Registry.registerReference(Registries.ARMOR_MATERIAL, MobInvasion.id(name), new ArmorMaterial(
				Map.of(ArmorItem.Type.HELMET, protection), ENCHANTABILITY, SoundEvents.ITEM_ARMOR_EQUIP_IRON,
				// Fourni à la demande : la plaque n'est pas encore enregistrée quand la matière l'est
				repair,
				// La texture portée vient de GeckoLib, ce calque n'est jamais dessiné
				List.of(new ArmorMaterial.Layer(MobInvasion.id(name))), 0.0F, 0.0F));
	}
}
