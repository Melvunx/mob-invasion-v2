package net.melvunx.mobinvasion.item;

import net.minecraft.item.ItemStack;

/** Objet 3D dont la texture change avec son état (cristal éteint, montre expirée…). */
public interface ItemTextureState {
	/** Suffixe de la texture : {@code ""} pour la texture normale, sinon par exemple {@code "_empty"}. */
	String textureSuffix(ItemStack stack);
}
