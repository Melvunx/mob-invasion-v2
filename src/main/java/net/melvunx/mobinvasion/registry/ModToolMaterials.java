package net.melvunx.mobinvasion.registry;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

/** Matériaux des outils du mod. Contrairement aux matériaux d'armure, ils ne passent par aucun registre. */
public enum ModToolMaterials implements ToolMaterial {
	/** Foreuse portative : niveau du fer, un peu plus rapide, deux fois plus solide. */
	DRILL;

	private static final int DURABILITY = 500;
	private static final float MINING_SPEED = 7.0F;
	private static final float ATTACK_DAMAGE = 2.0F;
	private static final int ENCHANTABILITY = 14;

	@Override
	public int getDurability() {
		return DURABILITY;
	}

	@Override
	public float getMiningSpeedMultiplier() {
		return MINING_SPEED;
	}

	@Override
	public float getAttackDamage() {
		return ATTACK_DAMAGE;
	}

	/** Ce que l'outil ne peut PAS récolter : depuis la 1.20.5, le « niveau de minage » est une étiquette de blocs. */
	@Override
	public TagKey<Block> getInverseTag() {
		return BlockTags.INCORRECT_FOR_IRON_TOOL;
	}

	@Override
	public int getEnchantability() {
		return ENCHANTABILITY;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return Ingredient.ofItems(ModItems.STEEL_PLATE);
	}
}
