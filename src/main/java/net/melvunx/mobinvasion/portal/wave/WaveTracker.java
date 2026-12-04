package net.melvunx.mobinvasion.portal.wave;

import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Mobs encore en vie de la vague en cours d'un portail rituel. Un mob disparu du monde compte comme tué.
 * Si la vague traîne, les survivants brillent pour que le joueur les retrouve.
 */
class WaveTracker {
	private static final int CHECK_INTERVAL_TICKS = 5;
	private static final int TICKS_PER_SECOND = 20;
	/** Délai avant de considérer un mob introuvable comme mort : après un redémarrage, il peut charger après le portail. */
	private static final int MISSING_GRACE_TICKS = 100;
	private static final int GLOW_TICKS = 60;

	private static final String NBT_MOBS = "Mobs";
	private static final String NBT_ID = "Id";
	private static final String NBT_SINCE_KILL = "SinceKill";
	private static final String NBT_GLOWING = "Glowing";

	/** Mob suivi → ticks depuis lesquels il est introuvable. */
	private final Map<UUID, Integer> mobs = new HashMap<>();
	private int ticksSinceKill;
	private boolean glowing;
	private int checkIn;

	void add(UUID mob) {
		mobs.put(mob, 0);
	}

	int alive() {
		return mobs.size();
	}

	void reset() {
		mobs.clear();
		ticksSinceKill = 0;
		glowing = false;
	}

	/** @param allReleased vrai quand tous les mobs de la vague sont sortis : le délai avant brillance court alors */
	void tick(ServerWorld world, boolean allReleased) {
		if (!allReleased) {
			ticksSinceKill = 0;
		} else {
			ticksSinceKill++;
		}
		if (--checkIn > 0) {
			return;
		}
		checkIn = CHECK_INTERVAL_TICKS;

		for (Iterator<Map.Entry<UUID, Integer>> iterator = mobs.entrySet().iterator(); iterator.hasNext(); ) {
			Map.Entry<UUID, Integer> entry = iterator.next();
			Entity entity = world.getEntity(entry.getKey());
			if (entity != null && entity.isAlive()) {
				entry.setValue(0);
			} else if (entity != null || entry.getValue() >= MISSING_GRACE_TICKS) {
				iterator.remove();
				ticksSinceKill = 0;
			} else {
				entry.setValue(entry.getValue() + CHECK_INTERVAL_TICKS);
			}
		}

		glowing |= ticksSinceKill >= ModConfig.get().ritualMobGlowDelaySeconds() * TICKS_PER_SECOND;
		if (glowing) {
			for (UUID id : mobs.keySet()) {
				if (world.getEntity(id) instanceof LivingEntity mob) {
					mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, GLOW_TICKS, 0, false, false));
				}
			}
		}
	}

	NbtCompound writeNbt() {
		NbtCompound nbt = new NbtCompound();
		NbtList list = new NbtList();
		for (UUID id : mobs.keySet()) {
			NbtCompound entry = new NbtCompound();
			entry.putUuid(NBT_ID, id);
			list.add(entry);
		}
		nbt.put(NBT_MOBS, list);
		nbt.putInt(NBT_SINCE_KILL, ticksSinceKill);
		nbt.putBoolean(NBT_GLOWING, glowing);
		return nbt;
	}

	void readNbt(NbtCompound nbt) {
		reset();
		for (NbtElement element : nbt.getList(NBT_MOBS, NbtElement.COMPOUND_TYPE)) {
			add(((NbtCompound) element).getUuid(NBT_ID));
		}
		ticksSinceKill = nbt.getInt(NBT_SINCE_KILL);
		glowing = nbt.getBoolean(NBT_GLOWING);
		// Laisse le temps aux entités de se charger avant le premier contrôle
		checkIn = CHECK_INTERVAL_TICKS;
	}
}
