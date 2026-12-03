package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.melvunx.mobinvasion.portal.PortalPhase;
import net.melvunx.mobinvasion.portal.spawn.NaturalPortalSpawner;
import net.melvunx.mobinvasion.registry.ModEntities;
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
		translations.add(ModEntities.PORTAL, "Portail d'invasion");
		translations.add("portal_type.mob-invasion.zombie_portal", "Portail zombie");
		translations.add(PortalPhase.OPENING.translationKey(), "Ouverture");
		translations.add(PortalPhase.WAVE.translationKey(), "Vague en cours");
		translations.add(PortalPhase.BETWEEN_WAVES.translationKey(), "Entre deux vagues");
		translations.add(PortalPhase.BOSS.translationKey(), "Boss");
		translations.add(PortalPhase.CLOSING.translationKey(), "Fermeture");
		translations.add("message.mob-invasion.invasion.unknown_type", "Type de portail inconnu : %s");
		translations.add("message.mob-invasion.invasion.not_night", "Un portail ne peut s'ouvrir que la nuit");
		translations.add("message.mob-invasion.invasion.no_space", "Aucun sol plat et dégagé pour ouvrir un portail ici");
		translations.add("message.mob-invasion.invasion.started", "%s ouvert en %s %s %s");
		translations.add("message.mob-invasion.invasion.stopped", "Fermeture de %s portail(s)");
		translations.add("message.mob-invasion.invasion.list", "Portails chargés : %s");
		translations.add("message.mob-invasion.invasion.list_entry", "- %s en %s %s %s (%s) : %s");
		translations.add(NaturalPortalSpawner.UNLOCK_MESSAGE_KEY, "Une force inconnue tente d'envahir votre monde !");
		translations.add(NaturalPortalSpawner.OPENING_MESSAGE_KEY, "Un portail d'invasion s'ouvre non loin d'ici...");
		translations.add("message.mob-invasion.invasion.animated", "Animation %s jouée sur %s portail(s)");
		translations.add("bossbar.mob-invasion.portal", "%s - Vague %s/%s");
	}
}
