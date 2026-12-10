package net.melvunx.mobinvasion.portal.wave;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.List;

/**
 * Une vague : nombre de mobs, tirage pondéré de leur type et mobs garantis.
 * Les mobs tirés sont désignés par un indice (voir {@link #entry}), ce qui permet de sauvegarder la file.
 */
public record WaveDefinition(int minMobs, int maxMobs, List<MobPoolEntry> pool, List<GuaranteedMob> guaranteed) {
	public static final Codec<WaveDefinition> CODEC = RecordCodecBuilder.<WaveDefinition>create(instance -> instance.group(
			Codecs.POSITIVE_INT.fieldOf("min_mobs").forGetter(WaveDefinition::minMobs),
			Codecs.POSITIVE_INT.fieldOf("max_mobs").forGetter(WaveDefinition::maxMobs),
			Codecs.nonEmptyList(MobPoolEntry.CODEC.listOf()).fieldOf("pool").forGetter(WaveDefinition::pool),
			GuaranteedMob.CODEC.listOf().optionalFieldOf("guaranteed", List.of()).forGetter(WaveDefinition::guaranteed)
	).apply(instance, WaveDefinition::new))
			.validate(wave -> wave.minMobs <= wave.maxMobs
					? DataResult.success(wave)
					: DataResult.error(() -> "min_mobs dépasse max_mobs"));

	/** Composition d'une vague, dans l'ordre de sortie : le tirage, puis les mobs garantis. */
	public List<Integer> roll(Random random) {
		List<Integer> mobs = pick(random, MathHelper.nextInt(random, minMobs, maxMobs));
		for (int i = 0; i < guaranteed.size(); i++) {
			for (int copy = 0; copy < guaranteed.get(i).count(); copy++) {
				mobs.add(pool.size() + i);
			}
		}
		return mobs;
	}

	/** Tire {@code count} entrées du pool en respectant le plafond {@code max} de chacune. */
	public List<Integer> pick(Random random, int count) {
		List<Integer> mobs = new ArrayList<>();
		int[] used = new int[pool.size()];
		for (int mob = 0; mob < count; mob++) {
			int index = pickIndex(random, used);
			used[index]++;
			mobs.add(index);
		}
		return mobs;
	}

	private int pickIndex(Random random, int[] used) {
		int total = 0;
		for (int i = 0; i < pool.size(); i++) {
			if (available(i, used)) {
				total += pool.get(i).weight();
			}
		}
		// Toutes les entrées plafonnées : mieux vaut dépasser un plafond que bloquer la vague
		if (total == 0) {
			return random.nextInt(pool.size());
		}
		int roll = random.nextInt(total);
		for (int i = 0; i < pool.size(); i++) {
			if (available(i, used)) {
				roll -= pool.get(i).weight();
				if (roll < 0) {
					return i;
				}
			}
		}
		return pool.size() - 1;
	}

	private boolean available(int index, int[] used) {
		int max = pool.get(index).max();
		return max == 0 || used[index] < max;
	}

	/** Vrai si l'indice désigne encore un mob (les données ont pu changer pendant que le portail était sauvegardé). */
	public boolean has(int index) {
		return index >= 0 && index < pool.size() + guaranteed.size();
	}

	public MobPoolEntry entry(int index) {
		return index < pool.size() ? pool.get(index) : guaranteed.get(index - pool.size()).asEntry();
	}
}
