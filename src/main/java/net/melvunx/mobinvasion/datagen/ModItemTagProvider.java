package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.melvunx.mobinvasion.registry.ModItemTags;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.item.Item;

import java.util.concurrent.CompletableFuture;

/** Objets enchantables par les enchantements du mod. */
public class ModItemTagProvider extends FabricTagProvider<Item> {
	public ModItemTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, RegistryKeys.ITEM, registries);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup registries) {
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_DIMENSIONAL_PERSISTENCE).add(ModItems.BOUND_RECALL);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_DIMENSIONAL_EFFICIENCY)
				.add(ModItems.BOUND_RECALL, ModItems.NETHER_IGNITER);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_DIMENSIONAL_CAPACITY).add(ModItems.BOUND_RECALL);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_DRILL).add(ModItems.PORTABLE_DRILL);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_DOOR_SHIELD).add(ModItems.DOOR_SHIELD);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_STUNNING).add(ModItems.DOOR_SHIELD);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_RISEN_SHOVEL).add(ModItems.RISEN_SHOVEL);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_FINISHER).addOptionalTag(ItemTags.SHOVELS);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_RISEN_BLADE).add(ModItems.RISEN_BLADE);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_RISEN_AXE).add(ModItems.RISEN_AXE);
		getOrCreateTagBuilder(ModItemTags.ENCHANTABLE_RIB_LAUNCHER).add(ModItems.RIB_LAUNCHER);
		// Étiquette vanilla des haches : Tranchant, Efficacité, Solidité… (et elle brise les boucliers)
		getOrCreateTagBuilder(ItemTags.AXES).add(ModItems.RISEN_AXE);
		// Étiquette vanilla des épées : Tranchant, Châtiment, Aura de feu, Solidité, Raccommodage…
		getOrCreateTagBuilder(ItemTags.SWORDS).add(ModItems.RISEN_BLADE);
		// Étiquette vanilla des pelles : Efficacité, Toucher de soie, Solidité, Raccommodage…
		getOrCreateTagBuilder(ItemTags.SHOVELS).add(ModItems.RISEN_SHOVEL);
		// Casques : Respiration, Protection, Solidité… passent par l'étiquette vanilla
		getOrCreateTagBuilder(ItemTags.HEAD_ARMOR).add(ModItems.DIVING_HELMET, ModItems.ABYSSAL_DIVING_HELMET,
				ModItems.BUCKET_HELMET);
		// Étiquette vanilla des pioches : enchantements de minage, Solidité, Raccommodage
		getOrCreateTagBuilder(ItemTags.PICKAXES).add(ModItems.PORTABLE_DRILL);
		// Solidité et Raccommodage lisent cette étiquette vanilla : l'ajouter suffit à les accepter
		getOrCreateTagBuilder(ItemTags.DURABILITY_ENCHANTABLE).add(ModItems.BOUND_RECALL, ModItems.NETHER_IGNITER,
				ModItems.DOOR_SHIELD, ModItems.RIB_LAUNCHER);
	}
}
