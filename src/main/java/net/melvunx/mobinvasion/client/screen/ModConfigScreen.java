package net.melvunx.mobinvasion.client.screen;

import com.google.gson.JsonObject;
import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.nio.file.Path;
import java.util.List;

/**
 * Écran de réglages, construit avec les widgets vanilla (aucune dépendance : réutilisable sur NeoForge).
 * Seules les options qui ont déjà un effet en jeu sont affichées ; les autres restent dans le fichier.
 */
public class ModConfigScreen extends GameOptionsScreen {
	public static final String TITLE_KEY = "config.mob-invasion.title";
	public static final String REMOTE_TITLE_KEY = "config.mob-invasion.title_remote";
	public static final String PREFIX = "config.mob-invasion.";
	public static final String TOOLTIP_SUFFIX = ".tooltip";

	private final Path configDir;
	/** Copie modifiée par les widgets, écrite à la fermeture de l'écran. */
	private final JsonObject draft;
	private boolean changed;

	public ModConfigScreen(Screen parent, Path configDir) {
		super(parent, MinecraftClient.getInstance().options, title());
		this.configDir = configDir;
		ModConfig.load(configDir);
		this.draft = ModConfig.get().toJson();
	}

	/** Sur un serveur distant, seul le fichier du serveur compte : on le signale dans le titre. */
	private static Text title() {
		MinecraftClient client = MinecraftClient.getInstance();
		boolean remote = client.world != null && !client.isIntegratedServerRunning();
		return Text.translatable(remote ? REMOTE_TITLE_KEY : TITLE_KEY);
	}

	@Override
	protected void addOptions() {
		// Une liste ne tient pas dans un curseur : elle a son propre écran
		String blocks = "portal_mob_breakable_blocks";
		body.addAll(List.of(ButtonWidget.builder(Text.translatable(PREFIX + blocks),
						button -> client.setScreen(new BreakableBlocksScreen(this, draft, () -> changed = true)))
				.tooltip(Tooltip.of(Text.translatable(PREFIX + blocks + TOOLTIP_SUFFIX)))
				.width(310)
				.build()));
		body.addAll(new SimpleOption<?>[]{
				toggle("natural_portals_enabled"),
				percent("natural_portal_chance_per_night"),
				slider("natural_portal_first_day", 1, 30),
				toggle("cave_portals_enabled"),
				percent("cave_portal_ratio"),
				toggle("portal_creeper_block_damage"),
				toggle("portal_mob_break_blocks"),
				toggle("portal_boss_bar_enabled"),
				slider("portal_boss_bar_radius", 16, 128),
				slider("portal_mob_target_range", ModConfig.MIN_TARGET_RANGE, ModConfig.MAX_TARGET_RANGE),
				slider("portal_mob_despawn_delay_seconds", 5, 300),
				percent("portal_shard_drop_chance"),
				slider("ritual_mob_glow_delay_seconds", 5, 300),
				slider("beacon_trade_emeralds", 1, ModConfig.MAX_TRADE_COUNT),
				slider("beacon_trade_shards", 1, ModConfig.MAX_TRADE_COUNT),
				slider("recall_combat_cooldown_seconds", 0, 60),
				slider("recall_combat_radius", 0, 128),
				slider("beacon_interference_radius", 1, 64),
				slider("beacon_interference_open_radius", 0, 64),
				slider("compass_max_range", 0, 5000),
				slider("stabilizer_radius", 1, 256),
				slider("stabilizer_fuel_interval_minutes", 1, 60),
				slider("instability_milk_divisor", 1, 10),
				slider("bound_recall_open_seconds", 1, 60),
				slider("bound_recall_persistence_step_seconds", 0, 30),
				slider("bound_recall_cooldown_seconds", 0, 300),
				slider("bound_recall_efficiency_step_seconds", 0, 30),
				slider("bound_recall_fuel_capacity", 1, 128),
				slider("bound_recall_capacity_step", 0, 64),
				slider("nether_igniter_cooldown_seconds", 0, 300),
				slider("nether_igniter_efficiency_step_seconds", 0, 30),
				slider("nether_igniter_close_delay_seconds", 1, 60),
				slider("nether_igniter_unused_seconds", 5, 300),
				slider("death_portal_instability_minutes", 1, 60),
				slider("death_portal_urgent_seconds", 5, 600),
				slider("death_portal_open_seconds", 5, 300),
				slider("diver_suck_min_distance", 2, 16),
				slider("diver_suck_max_distance", 4, 20),
				slider("diver_suck_cooldown_seconds", 1, 60),
				slider("diver_suck_ticks", 10, 200),
				percent("diver_suck_pull"),
				percent("diver_panic_health"),
				percent("diver_panic_damage"),
				slider("diver_panic_attack_ticks", 10, 20),
				percent("diver_helmet_pull_resistance"),
				quarters("drill_damage", 20),
				slider("drill_hit_interval_ticks", 2, 20),
				slider("drill_max_targets", 1, 10),
				percent("drill_slowdown"),
				percent("drill_knockback"),
				quarters("drill_piercing_step", 5),
				percent("drill_servos_step"),
				quarters("drill_range_reduction", 3),
				slider("drill_cone_angle", 1, 90),
				slider("drill_draw_ticks", 0, 40),
				slider("drill_holster_ticks", 1, 20),
				slider("gatekeeper_door_health", 1, 200),
				quarters("gatekeeper_bash_knockback", 3),
				quarters("gatekeeper_run_speed_bonus", 2),
				percent("gatekeeper_knockback_resistance"),
				slider("door_shield_bash_damage", 0, 20),
				quarters("door_shield_bash_knockback", 3),
				slider("door_shield_bash_cooldown_seconds", 0, 60),
				slider("door_shield_bash_wear", 0, 20),
				percent("door_shield_block_slowdown"),
				quarters("shield_knockback_step", 2),
				quarters("stun_mob_seconds", 10),
				quarters("stun_player_seconds", 10),
				quarters("stun_mob_damage_multiplier", 4),
				quarters("stun_player_damage_multiplier", 4),
				slider("stun_immunity_seconds", 0, 60),
				percent("shield_stun_chance"),
				percent("stunning_chance_step"),
				percent("gatekeeper_stun_chance_easy"),
				percent("gatekeeper_stun_chance_normal"),
				percent("gatekeeper_stun_chance_hard"),
				slider("stun_blur_radius", 0, ModConfig.MAX_BLUR_RADIUS),
				quarters("stunning_mob_seconds_step", 5),
				quarters("stunning_player_seconds_step", 5),
				quarters("sap_slow_seconds", 10),
				slider("sap_slow_amplifier", 0, ModConfig.MAX_SAP_AMPLIFIER),
				quarters("deep_sap_seconds_step", 5),
				quarters("sap_dig_speed_bonus", 4),
				quarters("lunge_distance", ModConfig.MAX_LUNGE_DISTANCE),
				slider("lunge_cooldown_seconds", 0, 60),
				quarters("lunge_knockback", 3),
				quarters("lunge_knockback_step", 2),
				percent("lunge_damage_step"),
				quarters("whirl_radius", 8),
				slider("whirl_cooldown_seconds", 0, 120),
				quarters("whirl_damage_multiplier", 4),
				quarters("whirl_knockback", 3),
				slider("whirl_wear", 0, 20),
				quarters("tornado_radius", 12),
				quarters("tornado_knockback", 4),
				slider("whirl_base_turns", 1, 10),
				quarters("tornado_orbit_radius", 8),
				quarters("tornado_pull_speed", 4),
				toggle("tornado_particles_enabled"),
				quarters("rib_damage", 20),
				slider("rib_range", 2, 48),
				slider("rib_range_step", 0, 16),
				slider("rib_spread", 2, 45),
				slider("rib_spread_step", 0, 20),
				percent("rib_damage_step"),
				percent("rib_stun_chance"),
				quarters("rib_cooldown_seconds", 10),
				slider("rib_wear", 0, 20),
				quarters("rib_draw_seconds", 5),
				percent("rib_min_power"),
				quarters("rib_falloff_start", 24),
				percent("rib_falloff_min"),
				quarters("rib_speed_bone", 5),
				hundredths("rib_gravity_bone", 20),
				quarters("rib_speed_scrap", 5),
				hundredths("rib_gravity_scrap", 20),
				quarters("rib_speed_coil", 5),
				hundredths("rib_gravity_coil", 20),
				slider("rib_stuck_max", 0, 20),
				quarters("rib_stuck_block_seconds", 240),
				quarters("rib_stuck_player_seconds", 240),
				slider("rib_scrap_pierce", 0, 10),
				quarters("rib_mark_seconds", 240),
				slider("rib_mark_max", 0, 20),
				quarters("rib_focus_step", 80),
				hundredths("rib_focus_draw_step", 100),
				quarters("rib_trail_step", 24),
				percent("shovel_stun_chance_wood"),
				percent("shovel_stun_chance_stone"),
				percent("shovel_stun_chance_iron"),
				percent("shovel_stun_chance_gold"),
				percent("shovel_stun_chance_diamond"),
				percent("shovel_stun_chance_netherite"),
				quarters("shovel_stun_seconds_wood", 10),
				quarters("shovel_stun_seconds_stone", 10),
				quarters("shovel_stun_seconds_iron", 10),
				quarters("shovel_stun_seconds_gold", 10),
				quarters("shovel_stun_seconds_diamond", 10),
				quarters("shovel_stun_seconds_netherite", 10),
				percent("shovel_stun_player_factor"),
				toggle("bonus_hit_enabled"),
				toggle("bonus_hit_on_players"),
				quarters("bonus_hit_min_camera_distance", 8),
				quarters("stun_helmet_seconds_iron", 8),
				quarters("stun_helmet_seconds_gold", 8),
				quarters("stun_helmet_seconds_diamond", 8),
				quarters("stun_helmet_seconds_netherite", 8),
				percent("stun_helmet_chance_iron"),
				percent("stun_helmet_chance_diamond"),
				percent("stun_helmet_chance_netherite"),
				toggle("stun_helmet_netherite_no_bonus"),
				quarters("cool_head_speed_seconds", 16),
				quarters("cool_head_speed_seconds_step", 8)
		});
	}

	@Override
	public void removed() {
		super.removed();
		if (changed) {
			changed = false;
			ModConfig.save(configDir, ModConfig.fromJson(draft));
		}
	}

	private SimpleOption<Boolean> toggle(String key) {
		return SimpleOption.ofBoolean(PREFIX + key, tooltip(key), draft.get(key).getAsBoolean(), value -> {
			draft.addProperty(key, value);
			changed = true;
		});
	}

	private SimpleOption<Integer> slider(String key, int min, int max) {
		return intOption(key, "value", min, max, draft.get(key).getAsInt(), value -> value);
	}

	/** Une probabilité entre 0 et 1, réglée en pourcentage. */
	private SimpleOption<Integer> percent(String key) {
		return intOption(key, "percent", 0, 100, (int) Math.round(draft.get(key).getAsDouble() * 100), value -> value / 100.0);
	}

	/** Un petit nombre décimal, réglé et affiché en centièmes (0 à {@code max} centièmes). */
	private SimpleOption<Integer> hundredths(String key, int max) {
		return intOption(key, "value", 0, max, (int) Math.round(draft.get(key).getAsDouble() * 100), value -> value / 100.0);
	}

	/** Un nombre décimal entre 0 et {@code max}, réglé par quarts. */
	private SimpleOption<Integer> quarters(String key, int max) {
		return new SimpleOption<>(PREFIX + key, tooltip(key),
				(label, value) -> GameOptions.getGenericValueText(label, Text.translatable(PREFIX + "format.value", value / 4.0)),
				new SimpleOption.ValidatingIntSliderCallbacks(0, max * 4),
				MathHelper.clamp((int) Math.round(draft.get(key).getAsDouble() * 4), 0, max * 4),
				value -> {
					draft.addProperty(key, value / 4.0);
					changed = true;
				});
	}

	private SimpleOption<Integer> intOption(String key, String format, int min, int max, int current,
											java.util.function.IntFunction<Number> toJson) {
		return new SimpleOption<>(PREFIX + key, tooltip(key),
				(label, value) -> GameOptions.getGenericValueText(label, Text.translatable(PREFIX + "format." + format, value)),
				new SimpleOption.ValidatingIntSliderCallbacks(min, max),
				// Une valeur du fichier hors du curseur n'est écrasée que si le joueur y touche
				MathHelper.clamp(current, min, max),
				value -> {
					draft.addProperty(key, toJson.apply(value));
					changed = true;
				});
	}

	private static <T> SimpleOption.TooltipFactory<T> tooltip(String key) {
		return SimpleOption.constantTooltip(Text.translatable(PREFIX + key + TOOLTIP_SUFFIX));
	}
}
