package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.data.server.recipe.CookingRecipeJsonBuilder;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.server.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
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

		// Recettes provisoires (ITEM.md)
		CookingRecipeJsonBuilder.createSmelting(Ingredient.ofItems(ModItems.RUSTY_SCRAP), RecipeCategory.MISC,
						ModItems.STEEL_PLATE, 0.35F, 200)
				.criterion(hasItem(ModItems.RUSTY_SCRAP), conditionsFromItem(ModItems.RUSTY_SCRAP))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.DIVING_HELMET)
				.pattern("SCS")
				.pattern("SGS")
				.pattern("A A")
				.input('S', ModItems.STEEL_PLATE)
				.input('C', Items.COPPER_INGOT)
				.input('G', Items.GLASS_PANE)
				.input('A', ModItems.AIR_PIPE)
				.criterion(hasItem(ModItems.AIR_PIPE), conditionsFromItem(ModItems.AIR_PIPE))
				.offerTo(exporter);

		// Foreuse portative : recettes validées par Melvin (ITEM.md)
		ShapelessRecipeJsonBuilder.create(RecipeCategory.MISC, ModItems.CYAN_LAMP)
				.input(ModItems.UNLIT_CYAN_LAMP)
				.input(Items.REDSTONE)
				.criterion(hasItem(ModItems.UNLIT_CYAN_LAMP), conditionsFromItem(ModItems.UNLIT_CYAN_LAMP))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.DRILL_HANDLE)
				.pattern("S")
				.pattern("P")
				.pattern("P")
				.input('S', ModItems.STEEL_PLATE)
				.input('P', ItemTags.PLANKS)
				.criterion(hasItem(ModItems.STEEL_PLATE), conditionsFromItem(ModItems.STEEL_PLATE))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.DRILL_MOTOR)
				.pattern(" Q ")
				.pattern("PCP")
				.pattern(" L ")
				.input('Q', ModItems.QUARRY_CABLE)
				.input('P', ModItems.STEEL_PLATE)
				.input('C', ModItems.CYAN_COIL)
				.input('L', ModItems.CYAN_LAMP)
				.criterion(hasItem(ModItems.CYAN_COIL), conditionsFromItem(ModItems.CYAN_COIL))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.PORTABLE_DRILL)
				.pattern("  T")
				.pattern(" M ")
				.pattern("H  ")
				.input('T', ModItems.DRILL_HEAD)
				.input('M', ModItems.DRILL_MOTOR)
				.input('H', ModItems.DRILL_HANDLE)
				.criterion(hasItem(ModItems.DRILL_HEAD), conditionsFromItem(ModItems.DRILL_HEAD))
				.offerTo(exporter);
	}
}
