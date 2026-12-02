package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class ModEnglishLangProvider extends FabricLanguageProvider {
	public ModEnglishLangProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
		super(output, "en_us", registries);
	}

	@Override
	public void generateTranslations(RegistryWrapper.WrapperLookup registries, TranslationBuilder translations) {
		translations.add(ModItems.ITEM_GROUP_TRANSLATION_KEY, "Mob Invasion !");
		translations.add(ModItems.PORTAL_SHARD, "Portal Shard");
		translations.add(ModItems.DIMENSIONAL_BEACON, "Dimensional Beacon");
	}
}
