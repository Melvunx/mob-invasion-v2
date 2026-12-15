package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;

/**
 * Le Bouclier-porte : un bouclier vanilla plus solide, réparé avec des plaques de scories. Il hérite de
 * {@link ShieldItem} pour le blocage ; le coup de bouclier est dans {@link DoorShieldBash}.
 */
public class DoorShieldItem extends ShieldItem {
	public static final int DURABILITY = 672;
	/** Vanilla ne propose pas le bouclier à la table d'enchantement (enchantabilité 0) : le nôtre si. */
	private static final int ENCHANTABILITY = 9;

	public DoorShieldItem(Settings settings) {
		super(settings);
	}

	/** Sans ça, chaque point d'usure relance l'animation de dégaine et coupe celle du coup de bouclier. */
	@Override
	public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
		return !newStack.isOf(oldStack.getItem());
	}

	@Override
	public boolean canRepair(ItemStack stack, ItemStack ingredient) {
		// Sans appeler ShieldItem, qui accepterait les planches
		return ingredient.isOf(ModItems.SLAG_PLATE);
	}

	@Override
	public int getEnchantability() {
		return ENCHANTABILITY;
	}
}
