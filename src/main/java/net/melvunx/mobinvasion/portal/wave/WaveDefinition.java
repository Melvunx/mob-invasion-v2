package net.melvunx.mobinvasion.portal.wave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

import java.util.List;

/** Une vague : nombre de mobs et tirage pondéré de leur type. */
public record WaveDefinition(int minMobs, int maxMobs, List<MobPoolEntry> pool) {
	public static final Codec<WaveDefinition> CODEC = RecordCodecBuilder.<WaveDefinition>create(instance -> instance.group(
			Codecs.POSITIVE_INT.fieldOf("min_mobs").forGetter(WaveDefinition::minMobs),
			Codecs.POSITIVE_INT.fieldOf("max_mobs").forGetter(WaveDefinition::maxMobs),
			Codecs.nonEmptyList(MobPoolEntry.CODEC.listOf()).fieldOf("pool").forGetter(WaveDefinition::pool)
	).apply(instance, WaveDefinition::new))
			.validate(wave -> wave.minMobs <= wave.maxMobs
					? DataResult.success(wave)
					: DataResult.error(() -> "min_mobs dépasse max_mobs"));

	public int rollSize(Random random) {
		return MathHelper.nextInt(random, minMobs, maxMobs);
	}

	public MobPoolEntry pick(Random random) {
		int roll = random.nextInt(pool.stream().mapToInt(MobPoolEntry::weight).sum());
		for (MobPoolEntry entry : pool) {
			roll -= entry.weight();
			if (roll < 0) {
				return entry;
			}
		}
		return pool.getLast();
	}
}
