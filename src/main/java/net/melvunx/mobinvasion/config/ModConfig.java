package net.melvunx.mobinvasion.config;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.melvunx.mobinvasion.MobInvasion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoublePredicate;

/**
 * Réglages du mod, lus dans {@code config/mob-invasion.json}.
 * Cette classe n'utilise que Java et Gson : elle ira telle quelle dans le module commun d'Architectury.
 */
public record ModConfig(
		boolean naturalPortalsEnabled,
		double naturalPortalChancePerNight,
		int naturalPortalFirstDay,
		boolean naturalBossEnabled,
		double naturalBossChance,
		boolean portalBossBarEnabled,
		int portalBossBarRadius,
		int portalMobTargetRange,
		int portalMobDespawnDelaySeconds,
		double portalShardDropChance,
		int ritualMobGlowDelaySeconds,
		int beaconTradeEmeralds,
		int beaconTradeShards,
		int recallCombatCooldownSeconds,
		int recallCombatRadius,
		int beaconInterferenceRadius,
		int beaconInterferenceOpenRadius,
		boolean cavePortalsEnabled,
		double cavePortalRatio,
		boolean twinPortalsEnabled,
		double twinPortalChancePerDay,
		int twinPortalMinDistance,
		int twinPortalMaxDistance,
		int twinPortalMaxActivePairs,
		int deathPortalTimeLimitMinutes,
		int stabilizerRadius,
		int stabilizerFuelIntervalMinutes,
		int compassMaxRange,
		int instabilityMilkDivisor,
		int boundRecallOpenSeconds,
		int boundRecallPersistenceStepSeconds,
		int boundRecallCooldownSeconds,
		int boundRecallEfficiencyStepSeconds,
		int boundRecallFuelCapacity,
		int boundRecallCapacityStep,
		boolean portalCreeperBlockDamage,
		int netherIgniterCooldownSeconds,
		int netherIgniterEfficiencyStepSeconds,
		int netherIgniterCloseDelaySeconds,
		int netherIgniterUnusedSeconds,
		int deathPortalInstabilityMinutes,
		int deathPortalUrgentSeconds,
		int deathPortalOpenSeconds,
		boolean portalMobBreakBlocks,
		List<String> portalMobBreakableBlocks,
		int diverSuckMinDistance,
		int diverSuckMaxDistance,
		int diverSuckCooldownSeconds,
		int diverSuckTicks,
		double diverSuckPull,
		double diverPanicHealth,
		double diverPanicDamage,
		int diverPanicAttackTicks,
		double diverHelmetPullResistance,
		double drillDamage,
		int drillHitIntervalTicks,
		int drillMaxTargets,
		double drillSlowdown,
		double drillKnockback,
		double drillPiercingStep,
		double drillServosStep,
		double drillRangeReduction,
		int drillConeAngle,
		int drillDrawTicks,
		int drillHolsterTicks,
		int gatekeeperDoorHealth,
		double gatekeeperBashKnockback,
		double gatekeeperRunSpeedBonus,
		double gatekeeperKnockbackResistance,
		double doorShieldBashDamage,
		double doorShieldBashKnockback,
		double doorShieldBashCooldownSeconds,
		int doorShieldBashWear,
		double doorShieldBlockSlowdown,
		double shieldKnockbackStep,
		double stunMobSeconds,
		double stunPlayerSeconds,
		double stunMobDamageMultiplier,
		double stunPlayerDamageMultiplier,
		double stunImmunitySeconds,
		double shieldStunChance,
		double stunningChanceStep,
		double gatekeeperStunChanceEasy,
		double gatekeeperStunChanceNormal,
		double gatekeeperStunChanceHard,
		int stunBlurRadius,
		double stunningMobSecondsStep,
		double stunningPlayerSecondsStep,
		double sapSlowSeconds,
		int sapSlowAmplifier,
		double deepSapSecondsStep,
		double sapDigSpeedBonus,
		double lungeDistance,
		double lungeCooldownSeconds,
		double lungeKnockback,
		double lungeKnockbackStep,
		double lungeDamageStep,
		double whirlRadius,
		double whirlCooldownSeconds,
		double whirlDamageMultiplier,
		double whirlKnockback,
		int whirlWear,
		double tornadoRadius,
		double tornadoKnockback,
		int whirlBaseTurns,
		double tornadoOrbitRadius,
		double tornadoPullSpeed,
		boolean tornadoParticlesEnabled,
		double ribDamage,
		double ribRange,
		double ribRangeStep,
		double ribSpread,
		double ribSpreadStep,
		double ribDamageStep,
		double ribStunChance,
		double ribCooldownSeconds,
		int ribWear,
		double ribDrawSeconds,
		double ribMinPower,
		double ribFalloffStart,
		double ribFalloffMin,
		double ribSpeedBone,
		double ribGravityBone,
		double ribSpeedScrap,
		double ribGravityScrap,
		double ribSpeedCoil,
		double ribGravityCoil,
		RibShards rib,
		double shovelStunChanceWood,
		double shovelStunChanceStone,
		double shovelStunChanceIron,
		double shovelStunChanceGold,
		double shovelStunChanceDiamond,
		double shovelStunChanceNetherite,
		double shovelStunSecondsWood,
		double shovelStunSecondsStone,
		double shovelStunSecondsIron,
		double shovelStunSecondsGold,
		double shovelStunSecondsDiamond,
		double shovelStunSecondsNetherite,
		double shovelStunPlayerFactor,
		boolean bonusHitEnabled,
		boolean bonusHitOnPlayers,
		double bonusHitMinCameraDistance,
		double stunHelmetSecondsIron,
		double stunHelmetSecondsGold,
		double stunHelmetSecondsDiamond,
		double stunHelmetSecondsNetherite,
		double stunHelmetChanceIron,
		double stunHelmetChanceDiamond,
		double stunHelmetChanceNetherite,
		boolean stunHelmetNetheriteNoBonus,
		double coolHeadSpeedSeconds,
		double coolHeadSpeedSecondsStep
) {
	/**
	 * Réglages des éclats du Lance-côtes, groupés à part : Java limite le constructeur d'un record à 255 places de
	 * paramètres (un {@code double} en prend deux). Les clés du fichier restent à plat.
	 */
	public record RibShards(int stuckMax, double stuckBlockSeconds, double stuckPlayerSeconds, int scrapPierce,
			double markSeconds, int markMax, double focusStep, double focusDrawStep, double trailStep) {
	}

	public static final String FILE_NAME = MobInvasion.MOD_ID + ".json";
	/** Plafond dur de la distance entre deux portails jumeaux, non réglable. */
	public static final int TWIN_PORTAL_DISTANCE_CAP = 2000;

	/** Portée maximale de la boussole : 0 = illimitée. */
	public static final int MAX_COMPASS_RANGE = 100_000;
	/** Diviseur maximal de l'instabilité par le lait : au-delà, l'effet disparaît de toute façon. */
	public static final int MAX_MILK_DIVISOR = 100;

	/** Plafond des durées du rappel lié et de l'Allumeur : 10 minutes. */
	public static final int MAX_BOUND_RECALL_SECONDS = 600;
	/** Plafond de l'instabilité après le Portail de point de mort : 1 heure. */
	public static final int MAX_INSTABILITY_MINUTES = 60;
	/** Plafond de la capacité en fragments du rappel lié (une pile de fragments en fait 64). */
	public static final int MAX_BOUND_RECALL_FUEL = 1024;

	public static final int MIN_TARGET_RANGE = 16;
	public static final int MAX_TARGET_RANGE = 128;
	/** Taille d'une pile : un échange ne peut pas demander plus. */
	public static final int MAX_TRADE_COUNT = 64;
	/** Rayon maximal du flou de l'étourdissement (les menus vanilla montent à 10). */
	public static final int MAX_BLUR_RADIUS = 20;
	/** Lenteur maximale de la Sape : le niveau V ferait presque arrêter la cible. */
	/** Plafond de la distance de la Fente : au-delà, l'élan traverserait trop de chunks en trois ticks. */
	public static final int MAX_LUNGE_DISTANCE = 10;
	public static final int MAX_SAP_AMPLIFIER = 4;

	/** Blocs creusables par défaut : ni minerais précieux, ni obsidienne, ni blocs à inventaire. « # » = étiquette. */
	public static final List<String> DEFAULT_BREAKABLE_BLOCKS = List.of(
			"#minecraft:dirt", "#minecraft:sand", "#minecraft:base_stone_overworld", "#minecraft:planks",
			"#minecraft:logs", "#minecraft:leaves", "#minecraft:wool",
			"minecraft:gravel", "minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:clay",
			"minecraft:glass", "minecraft:glass_pane", "minecraft:sandstone", "minecraft:netherrack");

	public static final ModConfig DEFAULT = new ModConfig(
			true, 0.4, 3, true, 0.05, false, 48, 64, 30, 0.1, 30, 32, 4, 10, 32, 10, 4, true, 0.3,
			true, 0.05, 500, 1000, 2,
			10, 64, 10,
			1000, 3,
			5, 5, 45, 5,
			16, 8,
			false, 60, 10, 15, 60,
			10, 120, 60,
			false, DEFAULT_BREAKABLE_BLOCKS,
			4, 10, 8, 50, 0.6, 0.5, 0.75, 12, 0.5,
			1, 5, 3, 0.5, 0.1, 0.25, 0.1, 0.5, 20, 12, 5,
			30, 1.0, 0.5,
			0.33, 2.0, 0.6, 3.0, 2, 0.25, 0.4,
			2.0, 1.5, 1.5, 1.25, 5.0, 0.08, 0.06, 0.1, 0.15, 0.2, 7, 0.5, 0.25,
			1.5, 0, 0.5, 0.3,
			5.0, 8.0, 0.8, 0.4, 0.2,
			3.0, 10.0, 0.75, 1.0, 3, 5.0, 1.6, 2, 2.5, 0.3, true,
			3.5, 12.0, 4.0, 14.0, 6.0, 0.15, 0.35, 0.6, 1, 0.75, 0.3,
			6.0, 0.4, 3.0, 0.05, 3.0, 0.05, 3.0, 0.05,
			new RibShards(6, 10.0, 30.0, 3, 5.0, 3, 4.5, 0.2, 1.5),
			0.03, 0.06, 0.08, 0.12, 0.10, 0.12, 1.0, 1.25, 1.5, 1.75, 1.75, 2.0, 0.75, true, false, 1.5,
			0.25, 0.5, 0.33, 0.5, 0.95, 0.85, 0.7, true, 3.0, 1.5);

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	// volatile : l'écran de réglages (thread client) modifie ce que lit le serveur intégré
	private static volatile ModConfig current = DEFAULT;

	public static ModConfig get() {
		return current;
	}

	/** Applique de nouveaux réglages et les écrit dans le fichier. */
	public static void save(Path configDir, ModConfig config) {
		current = config;
		try {
			write(configDir, config.toJson());
		} catch (IOException e) {
			MobInvasion.LOGGER.warn("Impossible d'écrire la config dans {}", configDir, e);
		}
	}

	private static void write(Path configDir, JsonObject json) throws IOException {
		Files.createDirectories(configDir);
		Files.writeString(configDir.resolve(FILE_NAME), GSON.toJson(json), StandardCharsets.UTF_8);
	}

	/**
	 * Charge le fichier de config, ou le crée avec les valeurs par défaut s'il manque. Les options absentes d'un fichier
	 * existant (ajoutées par une mise à jour) y sont écrites avec leur valeur par défaut.
	 */
	public static void load(Path configDir) {
		Path file = configDir.resolve(FILE_NAME);
		current = DEFAULT;
		try {
			if (Files.notExists(file)) {
				write(configDir, DEFAULT.toJson());
				return;
			}
			String content = Files.readString(file, StandardCharsets.UTF_8);
			JsonObject json = JsonParser.parseString(content).getAsJsonObject();
			List<String> added = addMissing(json);
			current = fromJson(json);
			if (!added.isEmpty()) {
				write(configDir, json);
				MobInvasion.LOGGER.info("Config : options ajoutées à {} avec leur valeur par défaut : {}", file, added);
			}
		} catch (IOException | JsonParseException | IllegalStateException e) {
			// Fichier illisible : on ne l'écrase pas, pour que le joueur puisse corriger sa faute
			MobInvasion.LOGGER.warn("Config illisible ({}), valeurs par défaut utilisées", file, e);
		}
	}

	/**
	 * Ajoute les clés manquantes, et elles seules : une valeur invalide reste telle quelle dans le fichier, pour que le
	 * joueur puisse corriger sa faute.
	 */
	private static List<String> addMissing(JsonObject json) {
		List<String> added = new ArrayList<>();
		for (var entry : DEFAULT.toJson().entrySet()) {
			if (!json.has(entry.getKey())) {
				json.add(entry.getKey(), entry.getValue());
				added.add(entry.getKey());
			}
		}
		return added;
	}

	public static ModConfig fromJson(JsonObject json) {
		ModConfig d = DEFAULT;
		int minDistance = readInt(json, "twin_portal_min_distance", d.twinPortalMinDistance, 1, TWIN_PORTAL_DISTANCE_CAP);
		int maxDistance = readInt(json, "twin_portal_max_distance", d.twinPortalMaxDistance, 1, TWIN_PORTAL_DISTANCE_CAP);
		if (minDistance > maxDistance) {
			MobInvasion.LOGGER.warn("Config : twin_portal_min_distance ({}) dépasse twin_portal_max_distance ({}), valeurs par défaut utilisées",
					minDistance, maxDistance);
			minDistance = d.twinPortalMinDistance;
			maxDistance = d.twinPortalMaxDistance;
		}

		return new ModConfig(
				readBoolean(json, "natural_portals_enabled", d.naturalPortalsEnabled),
				readChance(json, "natural_portal_chance_per_night", d.naturalPortalChancePerNight),
				readInt(json, "natural_portal_first_day", d.naturalPortalFirstDay, 1, Integer.MAX_VALUE),
				readBoolean(json, "natural_boss_enabled", d.naturalBossEnabled),
				readChance(json, "natural_boss_chance", d.naturalBossChance),
				readBoolean(json, "portal_boss_bar_enabled", d.portalBossBarEnabled),
				readInt(json, "portal_boss_bar_radius", d.portalBossBarRadius, 1, Integer.MAX_VALUE),
				readInt(json, "portal_mob_target_range", d.portalMobTargetRange, MIN_TARGET_RANGE, MAX_TARGET_RANGE),
				readInt(json, "portal_mob_despawn_delay_seconds", d.portalMobDespawnDelaySeconds, 1, Integer.MAX_VALUE),
				readChance(json, "portal_shard_drop_chance", d.portalShardDropChance),
				readInt(json, "ritual_mob_glow_delay_seconds", d.ritualMobGlowDelaySeconds, 1, Integer.MAX_VALUE / 20),
				readInt(json, "beacon_trade_emeralds", d.beaconTradeEmeralds, 1, MAX_TRADE_COUNT),
				readInt(json, "beacon_trade_shards", d.beaconTradeShards, 1, MAX_TRADE_COUNT),
				readInt(json, "recall_combat_cooldown_seconds", d.recallCombatCooldownSeconds, 0, Integer.MAX_VALUE / 20),
				readInt(json, "recall_combat_radius", d.recallCombatRadius, 0, 128),
				readInt(json, "beacon_interference_radius", d.beaconInterferenceRadius, 1, 64),
				readInt(json, "beacon_interference_open_radius", d.beaconInterferenceOpenRadius, 0, 64),
				readBoolean(json, "cave_portals_enabled", d.cavePortalsEnabled),
				readChance(json, "cave_portal_ratio", d.cavePortalRatio),
				readBoolean(json, "twin_portals_enabled", d.twinPortalsEnabled),
				readChance(json, "twin_portal_chance_per_day", d.twinPortalChancePerDay),
				minDistance,
				maxDistance,
				readInt(json, "twin_portal_max_active_pairs", d.twinPortalMaxActivePairs, 0, Integer.MAX_VALUE),
				readInt(json, "death_portal_time_limit_minutes", d.deathPortalTimeLimitMinutes, 1, Integer.MAX_VALUE),
				readInt(json, "stabilizer_radius", d.stabilizerRadius, 1, Integer.MAX_VALUE),
				readInt(json, "stabilizer_fuel_interval_minutes", d.stabilizerFuelIntervalMinutes, 1, Integer.MAX_VALUE),
				readInt(json, "compass_max_range", d.compassMaxRange, 0, MAX_COMPASS_RANGE),
				readInt(json, "instability_milk_divisor", d.instabilityMilkDivisor, 1, MAX_MILK_DIVISOR),
				readInt(json, "bound_recall_open_seconds", d.boundRecallOpenSeconds, 1, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "bound_recall_persistence_step_seconds", d.boundRecallPersistenceStepSeconds, 0, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "bound_recall_cooldown_seconds", d.boundRecallCooldownSeconds, 0, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "bound_recall_efficiency_step_seconds", d.boundRecallEfficiencyStepSeconds, 0, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "bound_recall_fuel_capacity", d.boundRecallFuelCapacity, 1, MAX_BOUND_RECALL_FUEL),
				readInt(json, "bound_recall_capacity_step", d.boundRecallCapacityStep, 0, MAX_BOUND_RECALL_FUEL),
				readBoolean(json, "portal_creeper_block_damage", d.portalCreeperBlockDamage),
				readInt(json, "nether_igniter_cooldown_seconds", d.netherIgniterCooldownSeconds, 0, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "nether_igniter_efficiency_step_seconds", d.netherIgniterEfficiencyStepSeconds, 0, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "nether_igniter_close_delay_seconds", d.netherIgniterCloseDelaySeconds, 1, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "nether_igniter_unused_seconds", d.netherIgniterUnusedSeconds, 1, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "death_portal_instability_minutes", d.deathPortalInstabilityMinutes, 1, MAX_INSTABILITY_MINUTES),
				readInt(json, "death_portal_urgent_seconds", d.deathPortalUrgentSeconds, 1, MAX_BOUND_RECALL_SECONDS),
				readInt(json, "death_portal_open_seconds", d.deathPortalOpenSeconds, 1, MAX_BOUND_RECALL_SECONDS),
				readBoolean(json, "portal_mob_break_blocks", d.portalMobBreakBlocks),
				readStrings(json, "portal_mob_breakable_blocks", d.portalMobBreakableBlocks),
				readInt(json, "diver_suck_min_distance", d.diverSuckMinDistance, 2, 16),
				readInt(json, "diver_suck_max_distance", d.diverSuckMaxDistance, 4, 20),
				readInt(json, "diver_suck_cooldown_seconds", d.diverSuckCooldownSeconds, 1, 60),
				readInt(json, "diver_suck_ticks", d.diverSuckTicks, 10, 200),
				readChance(json, "diver_suck_pull", d.diverSuckPull),
				readChance(json, "diver_panic_health", d.diverPanicHealth),
				readChance(json, "diver_panic_damage", d.diverPanicDamage),
				readInt(json, "diver_panic_attack_ticks", d.diverPanicAttackTicks, 10, 20),
				readChance(json, "diver_helmet_pull_resistance", d.diverHelmetPullResistance),
				readNumber(json, "drill_damage", d.drillDamage, value -> value >= 0 && value <= 20),
				readInt(json, "drill_hit_interval_ticks", d.drillHitIntervalTicks, 2, 20),
				readInt(json, "drill_max_targets", d.drillMaxTargets, 1, 10),
				readChance(json, "drill_slowdown", d.drillSlowdown),
				readChance(json, "drill_knockback", d.drillKnockback),
				readNumber(json, "drill_piercing_step", d.drillPiercingStep, value -> value >= 0 && value <= 5),
				readChance(json, "drill_servos_step", d.drillServosStep),
				readNumber(json, "drill_range_reduction", d.drillRangeReduction, value -> value >= 0 && value <= 3),
				readInt(json, "drill_cone_angle", d.drillConeAngle, 1, 90),
				readInt(json, "drill_draw_ticks", d.drillDrawTicks, 0, 40),
				readInt(json, "drill_holster_ticks", d.drillHolsterTicks, 1, 20),
				readInt(json, "gatekeeper_door_health", d.gatekeeperDoorHealth, 1, 200),
				readNumber(json, "gatekeeper_bash_knockback", d.gatekeeperBashKnockback, value -> value >= 0 && value <= 3),
				readNumber(json, "gatekeeper_run_speed_bonus", d.gatekeeperRunSpeedBonus, value -> value >= 0 && value <= 2),
				readChance(json, "gatekeeper_knockback_resistance", d.gatekeeperKnockbackResistance),
				readNumber(json, "door_shield_bash_damage", d.doorShieldBashDamage, value -> value >= 0 && value <= 20),
				readNumber(json, "door_shield_bash_knockback", d.doorShieldBashKnockback, value -> value >= 0 && value <= 3),
				readNumber(json, "door_shield_bash_cooldown_seconds", d.doorShieldBashCooldownSeconds, value -> value >= 0 && value <= 60),
				readInt(json, "door_shield_bash_wear", d.doorShieldBashWear, 0, 20),
				readChance(json, "door_shield_block_slowdown", d.doorShieldBlockSlowdown),
				readNumber(json, "shield_knockback_step", d.shieldKnockbackStep, value -> value >= 0 && value <= 2),
				readNumber(json, "stun_mob_seconds", d.stunMobSeconds, value -> value >= 0 && value <= 10),
				readNumber(json, "stun_player_seconds", d.stunPlayerSeconds, value -> value >= 0 && value <= 10),
				readNumber(json, "stun_mob_damage_multiplier", d.stunMobDamageMultiplier, value -> value >= 1 && value <= 4),
				readNumber(json, "stun_player_damage_multiplier", d.stunPlayerDamageMultiplier, value -> value >= 1 && value <= 4),
				readNumber(json, "stun_immunity_seconds", d.stunImmunitySeconds, value -> value >= 0 && value <= 60),
				readChance(json, "shield_stun_chance", d.shieldStunChance),
				readChance(json, "stunning_chance_step", d.stunningChanceStep),
				readChance(json, "gatekeeper_stun_chance_easy", d.gatekeeperStunChanceEasy),
				readChance(json, "gatekeeper_stun_chance_normal", d.gatekeeperStunChanceNormal),
				readChance(json, "gatekeeper_stun_chance_hard", d.gatekeeperStunChanceHard),
				readInt(json, "stun_blur_radius", d.stunBlurRadius, 0, MAX_BLUR_RADIUS),
				readNumber(json, "stunning_mob_seconds_step", d.stunningMobSecondsStep, value -> value >= 0 && value <= 5),
				readNumber(json, "stunning_player_seconds_step", d.stunningPlayerSecondsStep, value -> value >= 0 && value <= 5),
				readNumber(json, "sap_slow_seconds", d.sapSlowSeconds, value -> value >= 0 && value <= 10),
				readInt(json, "sap_slow_amplifier", d.sapSlowAmplifier, 0, MAX_SAP_AMPLIFIER),
				readNumber(json, "deep_sap_seconds_step", d.deepSapSecondsStep, value -> value >= 0 && value <= 5),
				readNumber(json, "sap_dig_speed_bonus", d.sapDigSpeedBonus, value -> value >= 0 && value <= 4),
				readNumber(json, "lunge_distance", d.lungeDistance, value -> value >= 1 && value <= MAX_LUNGE_DISTANCE),
				readNumber(json, "lunge_cooldown_seconds", d.lungeCooldownSeconds, value -> value >= 0 && value <= 60),
				readNumber(json, "lunge_knockback", d.lungeKnockback, value -> value >= 0 && value <= 3),
				readNumber(json, "lunge_knockback_step", d.lungeKnockbackStep, value -> value >= 0 && value <= 2),
				readNumber(json, "lunge_damage_step", d.lungeDamageStep, value -> value >= 0 && value <= 2),
				readNumber(json, "whirl_radius", d.whirlRadius, value -> value >= 1 && value <= 8),
				readNumber(json, "whirl_cooldown_seconds", d.whirlCooldownSeconds, value -> value >= 0 && value <= 120),
				readNumber(json, "whirl_damage_multiplier", d.whirlDamageMultiplier, value -> value >= 0 && value <= 4),
				readNumber(json, "whirl_knockback", d.whirlKnockback, value -> value >= 0 && value <= 3),
				readInt(json, "whirl_wear", d.whirlWear, 0, 20),
				readNumber(json, "tornado_radius", d.tornadoRadius, value -> value >= 1 && value <= 12),
				readNumber(json, "tornado_knockback", d.tornadoKnockback, value -> value >= 0 && value <= 4),
				readInt(json, "whirl_base_turns", d.whirlBaseTurns, 1, 10),
				readNumber(json, "tornado_orbit_radius", d.tornadoOrbitRadius, value -> value >= 1 && value <= 8),
				readNumber(json, "tornado_pull_speed", d.tornadoPullSpeed, value -> value >= 0 && value <= 1),
				readBoolean(json, "tornado_particles_enabled", d.tornadoParticlesEnabled),
				readNumber(json, "rib_damage", d.ribDamage, value -> value >= 0 && value <= 20),
				readNumber(json, "rib_range", d.ribRange, value -> value >= 2 && value <= 48),
				readNumber(json, "rib_range_step", d.ribRangeStep, value -> value >= 0 && value <= 16),
				readNumber(json, "rib_spread", d.ribSpread, value -> value >= 2 && value <= 45),
				readNumber(json, "rib_spread_step", d.ribSpreadStep, value -> value >= 0 && value <= 20),
				readNumber(json, "rib_damage_step", d.ribDamageStep, value -> value >= 0 && value <= 0.4),
				readChance(json, "rib_stun_chance", d.ribStunChance),
				readNumber(json, "rib_cooldown_seconds", d.ribCooldownSeconds, value -> value >= 0 && value <= 10),
				readInt(json, "rib_wear", d.ribWear, 0, 20),
				readNumber(json, "rib_draw_seconds", d.ribDrawSeconds, value -> value >= 0.25 && value <= 5),
				readChance(json, "rib_min_power", d.ribMinPower),
				readNumber(json, "rib_falloff_start", d.ribFalloffStart, value -> value >= 0 && value <= 48),
				readChance(json, "rib_falloff_min", d.ribFalloffMin),
				readNumber(json, "rib_speed_bone", d.ribSpeedBone, value -> value >= 0.25 && value <= 5),
				readNumber(json, "rib_gravity_bone", d.ribGravityBone, value -> value >= 0 && value <= 0.5),
				readNumber(json, "rib_speed_scrap", d.ribSpeedScrap, value -> value >= 0.25 && value <= 5),
				readNumber(json, "rib_gravity_scrap", d.ribGravityScrap, value -> value >= 0 && value <= 0.5),
				readNumber(json, "rib_speed_coil", d.ribSpeedCoil, value -> value >= 0.25 && value <= 5),
				readNumber(json, "rib_gravity_coil", d.ribGravityCoil, value -> value >= 0 && value <= 0.5),
				new RibShards(readInt(json, "rib_stuck_max", d.rib.stuckMax, 0, 20),
				readNumber(json, "rib_stuck_block_seconds", d.rib.stuckBlockSeconds, value -> value >= 0 && value <= 60),
				readNumber(json, "rib_stuck_player_seconds", d.rib.stuckPlayerSeconds, value -> value >= 0 && value <= 60),
				readInt(json, "rib_scrap_pierce", d.rib.scrapPierce, 0, 10),
				readNumber(json, "rib_mark_seconds", d.rib.markSeconds, value -> value >= 0 && value <= 60),
				readInt(json, "rib_mark_max", d.rib.markMax, 0, 20),
				readNumber(json, "rib_focus_step", d.rib.focusStep, value -> value >= 0 && value <= 20),
				readNumber(json, "rib_focus_draw_step", d.rib.focusDrawStep, value -> value >= 0 && value <= 2),
				readNumber(json, "rib_trail_step", d.rib.trailStep, value -> value >= 0 && value <= 6)),
				readChance(json, "shovel_stun_chance_wood", d.shovelStunChanceWood),
				readChance(json, "shovel_stun_chance_stone", d.shovelStunChanceStone),
				readChance(json, "shovel_stun_chance_iron", d.shovelStunChanceIron),
				readChance(json, "shovel_stun_chance_gold", d.shovelStunChanceGold),
				readChance(json, "shovel_stun_chance_diamond", d.shovelStunChanceDiamond),
				readChance(json, "shovel_stun_chance_netherite", d.shovelStunChanceNetherite),
				readNumber(json, "shovel_stun_seconds_wood", d.shovelStunSecondsWood, value -> value >= 0 && value <= 10),
				readNumber(json, "shovel_stun_seconds_stone", d.shovelStunSecondsStone, value -> value >= 0 && value <= 10),
				readNumber(json, "shovel_stun_seconds_iron", d.shovelStunSecondsIron, value -> value >= 0 && value <= 10),
				readNumber(json, "shovel_stun_seconds_gold", d.shovelStunSecondsGold, value -> value >= 0 && value <= 10),
				readNumber(json, "shovel_stun_seconds_diamond", d.shovelStunSecondsDiamond, value -> value >= 0 && value <= 10),
				readNumber(json, "shovel_stun_seconds_netherite", d.shovelStunSecondsNetherite, value -> value >= 0 && value <= 10),
				readNumber(json, "shovel_stun_player_factor", d.shovelStunPlayerFactor, value -> value >= 0 && value <= 1),
				readBoolean(json, "bonus_hit_enabled", d.bonusHitEnabled),
				readBoolean(json, "bonus_hit_on_players", d.bonusHitOnPlayers),
				readNumber(json, "bonus_hit_min_camera_distance", d.bonusHitMinCameraDistance, value -> value >= 0 && value <= 8),
				readNumber(json, "stun_helmet_seconds_iron", d.stunHelmetSecondsIron, value -> value >= 0 && value <= 2),
				readNumber(json, "stun_helmet_seconds_gold", d.stunHelmetSecondsGold, value -> value >= 0 && value <= 2),
				readNumber(json, "stun_helmet_seconds_diamond", d.stunHelmetSecondsDiamond, value -> value >= 0 && value <= 2),
				readNumber(json, "stun_helmet_seconds_netherite", d.stunHelmetSecondsNetherite, value -> value >= 0 && value <= 2),
				readNumber(json, "stun_helmet_chance_iron", d.stunHelmetChanceIron, value -> value >= 0 && value <= 1),
				readNumber(json, "stun_helmet_chance_diamond", d.stunHelmetChanceDiamond, value -> value >= 0 && value <= 1),
				readNumber(json, "stun_helmet_chance_netherite", d.stunHelmetChanceNetherite, value -> value >= 0 && value <= 1),
				readBoolean(json, "stun_helmet_netherite_no_bonus", d.stunHelmetNetheriteNoBonus),
				readNumber(json, "cool_head_speed_seconds", d.coolHeadSpeedSeconds, value -> value >= 0 && value <= 30),
				readNumber(json, "cool_head_speed_seconds_step", d.coolHeadSpeedSecondsStep, value -> value >= 0 && value <= 15));
	}

	public JsonObject toJson() {
		JsonObject json = new JsonObject();
		json.addProperty("natural_portals_enabled", naturalPortalsEnabled);
		json.addProperty("natural_portal_chance_per_night", naturalPortalChancePerNight);
		json.addProperty("natural_portal_first_day", naturalPortalFirstDay);
		json.addProperty("natural_boss_enabled", naturalBossEnabled);
		json.addProperty("natural_boss_chance", naturalBossChance);
		json.addProperty("portal_boss_bar_enabled", portalBossBarEnabled);
		json.addProperty("portal_boss_bar_radius", portalBossBarRadius);
		json.addProperty("portal_mob_target_range", portalMobTargetRange);
		json.addProperty("portal_mob_despawn_delay_seconds", portalMobDespawnDelaySeconds);
		json.addProperty("portal_shard_drop_chance", portalShardDropChance);
		json.addProperty("ritual_mob_glow_delay_seconds", ritualMobGlowDelaySeconds);
		json.addProperty("beacon_trade_emeralds", beaconTradeEmeralds);
		json.addProperty("beacon_trade_shards", beaconTradeShards);
		json.addProperty("recall_combat_cooldown_seconds", recallCombatCooldownSeconds);
		json.addProperty("recall_combat_radius", recallCombatRadius);
		json.addProperty("beacon_interference_radius", beaconInterferenceRadius);
		json.addProperty("beacon_interference_open_radius", beaconInterferenceOpenRadius);
		json.addProperty("cave_portals_enabled", cavePortalsEnabled);
		json.addProperty("cave_portal_ratio", cavePortalRatio);
		json.addProperty("twin_portals_enabled", twinPortalsEnabled);
		json.addProperty("twin_portal_chance_per_day", twinPortalChancePerDay);
		json.addProperty("twin_portal_min_distance", twinPortalMinDistance);
		json.addProperty("twin_portal_max_distance", twinPortalMaxDistance);
		json.addProperty("twin_portal_max_active_pairs", twinPortalMaxActivePairs);
		json.addProperty("death_portal_time_limit_minutes", deathPortalTimeLimitMinutes);
		json.addProperty("stabilizer_radius", stabilizerRadius);
		json.addProperty("stabilizer_fuel_interval_minutes", stabilizerFuelIntervalMinutes);
		json.addProperty("compass_max_range", compassMaxRange);
		json.addProperty("instability_milk_divisor", instabilityMilkDivisor);
		json.addProperty("bound_recall_open_seconds", boundRecallOpenSeconds);
		json.addProperty("bound_recall_persistence_step_seconds", boundRecallPersistenceStepSeconds);
		json.addProperty("bound_recall_cooldown_seconds", boundRecallCooldownSeconds);
		json.addProperty("bound_recall_efficiency_step_seconds", boundRecallEfficiencyStepSeconds);
		json.addProperty("bound_recall_fuel_capacity", boundRecallFuelCapacity);
		json.addProperty("bound_recall_capacity_step", boundRecallCapacityStep);
		json.addProperty("portal_creeper_block_damage", portalCreeperBlockDamage);
		json.addProperty("nether_igniter_cooldown_seconds", netherIgniterCooldownSeconds);
		json.addProperty("nether_igniter_efficiency_step_seconds", netherIgniterEfficiencyStepSeconds);
		json.addProperty("nether_igniter_close_delay_seconds", netherIgniterCloseDelaySeconds);
		json.addProperty("nether_igniter_unused_seconds", netherIgniterUnusedSeconds);
		json.addProperty("death_portal_instability_minutes", deathPortalInstabilityMinutes);
		json.addProperty("death_portal_urgent_seconds", deathPortalUrgentSeconds);
		json.addProperty("death_portal_open_seconds", deathPortalOpenSeconds);
		json.addProperty("portal_mob_break_blocks", portalMobBreakBlocks);
		JsonArray breakable = new JsonArray();
		portalMobBreakableBlocks.forEach(breakable::add);
		json.add("portal_mob_breakable_blocks", breakable);
		json.addProperty("diver_suck_min_distance", diverSuckMinDistance);
		json.addProperty("diver_suck_max_distance", diverSuckMaxDistance);
		json.addProperty("diver_suck_cooldown_seconds", diverSuckCooldownSeconds);
		json.addProperty("diver_suck_ticks", diverSuckTicks);
		json.addProperty("diver_suck_pull", diverSuckPull);
		json.addProperty("diver_panic_health", diverPanicHealth);
		json.addProperty("diver_panic_damage", diverPanicDamage);
		json.addProperty("diver_panic_attack_ticks", diverPanicAttackTicks);
		json.addProperty("diver_helmet_pull_resistance", diverHelmetPullResistance);
		json.addProperty("drill_damage", drillDamage);
		json.addProperty("drill_hit_interval_ticks", drillHitIntervalTicks);
		json.addProperty("drill_max_targets", drillMaxTargets);
		json.addProperty("drill_slowdown", drillSlowdown);
		json.addProperty("drill_knockback", drillKnockback);
		json.addProperty("drill_piercing_step", drillPiercingStep);
		json.addProperty("drill_servos_step", drillServosStep);
		json.addProperty("drill_range_reduction", drillRangeReduction);
		json.addProperty("drill_cone_angle", drillConeAngle);
		json.addProperty("drill_draw_ticks", drillDrawTicks);
		json.addProperty("drill_holster_ticks", drillHolsterTicks);
		json.addProperty("gatekeeper_door_health", gatekeeperDoorHealth);
		json.addProperty("gatekeeper_bash_knockback", gatekeeperBashKnockback);
		json.addProperty("gatekeeper_run_speed_bonus", gatekeeperRunSpeedBonus);
		json.addProperty("gatekeeper_knockback_resistance", gatekeeperKnockbackResistance);
		json.addProperty("door_shield_bash_damage", doorShieldBashDamage);
		json.addProperty("door_shield_bash_knockback", doorShieldBashKnockback);
		json.addProperty("door_shield_bash_cooldown_seconds", doorShieldBashCooldownSeconds);
		json.addProperty("door_shield_bash_wear", doorShieldBashWear);
		json.addProperty("door_shield_block_slowdown", doorShieldBlockSlowdown);
		json.addProperty("shield_knockback_step", shieldKnockbackStep);
		json.addProperty("stun_mob_seconds", stunMobSeconds);
		json.addProperty("stun_player_seconds", stunPlayerSeconds);
		json.addProperty("stun_mob_damage_multiplier", stunMobDamageMultiplier);
		json.addProperty("stun_player_damage_multiplier", stunPlayerDamageMultiplier);
		json.addProperty("stun_immunity_seconds", stunImmunitySeconds);
		json.addProperty("shield_stun_chance", shieldStunChance);
		json.addProperty("stunning_chance_step", stunningChanceStep);
		json.addProperty("gatekeeper_stun_chance_easy", gatekeeperStunChanceEasy);
		json.addProperty("gatekeeper_stun_chance_normal", gatekeeperStunChanceNormal);
		json.addProperty("gatekeeper_stun_chance_hard", gatekeeperStunChanceHard);
		json.addProperty("stun_blur_radius", stunBlurRadius);
		json.addProperty("stunning_mob_seconds_step", stunningMobSecondsStep);
		json.addProperty("stunning_player_seconds_step", stunningPlayerSecondsStep);
		json.addProperty("sap_slow_seconds", sapSlowSeconds);
		json.addProperty("sap_slow_amplifier", sapSlowAmplifier);
		json.addProperty("deep_sap_seconds_step", deepSapSecondsStep);
		json.addProperty("sap_dig_speed_bonus", sapDigSpeedBonus);
		json.addProperty("lunge_distance", lungeDistance);
		json.addProperty("lunge_cooldown_seconds", lungeCooldownSeconds);
		json.addProperty("lunge_knockback", lungeKnockback);
		json.addProperty("lunge_knockback_step", lungeKnockbackStep);
		json.addProperty("lunge_damage_step", lungeDamageStep);
		json.addProperty("whirl_radius", whirlRadius);
		json.addProperty("whirl_cooldown_seconds", whirlCooldownSeconds);
		json.addProperty("whirl_damage_multiplier", whirlDamageMultiplier);
		json.addProperty("whirl_knockback", whirlKnockback);
		json.addProperty("whirl_wear", whirlWear);
		json.addProperty("tornado_radius", tornadoRadius);
		json.addProperty("tornado_knockback", tornadoKnockback);
		json.addProperty("whirl_base_turns", whirlBaseTurns);
		json.addProperty("tornado_orbit_radius", tornadoOrbitRadius);
		json.addProperty("tornado_pull_speed", tornadoPullSpeed);
		json.addProperty("tornado_particles_enabled", tornadoParticlesEnabled);
		json.addProperty("rib_damage", ribDamage);
		json.addProperty("rib_range", ribRange);
		json.addProperty("rib_range_step", ribRangeStep);
		json.addProperty("rib_spread", ribSpread);
		json.addProperty("rib_spread_step", ribSpreadStep);
		json.addProperty("rib_damage_step", ribDamageStep);
		json.addProperty("rib_stun_chance", ribStunChance);
		json.addProperty("rib_cooldown_seconds", ribCooldownSeconds);
		json.addProperty("rib_wear", ribWear);
		json.addProperty("rib_draw_seconds", ribDrawSeconds);
		json.addProperty("rib_min_power", ribMinPower);
		json.addProperty("rib_falloff_start", ribFalloffStart);
		json.addProperty("rib_falloff_min", ribFalloffMin);
		json.addProperty("rib_speed_bone", ribSpeedBone);
		json.addProperty("rib_gravity_bone", ribGravityBone);
		json.addProperty("rib_speed_scrap", ribSpeedScrap);
		json.addProperty("rib_gravity_scrap", ribGravityScrap);
		json.addProperty("rib_speed_coil", ribSpeedCoil);
		json.addProperty("rib_gravity_coil", ribGravityCoil);
		json.addProperty("rib_stuck_max", rib.stuckMax);
		json.addProperty("rib_stuck_block_seconds", rib.stuckBlockSeconds);
		json.addProperty("rib_stuck_player_seconds", rib.stuckPlayerSeconds);
		json.addProperty("rib_scrap_pierce", rib.scrapPierce);
		json.addProperty("rib_mark_seconds", rib.markSeconds);
		json.addProperty("rib_mark_max", rib.markMax);
		json.addProperty("rib_focus_step", rib.focusStep);
		json.addProperty("rib_focus_draw_step", rib.focusDrawStep);
		json.addProperty("rib_trail_step", rib.trailStep);
		json.addProperty("shovel_stun_chance_wood", shovelStunChanceWood);
		json.addProperty("shovel_stun_chance_stone", shovelStunChanceStone);
		json.addProperty("shovel_stun_chance_iron", shovelStunChanceIron);
		json.addProperty("shovel_stun_chance_gold", shovelStunChanceGold);
		json.addProperty("shovel_stun_chance_diamond", shovelStunChanceDiamond);
		json.addProperty("shovel_stun_chance_netherite", shovelStunChanceNetherite);
		json.addProperty("shovel_stun_seconds_wood", shovelStunSecondsWood);
		json.addProperty("shovel_stun_seconds_stone", shovelStunSecondsStone);
		json.addProperty("shovel_stun_seconds_iron", shovelStunSecondsIron);
		json.addProperty("shovel_stun_seconds_gold", shovelStunSecondsGold);
		json.addProperty("shovel_stun_seconds_diamond", shovelStunSecondsDiamond);
		json.addProperty("shovel_stun_seconds_netherite", shovelStunSecondsNetherite);
		json.addProperty("shovel_stun_player_factor", shovelStunPlayerFactor);
		json.addProperty("bonus_hit_enabled", bonusHitEnabled);
		json.addProperty("bonus_hit_on_players", bonusHitOnPlayers);
		json.addProperty("bonus_hit_min_camera_distance", bonusHitMinCameraDistance);
		json.addProperty("stun_helmet_seconds_iron", stunHelmetSecondsIron);
		json.addProperty("stun_helmet_seconds_gold", stunHelmetSecondsGold);
		json.addProperty("stun_helmet_seconds_diamond", stunHelmetSecondsDiamond);
		json.addProperty("stun_helmet_seconds_netherite", stunHelmetSecondsNetherite);
		json.addProperty("stun_helmet_chance_iron", stunHelmetChanceIron);
		json.addProperty("stun_helmet_chance_diamond", stunHelmetChanceDiamond);
		json.addProperty("stun_helmet_chance_netherite", stunHelmetChanceNetherite);
		json.addProperty("stun_helmet_netherite_no_bonus", stunHelmetNetheriteNoBonus);
		json.addProperty("cool_head_speed_seconds", coolHeadSpeedSeconds);
		json.addProperty("cool_head_speed_seconds_step", coolHeadSpeedSecondsStep);
		return json;
	}

	private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
		JsonElement element = json.get(key);
		if (element instanceof JsonPrimitive value && value.isBoolean()) {
			return value.getAsBoolean();
		}
		warnInvalid(key, element, fallback);
		return fallback;
	}

	/** Liste de chaînes ; une liste vide est valide (rien à casser), un élément qui n'est pas du texte est ignoré. */
	private static List<String> readStrings(JsonObject json, String key, List<String> fallback) {
		JsonElement element = json.get(key);
		if (!(element instanceof JsonArray array)) {
			warnInvalid(key, element, fallback);
			return fallback;
		}
		List<String> values = new ArrayList<>();
		for (JsonElement item : array) {
			if (item instanceof JsonPrimitive value && value.isString()) {
				values.add(value.getAsString().trim());
			} else {
				MobInvasion.LOGGER.warn("Config : élément {} de \"{}\" ignoré (texte attendu)", item, key);
			}
		}
		return List.copyOf(values);
	}

	private static double readChance(JsonObject json, String key, double fallback) {
		return readNumber(json, key, fallback, value -> value >= 0 && value <= 1);
	}

	private static int readInt(JsonObject json, String key, int fallback, int min, int max) {
		return (int) readNumber(json, key, fallback, value -> value == Math.rint(value) && value >= min && value <= max);
	}

	private static double readNumber(JsonObject json, String key, double fallback, DoublePredicate isValid) {
		JsonElement element = json.get(key);
		if (element instanceof JsonPrimitive value && value.isNumber() && isValid.test(value.getAsDouble())) {
			return value.getAsDouble();
		}
		warnInvalid(key, element, fallback);
		return fallback;
	}

	private static void warnInvalid(String key, JsonElement element, Object fallback) {
		MobInvasion.LOGGER.warn("Config : valeur {} pour \"{}\", valeur par défaut utilisée : {}",
				element == null ? "absente" : "invalide (" + element + ")", key, fallback);
	}
}
