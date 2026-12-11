package net.melvunx.mobinvasion.portal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.melvunx.mobinvasion.portal.wave.WaveDefinition;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.world.Difficulty;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Définition d'un portail, lue dans {@code data/<namespace>/portal_type/<nom>.json}.
 *
 * @param waves        vagues de repli, utilisées si la difficulté n'a pas les siennes
 * @param difficulties vagues par difficulté du monde
 * @param naturalWeight poids dans le tirage du portail naturel (0 = jamais naturel)
 * @param visualFallback TEMP : type dont on emprunte modèle et animations tant que le portail n'a pas les siens
 */
public record PortalType(List<WaveDefinition> waves, Map<Difficulty, List<WaveDefinition>> difficulties,
						 WaveMode waveMode, int spawnIntervalTicks, int pauseBetweenWavesTicks,
						 int ritualPauseBetweenWavesTicks,
						 int groundWidth, int groundDepth,
						 boolean canSpawnInCaves, Optional<Map<PortalAction, List<AnimationVariant>>> ownAnimations,
						 Optional<Map<PortalAction, List<AnimationVariant>>> ritualAnimations,
						 Optional<Identifier> visualFallback, int naturalWeight,
						 CompassIcon compass, Optional<EntityType<?>> boss, Optional<Identifier> rewardLootTable) {
	/** Difficultés qui ont des vagues. NIGHTMARE viendra du joueur, pas du monde. */
	public static final List<Difficulty> WAVE_DIFFICULTIES = List.of(Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD);

	/** Tranche moyenne, pour un type qui ne précise rien. */
	private static final int DEFAULT_NATURAL_WEIGHT = 15;

	private static final Codec<Map<PortalAction, List<AnimationVariant>>> ANIMATIONS_CODEC =
			Codec.unboundedMap(StringIdentifiable.createCodec(PortalAction::values),
							Codecs.nonEmptyList(AnimationVariant.CODEC.listOf()))
					.validate(map -> map.size() == PortalAction.values().length
							? DataResult.success(map)
							: DataResult.error(() -> "animations : il faut open, close, emit, wave_start et boss_emerge"));

	private static final Codec<List<WaveDefinition>> DIFFICULTY_CODEC =
			WaveDefinition.CODEC.listOf().fieldOf("waves").codec();

	public static final Codec<PortalType> CODEC = RecordCodecBuilder.<PortalType>create(instance -> instance.group(
			WaveDefinition.CODEC.listOf().optionalFieldOf("waves", List.of()).forGetter(PortalType::waves),
			Codec.unboundedMap(Difficulty.CODEC, DIFFICULTY_CODEC).optionalFieldOf("difficulties", Map.of())
					.forGetter(PortalType::difficulties),
			WaveMode.CODEC.optionalFieldOf("wave_mode", WaveMode.CONTINUOUS).forGetter(PortalType::waveMode),
			Codecs.POSITIVE_INT.fieldOf("spawn_interval_ticks").forGetter(PortalType::spawnIntervalTicks),
			Codecs.NONNEGATIVE_INT.fieldOf("pause_between_waves_ticks").forGetter(PortalType::pauseBetweenWavesTicks),
			// Rituel : pause plus courte, le joueur vient de finir la vague et attend la suite
			Codecs.NONNEGATIVE_INT.optionalFieldOf("ritual_pause_between_waves_ticks", 30)
					.forGetter(PortalType::ritualPauseBetweenWavesTicks),
			// Emprise au sol qui doit être plate, en blocs (nombres impairs : le portail est centré)
			Codecs.POSITIVE_INT.optionalFieldOf("ground_width", 5).forGetter(PortalType::groundWidth),
			Codecs.POSITIVE_INT.optionalFieldOf("ground_depth", 3).forGetter(PortalType::groundDepth),
			Codec.BOOL.optionalFieldOf("can_spawn_in_caves", true).forGetter(PortalType::canSpawnInCaves),
			ANIMATIONS_CODEC.optionalFieldOf("animations").forGetter(PortalType::ownAnimations),
			// Variantes de l'autel rituel (asset commun ritual_altar) ; absent : un rituel garde le modèle du type
			ANIMATIONS_CODEC.optionalFieldOf("ritual_animations").forGetter(PortalType::ritualAnimations),
			Identifier.CODEC.optionalFieldOf("visual_fallback").forGetter(PortalType::visualFallback),
			Codecs.NONNEGATIVE_INT.optionalFieldOf("natural_weight", DEFAULT_NATURAL_WEIGHT)
					.forGetter(PortalType::naturalWeight),
			CompassIcon.CODEC.optionalFieldOf("compass", CompassIcon.UNKNOWN).forGetter(PortalType::compass),
			Registries.ENTITY_TYPE.getCodec().optionalFieldOf("boss").forGetter(PortalType::boss),
			Identifier.CODEC.optionalFieldOf("reward_loot_table").forGetter(PortalType::rewardLootTable)
	).apply(instance, PortalType::new)).validate(PortalType::validate);

	private static DataResult<PortalType> validate(PortalType type) {
		if (type.ownAnimations.isEmpty() && type.visualFallback.isEmpty()) {
			return DataResult.error(() -> "il faut « animations » ou « visual_fallback »");
		}
		if (type.waves.isEmpty() && type.difficulties.values().stream().allMatch(List::isEmpty)) {
			return DataResult.error(() -> "aucune vague : il faut « waves » ou « difficulties »");
		}
		return DataResult.success(type);
	}

	/**
	 * Vagues à la difficulté donnée, ou le repli {@code waves}.
	 * TEMP : naturel et rituel partagent ces vagues, et leurs pools ne contiennent que des mobs vanilla.
	 */
	public List<WaveDefinition> waves(Difficulty difficulty) {
		List<WaveDefinition> forDifficulty = difficulties.getOrDefault(difficulty, List.of());
		return forDifficulty.isEmpty() ? waves : forDifficulty;
	}

	/** Animations de l'autel rituel si {@code ritual} et qu'il en déclare, sinon celles du type. */
	public Map<PortalAction, List<AnimationVariant>> animations(boolean ritual) {
		Optional<Map<PortalAction, List<AnimationVariant>>> altar = ritual ? ritualAnimations : Optional.empty();
		return altar.or(() -> ownAnimations).orElse(Map.of());
	}

	public List<AnimationVariant> variants(PortalAction action, boolean ritual) {
		return animations(ritual).getOrDefault(action, List.of());
	}
}
