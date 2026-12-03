package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.melvunx.mobinvasion.portal.PortalPhase;
import net.melvunx.mobinvasion.portal.spawn.NaturalPortalSpawner;
import net.melvunx.mobinvasion.registry.ModEntities;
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
		translations.add(ModEntities.PORTAL, "Invasion Portal");
		translations.add("portal_type.mob-invasion.zombie_portal", "Zombie Portal");
		translations.add(PortalPhase.OPENING.translationKey(), "Opening");
		translations.add(PortalPhase.WAVE.translationKey(), "Wave in progress");
		translations.add(PortalPhase.BETWEEN_WAVES.translationKey(), "Between waves");
		translations.add(PortalPhase.BOSS.translationKey(), "Boss");
		translations.add(PortalPhase.CLOSING.translationKey(), "Closing");
		translations.add("message.mob-invasion.invasion.unknown_type", "Unknown portal type: %s");
		translations.add("message.mob-invasion.invasion.not_night", "Portals can only be opened at night");
		translations.add("message.mob-invasion.invasion.no_space", "No flat, clear ground to open a portal here");
		translations.add("message.mob-invasion.invasion.started", "%s opened at %s %s %s");
		translations.add("message.mob-invasion.invasion.stopped", "Closing %s portal(s)");
		translations.add("message.mob-invasion.invasion.list", "Loaded portals: %s");
		translations.add("message.mob-invasion.invasion.list_entry", "- %s at %s %s %s (%s): %s");
		translations.add(NaturalPortalSpawner.UNLOCK_MESSAGE_KEY, "An unknown force is trying to invade your world!");
		translations.add(NaturalPortalSpawner.OPENING_MESSAGE_KEY, "An invasion portal is opening nearby...");
		translations.add("message.mob-invasion.invasion.animated", "Animation %s played on %s portal(s)");
		translations.add("bossbar.mob-invasion.portal", "%s - Wave %s/%s");
	}
}
