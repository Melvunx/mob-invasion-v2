package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.data.client.ModelIds;
import net.minecraft.data.client.Models;
import net.minecraft.data.client.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricDataOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockStateModelGenerator generator) {
	}

	@Override
	public void generateItemModels(ItemModelGenerator generator) {
		// Textures vanilla provisoires, à remplacer par Models.GENERATED avec nos textures
		placeholder(generator, ModItems.PORTAL_SHARD, Items.ECHO_SHARD);
		placeholder(generator, ModItems.DIMENSIONAL_BEACON, Items.HEART_OF_THE_SEA);
	}

	private static void placeholder(ItemModelGenerator generator, Item item, Item textureSource) {
		Models.GENERATED.upload(ModelIds.getItemModelId(item), TextureMap.layer0(textureSource), generator.writer);
	}
}
