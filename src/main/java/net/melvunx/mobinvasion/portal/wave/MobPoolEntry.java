package net.melvunx.mobinvasion.portal.wave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.dynamic.Codecs;

import java.util.Optional;

/**
 * Un mob possible dans une vague.
 *
 * @param entity type du mob
 * @param weight poids dans le tirage (plus il est grand, plus le mob est fréquent)
 * @param baby   force la version bébé (zombies et leurs variantes uniquement)
 * @param despawnsAfterDawn pour les mobs qui ne brûlent pas : disparaît de jour s'il ne vise plus de joueur
 * @param max    nombre maximal de tirages de cette entrée par vague (0 = sans limite)
 * @param charged creeper chargé
 * @param mainhand objet tenu en main principale
 */
public record MobPoolEntry(EntityType<?> entity, int weight, boolean baby, boolean despawnsAfterDawn,
						   int max, boolean charged, Optional<Item> mainhand) {
	public static final Codec<MobPoolEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Registries.ENTITY_TYPE.getCodec().fieldOf("entity").forGetter(MobPoolEntry::entity),
			Codecs.POSITIVE_INT.fieldOf("weight").forGetter(MobPoolEntry::weight),
			Codec.BOOL.optionalFieldOf("baby", false).forGetter(MobPoolEntry::baby),
			Codec.BOOL.optionalFieldOf("despawns_after_dawn", false).forGetter(MobPoolEntry::despawnsAfterDawn),
			Codecs.NONNEGATIVE_INT.optionalFieldOf("max", 0).forGetter(MobPoolEntry::max),
			Codec.BOOL.optionalFieldOf("charged", false).forGetter(MobPoolEntry::charged),
			Registries.ITEM.getCodec().optionalFieldOf("mainhand").forGetter(MobPoolEntry::mainhand)
	).apply(instance, MobPoolEntry::new));

	/** Un mob sans particularité (le boss, par exemple). */
	public static MobPoolEntry of(EntityType<?> entity) {
		return new MobPoolEntry(entity, 1, false, false, 0, false, Optional.empty());
	}
}
