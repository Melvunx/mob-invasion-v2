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
		double portalShardDropChance,
		int beaconTradeEmeralds,
		int beaconTradeShards,
		int recallCombatCooldownSeconds,
		int recallCombatRadius,
		boolean cavePortalsEnabled,
		double cavePortalRatio,
		boolean twinPortalsEnabled,
		double twinPortalChancePerDay,
		int deathPortalTimeLimitMinutes,
		int stabilizerRadius,
		int stabilizerFuelIntervalMinutes,
		int compassMaxRange,
		boolean portalCreeperBlockDamage,
		boolean portalMobBreakBlocks,
		List<String> portalMobBreakableBlocks,
		boolean tornadoParticlesEnabled,
		boolean bonusHitEnabled,
		boolean bonusHitOnPlayers
) {
	public static final String FILE_NAME = MobInvasion.MOD_ID + ".json";

	/** Portée maximale de la boussole : 0 = illimitée. */
	public static final int MAX_COMPASS_RANGE = 100_000;


	/** Taille d'une pile : un échange ne peut pas demander plus. */
	public static final int MAX_TRADE_COUNT = 64;

	/** Blocs creusables par défaut : ni minerais précieux, ni obsidienne, ni blocs à inventaire. « # » = étiquette. */
	public static final List<String> DEFAULT_BREAKABLE_BLOCKS = List.of(
			"#minecraft:dirt", "#minecraft:sand", "#minecraft:base_stone_overworld", "#minecraft:planks",
			"#minecraft:logs", "#minecraft:leaves", "#minecraft:wool",
			"minecraft:gravel", "minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:clay",
			"minecraft:glass", "minecraft:glass_pane", "minecraft:sandstone", "minecraft:netherrack");

	public static final ModConfig DEFAULT = new ModConfig(
			true, 0.4, 3, true, 0.05, false, 0.1, 32, 4, 10, 32, true, 0.3, true, 0.05, 10, 64, 10, 1000,
			false, false, DEFAULT_BREAKABLE_BLOCKS, true, true, false);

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
		return new ModConfig(
				readBoolean(json, "natural_portals_enabled", d.naturalPortalsEnabled),
				readChance(json, "natural_portal_chance_per_night", d.naturalPortalChancePerNight),
				readInt(json, "natural_portal_first_day", d.naturalPortalFirstDay, 1, Integer.MAX_VALUE),
				readBoolean(json, "natural_boss_enabled", d.naturalBossEnabled),
				readChance(json, "natural_boss_chance", d.naturalBossChance),
				readBoolean(json, "portal_boss_bar_enabled", d.portalBossBarEnabled),
				readChance(json, "portal_shard_drop_chance", d.portalShardDropChance),
				readInt(json, "beacon_trade_emeralds", d.beaconTradeEmeralds, 1, MAX_TRADE_COUNT),
				readInt(json, "beacon_trade_shards", d.beaconTradeShards, 1, MAX_TRADE_COUNT),
				readInt(json, "recall_combat_cooldown_seconds", d.recallCombatCooldownSeconds, 0, Integer.MAX_VALUE / 20),
				readInt(json, "recall_combat_radius", d.recallCombatRadius, 0, 128),
				readBoolean(json, "cave_portals_enabled", d.cavePortalsEnabled),
				readChance(json, "cave_portal_ratio", d.cavePortalRatio),
				readBoolean(json, "twin_portals_enabled", d.twinPortalsEnabled),
				readChance(json, "twin_portal_chance_per_day", d.twinPortalChancePerDay),
				readInt(json, "death_portal_time_limit_minutes", d.deathPortalTimeLimitMinutes, 1, Integer.MAX_VALUE),
				readInt(json, "stabilizer_radius", d.stabilizerRadius, 1, Integer.MAX_VALUE),
				readInt(json, "stabilizer_fuel_interval_minutes", d.stabilizerFuelIntervalMinutes, 1, Integer.MAX_VALUE),
				readInt(json, "compass_max_range", d.compassMaxRange, 0, MAX_COMPASS_RANGE),
				readBoolean(json, "portal_creeper_block_damage", d.portalCreeperBlockDamage),
				readBoolean(json, "portal_mob_break_blocks", d.portalMobBreakBlocks),
				readStrings(json, "portal_mob_breakable_blocks", d.portalMobBreakableBlocks),
				readBoolean(json, "tornado_particles_enabled", d.tornadoParticlesEnabled),
				readBoolean(json, "bonus_hit_enabled", d.bonusHitEnabled),
				readBoolean(json, "bonus_hit_on_players", d.bonusHitOnPlayers));
	}

	public JsonObject toJson() {
		JsonObject json = new JsonObject();
		json.addProperty("natural_portals_enabled", naturalPortalsEnabled);
		json.addProperty("natural_portal_chance_per_night", naturalPortalChancePerNight);
		json.addProperty("natural_portal_first_day", naturalPortalFirstDay);
		json.addProperty("natural_boss_enabled", naturalBossEnabled);
		json.addProperty("natural_boss_chance", naturalBossChance);
		json.addProperty("portal_boss_bar_enabled", portalBossBarEnabled);
		json.addProperty("portal_shard_drop_chance", portalShardDropChance);
		json.addProperty("beacon_trade_emeralds", beaconTradeEmeralds);
		json.addProperty("beacon_trade_shards", beaconTradeShards);
		json.addProperty("recall_combat_cooldown_seconds", recallCombatCooldownSeconds);
		json.addProperty("recall_combat_radius", recallCombatRadius);
		json.addProperty("cave_portals_enabled", cavePortalsEnabled);
		json.addProperty("cave_portal_ratio", cavePortalRatio);
		json.addProperty("twin_portals_enabled", twinPortalsEnabled);
		json.addProperty("twin_portal_chance_per_day", twinPortalChancePerDay);
		json.addProperty("death_portal_time_limit_minutes", deathPortalTimeLimitMinutes);
		json.addProperty("stabilizer_radius", stabilizerRadius);
		json.addProperty("stabilizer_fuel_interval_minutes", stabilizerFuelIntervalMinutes);
		json.addProperty("compass_max_range", compassMaxRange);
		json.addProperty("portal_creeper_block_damage", portalCreeperBlockDamage);
		json.addProperty("portal_mob_break_blocks", portalMobBreakBlocks);
		JsonArray breakable = new JsonArray();
		portalMobBreakableBlocks.forEach(breakable::add);
		json.add("portal_mob_breakable_blocks", breakable);
		json.addProperty("tornado_particles_enabled", tornadoParticlesEnabled);
		json.addProperty("bonus_hit_enabled", bonusHitEnabled);
		json.addProperty("bonus_hit_on_players", bonusHitOnPlayers);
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
