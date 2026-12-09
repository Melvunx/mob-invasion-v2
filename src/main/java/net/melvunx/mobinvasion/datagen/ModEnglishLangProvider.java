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
		translations.add(ModConfigScreen.TITLE_KEY, "Mob Invasion ! settings");
		translations.add(ModConfigScreen.REMOTE_TITLE_KEY, "Mob Invasion ! (singleplayer worlds only)");
		translations.add("config.mob-invasion.format.value", "%s");
		translations.add("config.mob-invasion.format.percent", "%s %%");
		translations.add(ModConfigScreen.PREFIX + "natural_portals_enabled", "Natural portals");
		translations.add(ModConfigScreen.PREFIX + "natural_portals_enabled" + ModConfigScreen.TOOLTIP_SUFFIX, "Portals can open at night");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_chance_per_night", "Chance per night");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_chance_per_night" + ModConfigScreen.TOOLTIP_SUFFIX, "One roll per night for the whole world");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_first_day", "First day");
		translations.add(ModConfigScreen.PREFIX + "natural_portal_first_day" + ModConfigScreen.TOOLTIP_SUFFIX, "No portal before the night of this day");
		translations.add(ModConfigScreen.PREFIX + "cave_portals_enabled", "Cave portals");
		translations.add(ModConfigScreen.PREFIX + "cave_portals_enabled" + ModConfigScreen.TOOLTIP_SUFFIX, "Portals can open near underground players");
		translations.add(ModConfigScreen.PREFIX + "cave_portal_ratio", "Cave share");
		translations.add(ModConfigScreen.PREFIX + "cave_portal_ratio" + ModConfigScreen.TOOLTIP_SUFFIX, "Used when players are both underground and on the surface");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_enabled", "Progress bar");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_enabled" + ModConfigScreen.TOOLTIP_SUFFIX, "Shows a portal progress bar to nearby players");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_radius", "Bar distance");
		translations.add(ModConfigScreen.PREFIX + "portal_boss_bar_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "In blocks");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_target_range", "Mob target range");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_target_range" + ModConfigScreen.TOOLTIP_SUFFIX, "Distance at which portal mobs hunt you at night, in blocks");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_despawn_delay_seconds", "Despawn delay");
		translations.add(ModConfigScreen.PREFIX + "portal_mob_despawn_delay_seconds" + ModConfigScreen.TOOLTIP_SUFFIX, "Seconds without a target before husks vanish after dawn");
		translations.add(ModConfigScreen.PREFIX + "portal_shard_drop_chance", "Shard drop chance");
		translations.add(ModConfigScreen.PREFIX + "portal_shard_drop_chance" + ModConfigScreen.TOOLTIP_SUFFIX, "Chance that a portal mob killed by a player drops a Portal Shard");
		translations.add(ModItems.INVOCATION_AMULET, "Invocation Amulet");
		translations.add(InvocationAmuletItem.TOOLTIP_KEY, "Use on flat ground at night to open a ritual portal");
		translations.add(RitualActivation.Result.WRONG_DIMENSION.translationKey(), "The amulet only works in the Overworld");
		translations.add(RitualActivation.Result.PEACEFUL.translationKey(), "The amulet stays silent in Peaceful difficulty");
		translations.add(RitualActivation.Result.NOT_NIGHT.translationKey(), "The amulet only awakens at night");
		translations.add(RitualActivation.Result.BAD_SURFACE.translationKey(), "Use the amulet on top of a solid block");
		translations.add(RitualActivation.Result.ALREADY_ACTIVE.translationKey(), "Your previous invasion is not over yet");
		translations.add(RitualActivation.Result.NO_SPACE.translationKey(), "The ritual needs flat, clear ground");
		translations.add(ModConfigScreen.PREFIX + "ritual_mob_glow_delay_seconds", "Glow delay");
		translations.add(ModConfigScreen.PREFIX + "ritual_mob_glow_delay_seconds" + ModConfigScreen.TOOLTIP_SUFFIX, "Seconds without a kill before ritual mobs glow");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_emeralds", "Beacon price: emeralds");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_emeralds" + ModConfigScreen.TOOLTIP_SUFFIX, "Wandering Trader price for a Dimensional Beacon");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_shards", "Beacon price: shards");
		translations.add(ModConfigScreen.PREFIX + "beacon_trade_shards" + ModConfigScreen.TOOLTIP_SUFFIX, "Shards asked by the Wandering Trader");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_cooldown_seconds", "Recall: damage delay");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_cooldown_seconds" + ModConfigScreen.TOOLTIP_SUFFIX, "Seconds after taking damage during which recall is refused");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_radius", "Recall: enemy radius");
		translations.add(ModConfigScreen.PREFIX + "recall_combat_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "A mob targeting you within this distance blocks recall");
		translations.add(ModEffects.DIMENSIONAL_INSTABILITY.value(), "Dimensional Instability");
		translations.add(TeleportCheck.Result.UNSTABLE.translationKey(), "Dimensional instability prevents any teleportation");
		translations.add(TeleportCheck.Result.RECENT_DAMAGE.translationKey(), "You were hurt too recently");
		translations.add(TeleportCheck.Result.TARGETED.translationKey(), "A hostile creature is hunting you");
		translations.add(ModItems.RECALL_STONE, "Recall Stone");
		translations.add(RecallStoneItem.TOOLTIP_KEY, "Single use: return to your spawn point, out of combat");
		translations.add(Recall.MISSING_SPAWN_KEY, "Your bed or anchor is missing or obstructed: back to the world spawn");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_radius", "Beacon: interference range");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "Beacons react to a portal within this distance");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_open_radius", "Beacon: opening range");
		translations.add(ModConfigScreen.PREFIX + "beacon_interference_open_radius" + ModConfigScreen.TOOLTIP_SUFFIX, "Beacons open up when a portal is closer than this");
		translations.add(ModConfigScreen.PREFIX + "compass_max_range", "Compass: maximum range");
		translations.add(ModConfigScreen.PREFIX + "compass_max_range" + ModConfigScreen.TOOLTIP_SUFFIX, "Distance in blocks beyond which the compass ignores portals (0 = unlimited)");
		translations.add(ModConfigScreen.PREFIX + "instability_milk_divisor", "Milk: instability divisor");
		translations.add(ModConfigScreen.PREFIX + "instability_milk_divisor" + ModConfigScreen.TOOLTIP_SUFFIX, "Drinking milk divides the remaining dimensional instability by this value (1 = no effect)");
		translations.add(ModItems.DIMENSIONAL_COMPASS, "Dimensional Compass");
		translations.add(DimensionalCompassItem.TOOLTIP_KEY, "Sneak + use to change target");
		translations.add(CompassMode.INVASION.translationKey(), "Target: invasion portals");
		translations.add(CompassMode.TWIN.translationKey(), "Target: twin portals");
		translations.add(ModEntities.ZOMBIE_LORD, "Zombie Lord");
		translations.add(BossBond.REWARD_KEY, "Victory! The reward chest appeared at %s %s %s");
		translations.add(BossBond.VANISH_KEY, "%s vanishes with the dawn");
		translations.add("message.mob-invasion.invasion.boss", "Boss summoned on %s portal(s)");
	}
}
