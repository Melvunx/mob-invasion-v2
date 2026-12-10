package net.melvunx.mobinvasion.portal.wave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.util.dynamic.Codecs;

import java.util.Optional;

/** Mob ajouté à une vague en plus du tirage, hors {@code min_mobs} / {@code max_mobs}. */
public record GuaranteedMob(EntityType<?> entity, int count, boolean despawnsAfterDawn) {
	public static final Codec<GuaranteedMob> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Registries.ENTITY_TYPE.getCodec().fieldOf("entity").forGetter(GuaranteedMob::entity),
			Codecs.POSITIVE_INT.fieldOf("count").forGetter(GuaranteedMob::count),
			Codec.BOOL.optionalFieldOf("despawns_after_dawn", false).forGetter(GuaranteedMob::despawnsAfterDawn)
	).apply(instance, GuaranteedMob::new));

	MobPoolEntry asEntry() {
		return new MobPoolEntry(entity, 1, false, despawnsAfterDawn, 0, false, Optional.empty());
	}
}
