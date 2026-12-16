package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.melvunx.mobinvasion.registry.ModBlockTags;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

/** Étiquettes de blocs : le niveau de minage des outils du déterré. */
public class ModBlockTagProvider extends FabricTagProvider<Block> {
	public ModBlockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, RegistryKeys.BLOCK, registries);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup registries) {
		// Plus haut que le fer (les débris antiques, l'ancre de réapparition et le bloc de netherite passent),
		// moins que le diamant (pas d'obsidienne)
		getOrCreateTagBuilder(ModBlockTags.INCORRECT_FOR_RISEN_TOOL)
				.add(Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN);
	}
}
