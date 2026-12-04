package net.melvunx.mobinvasion.portal.wave;

import net.melvunx.mobinvasion.portal.AnimationVariant;
import net.melvunx.mobinvasion.portal.CloseReason;
import net.melvunx.mobinvasion.portal.PortalAction;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.PortalOrigin;
import net.melvunx.mobinvasion.portal.PortalPhase;
import net.melvunx.mobinvasion.portal.PortalType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;

import java.util.List;

/**
 * Déroulé des vagues d'un portail. Portail naturel (mode « invoqué ») : une vague est finie quand tous ses mobs
 * sont sortis. Portail rituel (mode « tuer tout ») : il faut en plus qu'ils soient tous morts.
 * Le portail se ferme à la fin de la dernière vague.
 * Le numéro de vague (à partir de 1, 0 = aucune) est porté par l'entité pour être synchronisé.
 */
public class WaveController {
	private static final int NO_MOB = -1;
	private static final int RETRY_TICKS = 20;

	private static final String NBT_MOBS_LEFT = "MobsLeft";
	private static final String NBT_WAVE_SIZE = "WaveSize";
	private static final String NBT_DELAY = "Delay";
	private static final String NBT_MOB_DELAY = "MobDelay";
	private static final String NBT_TRACKER = "Tracker";

	private final PortalEntity portal;
	/** Mobs vivants de la vague, suivis uniquement sur un portail rituel. */
	private final WaveTracker tracker = new WaveTracker();
	/** Mobs de la vague qui ne sont pas encore sortis. */
	private int mobsLeft;
	private int waveSize;
	/** Ticks avant la prochaine animation « emit » ou la prochaine vague. */
	private int delay;
	/** Ticks avant la sortie du mob annoncé par l'animation en cours. */
	private int mobDelay = NO_MOB;

	public WaveController(PortalEntity portal) {
		this.portal = portal;
	}

	public int getMobsLeft() {
		return mobsLeft;
	}

	public int getWaveSize() {
		return waveSize;
	}

	/** Avancement total entre 0 et 1, chaque vague comptant pour une part égale. */
	public float progress(PortalType type) {
		int wave = portal.getWave();
		if (wave <= 0 || waveSize <= 0) {
			return 0;
		}
		// Rituel : la barre avance avec les mobs tués, pas avec les mobs sortis
		float inWave = (float) (waveSize - mobsLeft - tracker.alive()) / waveSize;
		return Math.clamp((wave - 1 + inWave) / type.waves().size(), 0.0F, 1.0F);
	}

	public void tick(ServerWorld world, PortalType type) {
		PortalPhase phase = portal.getPhase();
		if (phase != PortalPhase.WAVE && phase != PortalPhase.BETWEEN_WAVES) {
			return;
		}
		if (portal.isClosing()) {
			mobDelay = NO_MOB;
			return;
		}
		List<WaveDefinition> waves = type.waves();
		if (portal.getWave() == 0) {
			startWave(world, type, 1);
			return;
		}
		// Les données ont pu changer pendant que le portail était sauvegardé
		if (portal.getWave() > waves.size()) {
			portal.beginClosing(CloseReason.COMPLETED);
			return;
		}
		if (delay > 0) {
			delay--;
		}
		if (killAll() && phase == PortalPhase.WAVE) {
			tracker.tick(world, mobsLeft == 0);
		}

		if (phase == PortalPhase.BETWEEN_WAVES) {
			if (delay == 0) {
				startWave(world, type, portal.getWave() + 1);
			}
		} else if (mobDelay > 0) {
			mobDelay--;
		} else if (mobDelay == 0) {
			releaseMob(world, type);
		} else if (mobsLeft == 0) {
			if (tracker.alive() == 0) {
				finishWave(type);
			}
		} else if (delay == 0) {
			announceMob(type);
		}
	}

	private void startWave(ServerWorld world, PortalType type, int wave) {
		waveSize = type.waves().get(wave - 1).rollSize(world.random);
		mobsLeft = waveSize;
		mobDelay = NO_MOB;
		tracker.reset();
		portal.setWave(wave);
		portal.setPhase(PortalPhase.WAVE);
		// Le premier mob ne sort qu'après la fin de l'animation de début de vague
		delay = portal.playAction(PortalAction.WAVE_START)
				.map(variant -> variant.duration() + PortalEntity.ACTION_TRANSITION_TICKS)
				.orElse(0);
	}

	/** Lance l'animation « emit » ; le mob sortira à son moment clé. */
	private void announceMob(PortalType type) {
		mobDelay = portal.playAction(PortalAction.EMIT)
				.map(WaveController::keyTick)
				.orElse(0);
		delay = type.spawnIntervalTicks();
	}

	private static int keyTick(AnimationVariant variant) {
		int tick = variant.keyTicks().isEmpty() ? 0 : variant.keyTicks().getFirst();
		return tick + PortalEntity.ACTION_TRANSITION_TICKS;
	}

	private void releaseMob(ServerWorld world, PortalType type) {
		mobDelay = NO_MOB;
		WaveDefinition wave = type.waves().get(portal.getWave() - 1);
		if (!PortalMobSpawner.spawn(world, portal, wave.pick(world.random), mob -> {
			if (killAll()) {
				tracker.add(mob.getUuid());
			}
		})) {
			delay = RETRY_TICKS;
			return;
		}
		mobsLeft--;
		portal.setSpawnedMobs(portal.getSpawnedMobs() + 1);
		if (mobsLeft == 0 && !killAll()) {
			finishWave(type);
		}
	}

	private boolean killAll() {
		return portal.getOrigin() == PortalOrigin.RITUAL;
	}

	private void finishWave(PortalType type) {
		if (portal.getWave() >= type.waves().size()) {
			portal.beginClosing(CloseReason.COMPLETED);
		} else {
			portal.setPhase(PortalPhase.BETWEEN_WAVES);
			delay = killAll() ? type.ritualPauseBetweenWavesTicks() : type.pauseBetweenWavesTicks();
		}
	}

	public NbtCompound writeNbt() {
		NbtCompound nbt = new NbtCompound();
		nbt.putInt(NBT_MOBS_LEFT, mobsLeft);
		nbt.putInt(NBT_WAVE_SIZE, waveSize);
		nbt.putInt(NBT_DELAY, delay);
		nbt.putInt(NBT_MOB_DELAY, mobDelay);
		nbt.put(NBT_TRACKER, tracker.writeNbt());
		return nbt;
	}

	public void readNbt(NbtCompound nbt) {
		mobsLeft = nbt.getInt(NBT_MOBS_LEFT);
		waveSize = nbt.getInt(NBT_WAVE_SIZE);
		delay = nbt.getInt(NBT_DELAY);
		tracker.readNbt(nbt.getCompound(NBT_TRACKER));
		mobDelay = nbt.contains(NBT_MOB_DELAY) ? nbt.getInt(NBT_MOB_DELAY) : NO_MOB;
	}
}
