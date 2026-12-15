package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.EntityTypeTags;

import java.util.concurrent.CompletableFuture;

/** Sans ces tags, Châtiment et les potions de soin ne traiteraient pas nos zombies comme des morts-vivants. */
public class ModEntityTagProvider extends FabricTagProvider.EntityTypeTagProvider {
	public ModEntityTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, registries);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup lookup) {
		getOrCreateTagBuilder(EntityTypeTags.ZOMBIES).add(ModEntities.CASTOFF, ModEntities.WOODLOUSE, ModEntities.SHOVELER, ModEntities.DIVER,
				ModEntities.GATEKEEPER);
		getOrCreateTagBuilder(EntityTypeTags.UNDEAD).add(ModEntities.CASTOFF, ModEntities.WOODLOUSE, ModEntities.SHOVELER, ModEntities.DIVER,
				ModEntities.GATEKEEPER);
	}
}
