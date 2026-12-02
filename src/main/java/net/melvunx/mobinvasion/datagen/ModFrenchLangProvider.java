package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class ModFrenchLangProvider extends FabricLanguageProvider {
	public ModFrenchLangProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, "fr_fr", registries);
	}

	@Override
	public void generateTranslations(RegistryWrapper.WrapperLookup registries, TranslationBuilder translations) {
		translations.add(ModItems.ITEM_GROUP_TRANSLATION_KEY, "Mob Invasion !");
		translations.add(ModItems.PORTAL_SHARD, "Fragment de portail");
		translations.add(ModItems.DIMENSIONAL_BEACON, "Balise dimensionnelle");
	}
}
