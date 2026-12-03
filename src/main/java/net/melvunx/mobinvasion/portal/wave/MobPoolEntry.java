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
 * @param despawnsAfterDawn pour les mobs qui ne brûlent pas : disparaît de jour s'il ne vise plus de joueur
 */
public record MobPoolEntry(EntityType<?> entity, int weight, boolean baby, boolean despawnsAfterDawn) {
	public static final Codec<MobPoolEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Registries.ENTITY_TYPE.getCodec().fieldOf("entity").forGetter(MobPoolEntry::entity),
			Codecs.POSITIVE_INT.fieldOf("weight").forGetter(MobPoolEntry::weight),
			Codec.BOOL.optionalFieldOf("baby", false).forGetter(MobPoolEntry::baby),
			Codec.BOOL.optionalFieldOf("despawns_after_dawn", false).forGetter(MobPoolEntry::despawnsAfterDawn)
	).apply(instance, MobPoolEntry::new));
}
