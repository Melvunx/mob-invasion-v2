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
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class ModModelProvider extends FabricModelProvider {
	private final FabricDataOutput output;

	public ModModelProvider(FabricDataOutput output) {
		super(output);
		this.output = output;
	}

	@Override
	public void generateBlockStateModels(BlockStateModelGenerator generator) {
	}

	@Override
	public void generateItemModels(ItemModelGenerator generator) {
		item(generator, ModItems.PORTAL_SHARD, Items.ECHO_SHARD);
		// Les balises sont en 3D : leur modèle models/item/<id>.json est fourni à la main
		item(generator, ModItems.INVOCATION_AMULET, Items.TOTEM_OF_UNDYING);
		item(generator, ModItems.RECALL_STONE, Items.ENDER_EYE);
	}

	/** Utilise textures/item/<nom>.png dès qu'il existe, sinon la texture vanilla provisoire. */
	private void item(ItemModelGenerator generator, Item item, Item placeholder) {
		Identifier id = Registries.ITEM.getId(item);
		boolean delivered = output.getModContainer()
				.findPath("assets/" + id.getNamespace() + "/textures/item/" + id.getPath() + ".png")
				.isPresent();
		Models.GENERATED.upload(ModelIds.getItemModelId(item), TextureMap.layer0(delivered ? item : placeholder),
				generator.writer);
	}
}
