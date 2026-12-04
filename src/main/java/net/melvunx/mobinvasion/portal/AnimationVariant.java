package net.melvunx.mobinvasion.portal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.Codecs;

import java.util.List;

/**
 * Une variante d'animation, décrite dans le JSON du portail car le serveur ne lit pas les fichiers d'animation.
 *
 * @param name     suffixe de l'animation ({@code emit_a} pour {@code animation.<asset>.emit_a})
 * @param duration durée en ticks
 * @param keyTicks moments clés, en ticks depuis le début (ex. instant où le mob doit apparaître)
 */
public record AnimationVariant(String name, int duration, List<Integer> keyTicks) {
	public static final Codec<AnimationVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.fieldOf("name").forGetter(AnimationVariant::name),
			Codecs.POSITIVE_INT.fieldOf("duration").forGetter(AnimationVariant::duration),
			Codecs.NONNEGATIVE_INT.listOf().optionalFieldOf("key_ticks", List.of()).forGetter(AnimationVariant::keyTicks)
	).apply(instance, AnimationVariant::new));
}
