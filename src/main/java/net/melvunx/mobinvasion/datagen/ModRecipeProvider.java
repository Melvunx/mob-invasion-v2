package net.melvunx.mobinvasion.datagen;

import java.util.Map;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.recipe.DoorShieldRecipe;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RawShapedRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.util.Identifier;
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

		// Recette spéciale (garde les enchantements du bouclier) : le constructeur JSON vanilla ne sait pas l'écrire
		Identifier doorShield = MobInvasion.id("door_shield");
		exporter.accept(doorShield,
				new DoorShieldRecipe("", CraftingRecipeCategory.EQUIPMENT,
						RawShapedRecipe.create(Map.of('P', Ingredient.ofItems(ModItems.SLAG_PLATE),
								'I', Ingredient.ofItems(Items.IRON_INGOT), 'B', Ingredient.ofItems(Items.SHIELD)),
								"PIP", "PBP", " P "),
						new ItemStack(ModItems.DOOR_SHIELD)),
				exporter.getAdvancementBuilder()
						.criterion("has_slag_plate", conditionsFromItem(ModItems.SLAG_PLATE))
						.criterion("has_the_recipe", RecipeUnlockedCriterion.create(doorShield))
						.rewards(AdvancementRewards.Builder.recipe(doorShield))
						.criteriaMerger(AdvancementRequirements.CriterionMerger.OR)
						.build(doorShield.withPrefixedPath("recipes/combat/")));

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

		// Objets dimensionnels : recettes validées par Melvin (ITEM.md, 2026-12-15). La balise ne se fabrique pas
		ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.DIMENSIONAL_COMPASS)
				.pattern(" Q ")
				.pattern("QCQ")
				.pattern(" F ")
				.input('Q', ModItems.QUARRY_CABLE)
				.input('C', Items.COMPASS)
				.input('F', ModItems.PORTAL_SHARD)
				.criterion(hasItem(ModItems.QUARRY_CABLE), conditionsFromItem(ModItems.QUARRY_CABLE))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.TRANSPORTATION, ModItems.RECALL_STONE, 4)
				.pattern(" E ")
				.pattern("EBE")
				.pattern(" E ")
				.input('E', Items.ENDER_PEARL)
				.input('B', ModItems.DIMENSIONAL_BEACON)
				.criterion(hasItem(ModItems.DIMENSIONAL_BEACON), conditionsFromItem(ModItems.DIMENSIONAL_BEACON))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.TRANSPORTATION, ModItems.BOUND_RECALL)
				.pattern("GFG")
				.pattern("EBE")
				.pattern("CIC")
				.input('G', Items.GLOWSTONE_DUST)
				.input('F', ModItems.PORTAL_SHARD)
				.input('E', Items.ENDER_PEARL)
				.input('B', ModItems.DIMENSIONAL_BEACON)
				.input('C', ModItems.CYAN_COIL)
				.input('I', Items.IRON_INGOT)
				.criterion(hasItem(ModItems.DIMENSIONAL_BEACON), conditionsFromItem(ModItems.DIMENSIONAL_BEACON))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, ModItems.INFERNAL_BEACON)
				.pattern(" P ")
				.pattern("RBR")
				.pattern(" P ")
				.input('P', Items.BLAZE_POWDER)
				.input('R', Items.REPEATER)
				.input('B', ModItems.DIMENSIONAL_BEACON)
				.criterion(hasItem(ModItems.DIMENSIONAL_BEACON), conditionsFromItem(ModItems.DIMENSIONAL_BEACON))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.TOOLS, ModItems.NETHER_IGNITER)
				.pattern(" FE")
				.pattern("NIF")
				.pattern("S  ")
				.input('F', ModItems.PORTAL_SHARD)
				.input('E', Items.ENDER_PEARL)
				.input('N', Items.GOLD_NUGGET)
				.input('I', ModItems.INFERNAL_BEACON)
				.input('S', ModItems.STEEL_PLATE)
				.criterion(hasItem(ModItems.INFERNAL_BEACON), conditionsFromItem(ModItems.INFERNAL_BEACON))
				.offerTo(exporter);

		// Armes des guerriers déterrés (grilles validées le 2026-12-16)
		ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.RISEN_SHOVEL)
				.pattern(" S ")
				.pattern("SCS")
				.pattern(" BQ")
				.input('S', ModItems.SLAG_PLATE)
				.input('C', ModItems.CYAN_COIL)
				.input('B', Items.BONE)
				.input('Q', ModItems.QUARRY_CABLE)
				.criterion(hasItem(ModItems.SLAG_PLATE), conditionsFromItem(ModItems.SLAG_PLATE))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.RISEN_BLADE)
				.pattern(" P ")
				.pattern(" P ")
				.pattern("SBC")
				.input('P', ModItems.STEEL_PLATE)
				.input('S', ModItems.SLAG_PLATE)
				.input('B', Items.BONE)
				.input('C', ModItems.CYAN_COIL)
				.criterion(hasItem(ModItems.STEEL_PLATE), conditionsFromItem(ModItems.STEEL_PLATE))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.RISEN_AXE)
				.pattern("PCP")
				.pattern("PBP")
				.pattern("SBQ")
				.input('P', ModItems.STEEL_PLATE)
				.input('C', ModItems.CYAN_COIL)
				.input('B', Items.BONE)
				.input('S', ModItems.SLAG_PLATE)
				.input('Q', ModItems.QUARRY_CABLE)
				.criterion(hasItem(ModItems.STEEL_PLATE), conditionsFromItem(ModItems.STEEL_PLATE))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.RIB_LAUNCHER)
				.pattern("BCB")
				.pattern("QPQ")
				.pattern(" B ")
				.input('B', Items.BONE)
				.input('C', ModItems.CYAN_COIL)
				.input('Q', ModItems.QUARRY_CABLE)
				.input('P', ModItems.STEEL_PLATE)
				.criterion(hasItem(ModItems.STEEL_PLATE), conditionsFromItem(ModItems.STEEL_PLATE))
				.offerTo(exporter);
		// Munitions : sans forme, plusieurs éclats par matériau (rendements à régler en jeu)
		ShapelessRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.BONE_SHARD, 4)
				.input(Items.BONE)
				.criterion(hasItem(Items.BONE), conditionsFromItem(Items.BONE))
				.offerTo(exporter);
		ShapelessRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.SCRAP_SHARD, 4)
				.input(ModItems.RUSTY_SCRAP)
				.criterion(hasItem(ModItems.RUSTY_SCRAP), conditionsFromItem(ModItems.RUSTY_SCRAP))
				.offerTo(exporter);
		ShapelessRecipeJsonBuilder.create(RecipeCategory.COMBAT, ModItems.COIL_SHARD, 2)
				.input(ModItems.CYAN_COIL)
				.input(ModItems.BONE_SHARD)
				.criterion(hasItem(ModItems.CYAN_COIL), conditionsFromItem(ModItems.CYAN_COIL))
				.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.TRANSPORTATION, ModItems.DEATH_PORTAL)
				.pattern(" F ")
				.pattern("FRF")
				.pattern(" S ")
				.input('F', ModItems.PORTAL_SHARD)
				.input('R', Items.RECOVERY_COMPASS)
				.input('S', ModItems.RECALL_STONE)
				.criterion(hasItem(Items.RECOVERY_COMPASS), conditionsFromItem(Items.RECOVERY_COMPASS))
				.offerTo(exporter);

		// Recyclage des butins des zombies
		ShapelessRecipeJsonBuilder.create(RecipeCategory.MISC, Items.COPPER_INGOT)
				.input(ModItems.QUARRY_CABLE)
				.criterion(hasItem(ModItems.QUARRY_CABLE), conditionsFromItem(ModItems.QUARRY_CABLE))
				.offerTo(exporter, MobInvasion.id("copper_ingot_from_quarry_cable"));

		ShapelessRecipeJsonBuilder.create(RecipeCategory.MISC, Items.IRON_NUGGET, 4)
				.input(ModItems.AIR_PIPE)
				.criterion(hasItem(ModItems.AIR_PIPE), conditionsFromItem(ModItems.AIR_PIPE))
				.offerTo(exporter, MobInvasion.id("iron_nugget_from_air_pipe"));
	}
}
