package net.melvunx.mobinvasion.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.melvunx.mobinvasion.registry.ModRecipes;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.RawShapedRecipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;

/**
 * Recette façonnée qui reporte les enchantements du bouclier vanilla sur le Bouclier-porte. Elle hérite de
 * {@link ShapedRecipe} pour que le livre de recettes la dessine bien.
 */
public class DoorShieldRecipe extends ShapedRecipe {
	private final RawShapedRecipe pattern;
	private final ItemStack output;

	public DoorShieldRecipe(String group, CraftingRecipeCategory category, RawShapedRecipe pattern, ItemStack output) {
		super(group, category, pattern, output);
		this.pattern = pattern;
		this.output = output;
	}

	@Override
	public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
		ItemStack result = super.craft(input, lookup);
		for (int slot = 0; slot < input.getSize(); slot++) {
			ItemStack shield = input.getStackInSlot(slot);
			if (shield.isOf(Items.SHIELD)) {
				copy(shield, result, DataComponentTypes.ENCHANTMENTS);
				copy(shield, result, DataComponentTypes.CUSTOM_NAME);
				copy(shield, result, DataComponentTypes.REPAIR_COST);
				break;
			}
		}
		return result;
	}

	private static <T> void copy(ItemStack from, ItemStack to, ComponentType<T> component) {
		T value = from.get(component);
		if (value != null) {
			to.set(component, value);
		}
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return ModRecipes.DOOR_SHIELD;
	}

	public static class Serializer implements RecipeSerializer<DoorShieldRecipe> {
		private static final MapCodec<DoorShieldRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
				CraftingRecipeCategory.CODEC.fieldOf("category").orElse(CraftingRecipeCategory.MISC)
						.forGetter(ShapedRecipe::getCategory),
				RawShapedRecipe.CODEC.forGetter(recipe -> recipe.pattern),
				ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(recipe -> recipe.output)
		).apply(instance, DoorShieldRecipe::new));

		private static final PacketCodec<RegistryByteBuf, DoorShieldRecipe> PACKET_CODEC = PacketCodec.ofStatic(
				(buf, recipe) -> {
					buf.writeString(recipe.getGroup());
					buf.writeEnumConstant(recipe.getCategory());
					RawShapedRecipe.PACKET_CODEC.encode(buf, recipe.pattern);
					ItemStack.PACKET_CODEC.encode(buf, recipe.output);
				},
				buf -> new DoorShieldRecipe(buf.readString(), buf.readEnumConstant(CraftingRecipeCategory.class),
						RawShapedRecipe.PACKET_CODEC.decode(buf), ItemStack.PACKET_CODEC.decode(buf)));

		@Override
		public MapCodec<DoorShieldRecipe> codec() {
			return CODEC;
		}

		@Override
		public PacketCodec<RegistryByteBuf, DoorShieldRecipe> packetCodec() {
			return PACKET_CODEC;
		}
	}
}
