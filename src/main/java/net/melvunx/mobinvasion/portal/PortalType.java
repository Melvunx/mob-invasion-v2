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

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Définition d'un portail, lue dans {@code data/<namespace>/portal_type/<nom>.json}. */
public record PortalType(List<WaveDefinition> waves, int spawnIntervalTicks, int pauseBetweenWavesTicks,
						 int ritualPauseBetweenWavesTicks,
						 int groundWidth, int groundDepth,
						 boolean canSpawnInCaves, Map<PortalAction, List<AnimationVariant>> animations,
						 Optional<Map<PortalAction, List<AnimationVariant>>> ritualAnimations,
						 CompassIcon compass, Optional<EntityType<?>> boss, Optional<Identifier> rewardLootTable) {
	private static final Codec<Map<PortalAction, List<AnimationVariant>>> ANIMATIONS_CODEC =
			Codec.unboundedMap(StringIdentifiable.createCodec(PortalAction::values),
							Codecs.nonEmptyList(AnimationVariant.CODEC.listOf()))
					.validate(map -> map.size() == PortalAction.values().length
							? DataResult.success(map)
							: DataResult.error(() -> "animations : il faut open, close, emit, wave_start et boss_emerge"));

	public static final Codec<PortalType> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codecs.nonEmptyList(WaveDefinition.CODEC.listOf()).fieldOf("waves").forGetter(PortalType::waves),
			Codecs.POSITIVE_INT.fieldOf("spawn_interval_ticks").forGetter(PortalType::spawnIntervalTicks),
			Codecs.NONNEGATIVE_INT.fieldOf("pause_between_waves_ticks").forGetter(PortalType::pauseBetweenWavesTicks),
			// Rituel : pause plus courte, le joueur vient de finir la vague et attend la suite
			Codecs.NONNEGATIVE_INT.optionalFieldOf("ritual_pause_between_waves_ticks", 30)
					.forGetter(PortalType::ritualPauseBetweenWavesTicks),
			// Emprise au sol qui doit être plate, en blocs (nombres impairs : le portail est centré)
			Codecs.POSITIVE_INT.optionalFieldOf("ground_width", 5).forGetter(PortalType::groundWidth),
			Codecs.POSITIVE_INT.optionalFieldOf("ground_depth", 3).forGetter(PortalType::groundDepth),
			Codec.BOOL.optionalFieldOf("can_spawn_in_caves", true).forGetter(PortalType::canSpawnInCaves),
			ANIMATIONS_CODEC.fieldOf("animations").forGetter(PortalType::animations),
			// Variantes de l'autel rituel (asset commun ritual_altar) ; absent : un rituel garde le modèle du type
			ANIMATIONS_CODEC.optionalFieldOf("ritual_animations").forGetter(PortalType::ritualAnimations),
			CompassIcon.CODEC.optionalFieldOf("compass", CompassIcon.UNKNOWN).forGetter(PortalType::compass),
			Registries.ENTITY_TYPE.getCodec().optionalFieldOf("boss").forGetter(PortalType::boss),
			Identifier.CODEC.optionalFieldOf("reward_loot_table").forGetter(PortalType::rewardLootTable)
	).apply(instance, PortalType::new));

	public List<AnimationVariant> variants(PortalAction action) {
		return animations.get(action);
	}

	/** Variantes de l'autel rituel si {@code ritual}, sinon celles du type. Retombe sur le type si l'autel n'en déclare pas. */
	public List<AnimationVariant> variants(PortalAction action, boolean ritual) {
		return ritual ? ritualAnimations.orElse(animations).get(action) : animations.get(action);
	}

	/** Toutes les animations ponctuelles à déclarer côté client pour la vue choisie. */
	public Map<PortalAction, List<AnimationVariant>> animations(boolean ritual) {
		return ritual ? ritualAnimations.orElse(animations) : animations;
	}
}
