package net.melvunx.mobinvasion.portal.wave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.util.dynamic.Codecs;

/**
 * Un mob possible dans une vague.
 *
 * @param entity type du mob
 * @param weight poids dans le tirage (plus il est grand, plus le mob est fréquent)
 * @param baby   force la version bébé (zombies et leurs variantes uniquement)
 */
public record MobPoolEntry(EntityType<?> entity, int weight, boolean baby) {
	public static final Codec<MobPoolEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Registries.ENTITY_TYPE.getCodec().fieldOf("entity").forGetter(MobPoolEntry::entity),
			Codecs.POSITIVE_INT.fieldOf("weight").forGetter(MobPoolEntry::weight),
			Codec.BOOL.optionalFieldOf("baby", false).forGetter(MobPoolEntry::baby)
	).apply(instance, MobPoolEntry::new));
}
