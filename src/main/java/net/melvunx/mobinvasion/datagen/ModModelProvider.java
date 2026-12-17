package net.melvunx.mobinvasion.datagen;

import java.util.Optional;
import net.minecraft.data.client.Model;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.compass.CompassNeedle;
import net.melvunx.mobinvasion.item.compass.CompassTarget;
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

import java.util.Locale;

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
		// Le rappel lié est en 3D : son modèle models/item/bound_recall.json est fourni à la main
		item(generator, ModItems.RUSTY_SCRAP, Items.IRON_NUGGET);
		item(generator, ModItems.BONE_SHARD, Items.BONE_MEAL);
		item(generator, ModItems.SCRAP_SHARD, Items.IRON_NUGGET);
		item(generator, ModItems.COIL_SHARD, Items.COPPER_INGOT);
		// Le Lance-côtes est en 3D : ses modèles models/item/rib_launcher(_empty).json sont fournis à la main
		item(generator, ModItems.QUARRY_CABLE, Items.LEAD);
		item(generator, ModItems.CYAN_COIL, Items.COPPER_INGOT);
		item(generator, ModItems.UNLIT_CYAN_LAMP, Items.REDSTONE_LAMP);
		item(generator, ModItems.AIR_PIPE, Items.LEAD);
		item(generator, ModItems.STEEL_PLATE, Items.IRON_INGOT);
		item(generator, ModItems.SLAG_PLATE, Items.IRON_INGOT);
		item(generator, ModItems.DIVING_HELMET, Items.IRON_HELMET);
		item(generator, ModItems.ABYSSAL_DIVING_HELMET, Items.TURTLE_HELMET);
		item(generator, ModItems.BUCKET_HELMET, Items.BUCKET);
		item(generator, ModItems.CYAN_LAMP, Items.REDSTONE_LAMP);
		item(generator, ModItems.DRILL_HEAD, Items.IRON_PICKAXE);
		item(generator, ModItems.DRILL_MOTOR, Items.PISTON);
		item(generator, ModItems.DRILL_HANDLE, Items.STICK);
		// La foreuse est en 3D : son modèle models/item/portable_drill.json est fourni à la main
		// Les œufs partagent le modèle vanilla, coloré en jeu avec les deux couleurs de l'item
		Model spawnEgg = new Model(Optional.of(Identifier.ofVanilla("item/template_spawn_egg")), Optional.empty());
		ModItems.SPAWN_EGGS.forEach(egg -> generator.register(egg, spawnEgg));
		compass(generator);
	}

	/** Boussole : un modèle par couleur et direction d'aiguille, choisi par le prédicat « needle ». */
	private void compass(ItemModelGenerator generator) {
		Identifier base = ModelIds.getItemModelId(ModItems.DIMENSIONAL_COMPASS);
		JsonArray overrides = new JsonArray();
		for (CompassTarget.Kind kind : CompassTarget.Kind.values()) {
			for (int direction = 0; direction < CompassNeedle.DIRECTIONS; direction++) {
				String suffix = String.format(Locale.ROOT, "_%s_%02d", kind.asString(), direction);
				Identifier model = base.withSuffixedPath(suffix);
				Models.GENERATED.upload(model, TextureMap.layer0(model), generator.writer);

				JsonObject predicate = new JsonObject();
				predicate.addProperty(MobInvasion.id("needle").toString(),
						CompassNeedle.predicate(CompassNeedle.state(kind, direction)));
				JsonObject override = new JsonObject();
				override.add("predicate", predicate);
				override.addProperty("model", model.toString());
				overrides.add(override);
			}
		}
		generator.writer.accept(base, () -> {
			JsonObject textures = new JsonObject();
			textures.addProperty("layer0", base.toString());
			JsonObject json = new JsonObject();
			json.addProperty("parent", "minecraft:item/generated");
			json.add("textures", textures);
			json.add("overrides", overrides);
			return json;
		});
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
