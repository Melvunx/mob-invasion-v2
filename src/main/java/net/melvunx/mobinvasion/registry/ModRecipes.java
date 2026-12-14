package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.recipe.DoorShieldRecipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Types de recettes propres au mod. */
public final class ModRecipes {
	public static final RecipeSerializer<DoorShieldRecipe> DOOR_SHIELD = Registry.register(Registries.RECIPE_SERIALIZER,
			MobInvasion.id("door_shield"), new DoorShieldRecipe.Serializer());

	private ModRecipes() {
	}

	/** Charger la classe suffit à exécuter les champs statiques. */
	public static void register() {
	}
}
