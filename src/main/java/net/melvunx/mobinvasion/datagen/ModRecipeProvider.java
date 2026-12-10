package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
	public ModRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, registries);
	}

	@Override
	public void generate(RecipeExporter exporter) {
		ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.INVOCATION_AMULET)
				.pattern("PFP")
				.pattern("FBF")
				.pattern("FFF")
				.input('P', Items.GOLD_NUGGET)
				.input('F', ModItems.PORTAL_SHARD)
				.input('B', ModItems.DIMENSIONAL_BEACON)
				// La recette apparaît dans le livre dès que le joueur a une balise
				.criterion(hasItem(ModItems.DIMENSIONAL_BEACON), conditionsFromItem(ModItems.DIMENSIONAL_BEACON))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, ModItems.STABILIZER)
				.pattern(" A ")
				.pattern("FBF")
				.pattern("OIO")
				.input('A', Items.AMETHYST_SHARD)
				.input('F', ModItems.PORTAL_SHARD)
				.input('B', ModItems.DIMENSIONAL_BEACON)
				.input('O', Items.OBSIDIAN)
				.input('I', Items.IRON_BLOCK)
				.criterion(hasItem(ModItems.DIMENSIONAL_BEACON), conditionsFromItem(ModItems.DIMENSIONAL_BEACON))
				.offerTo(exporter);
	}
}
