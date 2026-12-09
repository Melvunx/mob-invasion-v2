package net.melvunx.mobinvasion.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.melvunx.mobinvasion.client.screen.ModConfigScreen;
import net.melvunx.mobinvasion.item.InvocationAmuletItem;
import net.melvunx.mobinvasion.portal.PortalPhase;
import net.melvunx.mobinvasion.portal.RitualActivation;
import net.melvunx.mobinvasion.portal.spawn.NaturalPortalSpawner;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.melvunx.mobinvasion.travel.TeleportCheck;
import net.melvunx.mobinvasion.item.RecallStoneItem;
import net.melvunx.mobinvasion.travel.Recall;
import net.melvunx.mobinvasion.item.compass.CompassMode;
import net.melvunx.mobinvasion.item.compass.DimensionalCompassItem;
import net.melvunx.mobinvasion.boss.BossBond;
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
		translations.add(ModConfigScreen.TITLE_KEY, "Réglages de Mob Invasion !");
		translations.add(ModConfigScreen.REMOTE_TITLE_KEY, "Mob Invasion ! (mondes solo uniquement)");
		translations.add("config.mob-invasion.format.value", "%s");
		translations.add("config.mob-invasion.format.percent", "%s %%");
		translations.add(ModConfigScreen.PREFIX + "natural_portals_enabled", "Portails naturels");
		translations.add(ModConfigScreen.PREFIX + "natural_portals_enabled" + ModConfigScreen.TOOLTIP_SUFFIX, "Des portails peuvent s'ouvrir la nuit");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_chance_per_night", "Chance par nuit");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_chance_per_night" + ModConfigScreen.TOOLTIP_SUFFIX, "Un seul tirage par nuit pour tout le monde");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_first_day", "Premier jour");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_first_day" + ModConfigScreen.TOOLTIP_SUFFIX, "Aucun portail avant la nuit de ce jour");
		translations.add(ModConfigScreen.PREFIX + "cave_portals_enabled", "Portails en grotte");
		translations.add(ModConfigScreen.PREFIX + "cave_portals_enabled" + ModConfigScreen.TOOLTIP_SUFFIX, "Des portails peuvent s'ouvrir près des joueurs sous terre");
		translations.add(ModConfigScreen.PREFIX + "cave_portal_ratio", "Part en grotte");
		translations.add(ModConfigScreen.PREFIX + "cave_portal_ratio" + ModConfigScreen.TOOLTIP_SUFFIX, "Utilisée quand des joueurs sont sous terre et en surface");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_enabled", "Barre de progression");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_enabled" + ModConfigScreen.TOOLTIP_SUFFIX, "Affiche la progression d'un portail aux joueurs proches");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_radius", "Distance de la barre");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "En blocs");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_target_range", "Portée de ciblage");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_target_range" + ModConfigScreen.TOOLTIP_SUFFIX, "Distance à laquelle les mobs de portail te traquent la nuit, en blocs");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_despawn_delay_seconds", "Délai de disparition");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_despawn_delay_seconds" + ModConfigScreen.TOOLTIP_SUFFIX, "Secondes sans cible avant la disparition des husks après l'aube");
		translations.add(ModConfigScreen.PREFIX + "portal_shard_drop_chance", "Chance de fragment");
		translations.add(ModConfigScreen.PREFIX + "portal_shard_drop_chance" + ModConfigScreen.TOOLTIP_SUFFIX, "Chance qu'un mob de portail tué par un joueur lâche un fragment");
		translations.add(ModItems.INVOCATION_AMULET, "Amulette d'invocation");
		translations.add(InvocationAmuletItem.TOOLTIP_KEY, "Clic droit sur un sol plat, la nuit, pour ouvrir un portail rituel");
		translations.add(RitualActivation.Result.WRONG_DIMENSION.translationKey(), "L'amulette ne fonctionne que dans l'Overworld");
		translations.add(RitualActivation.Result.PEACEFUL.translationKey(), "L'amulette reste muette en difficulté Paisible");
		translations.add(RitualActivation.Result.NOT_NIGHT.translationKey(), "L'amulette ne s'éveille que la nuit");
		translations.add(RitualActivation.Result.BAD_SURFACE.translationKey(), "Utilise l'amulette sur le dessus d'un bloc plein");
		translations.add(RitualActivation.Result.ALREADY_ACTIVE.translationKey(), "Ton invasion précédente n'est pas terminée");
		translations.add(RitualActivation.Result.NO_SPACE.translationKey(), "Le rituel demande un sol plat et dégagé");
		translations.add(ModConfigScreen.PREFIX + "ritual_mob_glow_delay_seconds", "Délai de brillance");
		translations.add(ModConfigScreen.PREFIX + "ritual_mob_glow_delay_seconds" + ModConfigScreen.TOOLTIP_SUFFIX, "Secondes sans mort avant que les mobs du rituel brillent");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_emeralds", "Prix balise : émeraudes");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_emeralds" + ModConfigScreen.TOOLTIP_SUFFIX, "Prix d'une balise chez le marchand ambulant");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_shards", "Prix balise : fragments");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_shards" + ModConfigScreen.TOOLTIP_SUFFIX, "Fragments demandés par le marchand ambulant");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_cooldown_seconds", "Rappel : délai après coup");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_cooldown_seconds" + ModConfigScreen.TOOLTIP_SUFFIX, "Secondes après des dégâts pendant lesquelles le rappel est refusé");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_radius", "Rappel : rayon ennemi");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "Un mob qui te cible à cette distance bloque le rappel");
		translations.add(ModEffects.DIMENSIONAL_INSTABILITY.value(), "Instabilité dimensionnelle");
		translations.add(TeleportCheck.Result.UNSTABLE.translationKey(), "L'instabilité dimensionnelle empêche toute téléportation");
		translations.add(TeleportCheck.Result.RECENT_DAMAGE.translationKey(), "Tu as été blessé trop récemment");
		translations.add(TeleportCheck.Result.TARGETED.translationKey(), "Une créature hostile te traque");
		translations.add(ModItems.RECALL_STONE, "Pierre de rappel");
		translations.add(RecallStoneItem.TOOLTIP_KEY, "Usage unique : retour à ton point de réapparition, hors combat");
		translations.add(Recall.MISSING_SPAWN_KEY, "Ton lit ou ton ancre est absent ou obstrué : retour au spawn du monde");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_radius", "Balise : portée");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "Les balises réagissent à un portail à cette distance");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_open_radius", "Balise : ouverture");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_open_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "Les balises s'ouvrent quand un portail est plus près");
		translations.add(ModConfigScreen.PREFIX + "compass_max_range", "Boussole : portée maximale");
		translations.add(ModConfigScreen.PREFIX + "compass_max_range" + ModConfigScreen.TOOLTIP_SUFFIX, "Distance en blocs au-delà de laquelle la boussole ignore les portails (0 = illimitée)");
		translations.add(ModConfigScreen.PREFIX + "instability_milk_divisor", "Lait : diviseur d'instabilité");
		translations.add(ModConfigScreen.PREFIX + "instability_milk_divisor" + ModConfigScreen.TOOLTIP_SUFFIX, "Boire du lait divise l'instabilité dimensionnelle restante par cette valeur (1 = sans effet)");
		translations.add(ModItems.DIMENSIONAL_COMPASS, "Boussole dimensionnelle");
		translations.add(DimensionalCompassItem.TOOLTIP_KEY, "Sneak + clic droit pour changer de cible");
		translations.add(CompassMode.INVASION.translationKey(), "Cible : portails d'invasion");
		translations.add(CompassMode.TWIN.translationKey(), "Cible : portails jumeaux");
		translations.add(ModEntities.ZOMBIE_LORD, "Seigneur zombie");
		translations.add(BossBond.REWARD_KEY, "Victoire ! Le coffre de récompense est apparu en %s %s %s");
		translations.add(BossBond.VANISH_KEY, "%s s'évanouit avec l'aube");
		translations.add("message.mob-invasion.invasion.boss", "Boss invoqué sur %s portail(s)");
	}
}
