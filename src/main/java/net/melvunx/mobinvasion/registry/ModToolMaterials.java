package net.melvunx.mobinvasion.registry;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

/** Matériaux des outils du mod. Contrairement aux matériaux d'armure, ils ne passent par aucun registre. */
public enum ModToolMaterials implements ToolMaterial {
	/** Foreuse portative : niveau du fer, un peu plus rapide, deux fois plus solide. */
	DRILL(500, 7.0F, 2.0F, 14),
	/**
	 * Armes des guerriers déterrés : entre le fer (250, 6, 2, 14) et le diamant (1561, 8, 3, 10). Niveau de
	 * minage entre les deux (voir {@link ModBlockTags#INCORRECT_FOR_RISEN_TOOL}).
	 */
	RISEN(600, 7.0F, 2.5F, 12);

	private final int durability;
	private final float miningSpeed;
	private final float attackDamage;
	private final int enchantability;

	ModToolMaterials(int durability, float miningSpeed, float attackDamage, int enchantability) {
		this.durability = durability;
		this.miningSpeed = miningSpeed;
		this.attackDamage = attackDamage;
		this.enchantability = enchantability;
	}

	@Override
	public int getDurability() {
		return durability;
	}

	@Override
	public float getMiningSpeedMultiplier() {
		return miningSpeed;
	}

	@Override
	public float getAttackDamage() {
		return attackDamage;
	}

	/** Ce que l'outil ne peut PAS récolter : depuis la 1.20.5, le « niveau de minage » est une étiquette de blocs. */
	@Override
	public TagKey<Block> getInverseTag() {
		return this == RISEN ? ModBlockTags.INCORRECT_FOR_RISEN_TOOL : BlockTags.INCORRECT_FOR_IRON_TOOL;
	}

	@Override
	public int getEnchantability() {
		return enchantability;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return Ingredient.ofItems(ModItems.STEEL_PLATE);
	}
}
