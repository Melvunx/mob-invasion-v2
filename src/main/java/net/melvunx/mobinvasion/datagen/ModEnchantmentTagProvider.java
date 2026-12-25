package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.EnchantmentTags;

import java.util.concurrent.CompletableFuture;

/** Étiquettes d'enchantements : celles qui décident ce que la table d'enchantement peut proposer. */
public class ModEnchantmentTagProvider extends FabricTagProvider<Enchantment> {
	public ModEnchantmentTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, RegistryKeys.ENCHANTMENT, registries);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup registries) {
		// Sans cette étiquette vanilla, un enchantement n'apparaît que par commande ou livre
		getOrCreateTagBuilder(EnchantmentTags.IN_ENCHANTING_TABLE)
				.add(ModEnchantments.DIMENSIONAL_PERSISTENCE)
				.add(ModEnchantments.DIMENSIONAL_EFFICIENCY)
				.add(ModEnchantments.DIMENSIONAL_CAPACITY)
				.add(ModEnchantments.DRILL_SERVOS)
				.add(ModEnchantments.DRILL_PIERCING)
				.add(ModEnchantments.DRILL_EXCAVATION)
				.add(ModEnchantments.SHIELD_KNOCKBACK)
				.add(ModEnchantments.STUNNING)
				.add(ModEnchantments.COOL_HEAD)
				.add(ModEnchantments.DEEP_SAP)
				.add(ModEnchantments.FINISHER)
				.add(ModEnchantments.LUNGE_KNOCKBACK)
				.add(ModEnchantments.LUNGE_DAMAGE)
				.add(ModEnchantments.WHIRL_DURATION)
				.add(ModEnchantments.WHIRL_TORNADO)
				.add(ModEnchantments.RIBCAGE_RANGE)
				.add(ModEnchantments.RIBCAGE_SPREAD)
				.add(ModEnchantments.RIBCAGE_FOCUS)
				.add(ModEnchantments.RIBCAGE_DRUM);
		getOrCreateTagBuilder(ModEnchantments.DRILL_EXCLUSIVE_SET)
				.add(ModEnchantments.DRILL_SERVOS)
				.add(ModEnchantments.DRILL_PIERCING);
		getOrCreateTagBuilder(ModEnchantments.LUNGE_EXCLUSIVE_SET)
				.add(ModEnchantments.LUNGE_KNOCKBACK)
				.add(ModEnchantments.LUNGE_DAMAGE);
		getOrCreateTagBuilder(ModEnchantments.WHIRL_EXCLUSIVE_SET)
				.add(ModEnchantments.WHIRL_DURATION)
				.add(ModEnchantments.WHIRL_TORNADO);
		getOrCreateTagBuilder(ModEnchantments.RIBCAGE_EXCLUSIVE_SET)
				.add(ModEnchantments.RIBCAGE_SPREAD)
				.add(ModEnchantments.RIBCAGE_FOCUS);
	}
}
