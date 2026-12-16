package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/** Étiquettes de blocs du mod (générées par datagen). */
public final class ModBlockTags {
	/**
	 * Blocs que les outils du déterré ne récoltent pas. Depuis la 1.20.5, un « niveau de minage » est cette liste
	 * de blocs interdits : le fer interdit tout ce qui demande le diamant, le diamant n'interdit rien. Ici, entre
	 * les deux : on garde seulement l'obsidienne, pour ne pas ouvrir le Nether sans pioche en diamant.
	 */
	public static final TagKey<Block> INCORRECT_FOR_RISEN_TOOL = TagKey.of(RegistryKeys.BLOCK,
			MobInvasion.id("incorrect_for_risen_tool"));

	private ModBlockTags() {
	}
}
