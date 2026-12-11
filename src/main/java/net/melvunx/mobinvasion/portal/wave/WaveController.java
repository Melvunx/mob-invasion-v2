package net.melvunx.mobinvasion.portal.wave;

import net.melvunx.mobinvasion.boss.PortalBoss;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.portal.AnimationVariant;
import net.melvunx.mobinvasion.portal.CloseReason;
import net.melvunx.mobinvasion.portal.PortalAction;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.PortalOrigin;
import net.melvunx.mobinvasion.portal.PortalPhase;
import net.melvunx.mobinvasion.portal.PortalType;
import net.melvunx.mobinvasion.portal.WaveMode;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.List;

/**
 * Déroulé des vagues d'un portail. Mode « continu » : une vague est finie quand tous ses mobs sont sortis.
 * Mode « tuer tout » (rituel, ou {@code wave_mode} du type) : il faut en plus qu'ils soient tous morts.
 * Après la dernière vague : boss (toujours pour un rituel, rarement pour un portail naturel), puis fermeture.
 * Le numéro de vague (à partir de 1, 0 = aucune) est porté par l'entité pour être synchronisé.
 */
public class WaveController {
	private static final int NO_MOB = -1;
	private static final int RETRY_TICKS = 20;

	/** Ancien format de sauvegarde, encore lu. */
	private static final String NBT_MOBS_LEFT = "MobsLeft";
	private static final String NBT_QUEUE = "Queue";
	private static final int INVALID_INDEX = -1;
	private static final String NBT_WAVE_SIZE = "WaveSize";
	private static final String NBT_DELAY = "Delay";
	private static final String NBT_MOB_DELAY = "MobDelay";
	private static final String NBT_TRACKER = "Tracker";

	private final PortalEntity portal;
	/** Mobs vivants de la vague, suivis uniquement sur un portail rituel. */
	private final WaveTracker tracker = new WaveTracker();
	/** Mobs de la vague qui ne sont pas encore sortis, désignés par leur indice dans la vague. */
	private final List<Integer> queue = new ArrayList<>();
	private int waveSize;
	/** Ticks avant la prochaine animation « emit » ou la prochaine vague. */
	private int delay;
	/** Ticks avant la sortie du mob annoncé par l'animation en cours. */
	private int mobDelay = NO_MOB;

	public WaveController(PortalEntity portal) {
		this.portal = portal;
	}

	public int getMobsLeft() {
		return queue.size();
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
		float inWave = (float) (waveSize - queue.size() - tracker.alive()) / waveSize;
		return Math.clamp((wave - 1 + inWave) / Math.max(1, waves(type).size()), 0.0F, 1.0F);
	}

	public void tick(ServerWorld world, PortalType type) {
		PortalPhase phase = portal.getPhase();
		if (phase != PortalPhase.WAVE && phase != PortalPhase.BETWEEN_WAVES && phase != PortalPhase.BOSS) {
			return;
		}
		if (portal.isClosing()) {
			mobDelay = NO_MOB;
			return;
		}
		List<WaveDefinition> waves = waves(type);
		if (waves.isEmpty()) {
			portal.beginClosing(CloseReason.COMPLETED);
			return;
		}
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
		if (killAll(type) && phase == PortalPhase.WAVE) {
			tracker.tick(world, queue.isEmpty());
		}

		if (phase == PortalPhase.BOSS) {
			if (delay == 0) {
				releaseBoss(world, type);
			}
		} else if (phase == PortalPhase.BETWEEN_WAVES) {
			if (delay == 0) {
				startWave(world, type, portal.getWave() + 1);
			}
		} else if (mobDelay > 0) {
			mobDelay--;
		} else if (mobDelay == 0) {
			releaseMob(world, type);
		} else if (queue.isEmpty()) {
			if (tracker.alive() == 0) {
				finishWave(type);
			}
		} else if (delay == 0) {
			announceMob(type);
		}
	}

	private void startWave(ServerWorld world, PortalType type, int wave) {
		queue.clear();
		queue.addAll(waves(type).get(wave - 1).roll(world.random));
		waveSize = queue.size();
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
		WaveDefinition wave = waves(type).get(portal.getWave() - 1);
		if (queue.isEmpty()) {
			return;
		}
		// Données modifiées depuis le tirage : on retire ce qui n'existe plus
		if (!wave.has(queue.getFirst())) {
			queue.set(0, wave.pick(world.random, 1).getFirst());
		}
		if (!PortalMobSpawner.spawn(world, portal, wave.entry(queue.getFirst()), mob -> {
			if (killAll(type)) {
				tracker.add(mob.getUuid());
			}
		})) {
			delay = RETRY_TICKS;
			return;
		}
		queue.removeFirst();
		portal.setSpawnedMobs(portal.getSpawnedMobs() + 1);
		if (queue.isEmpty() && !killAll(type)) {
			finishWave(type);
		}
	}

	private List<WaveDefinition> waves(PortalType type) {
		return type.waves(portal.getDifficulty());
	}

	private boolean isRitual() {
		return portal.getOrigin() == PortalOrigin.RITUAL;
	}

	/** La vague suivante attend-elle la mort de toute la vague ? */
	private boolean killAll(PortalType type) {
		return isRitual() || type.waveMode() == WaveMode.KILL_ALL;
	}

	private void finishWave(PortalType type) {
		if (portal.getWave() >= waves(type).size()) {
			if (summonsBoss(type)) {
				startBoss(type);
			} else {
				portal.beginClosing(CloseReason.COMPLETED);
			}
		} else {
			portal.setPhase(PortalPhase.BETWEEN_WAVES);
			delay = isRitual() ? type.ritualPauseBetweenWavesTicks() : type.pauseBetweenWavesTicks();
		}
	}

	private boolean summonsBoss(PortalType type) {
		if (type.boss().isEmpty()) {
			return false;
		}
		if (isRitual()) {
			return true;
		}
		ModConfig config = ModConfig.get();
		return config.naturalBossEnabled()
				&& portal.getWorld().random.nextDouble() < config.naturalBossChance();
	}

	/** Passe directement au boss (commande de test). @return faux si le portail ne s'y prête pas */
	public boolean forceBoss(PortalType type) {
		PortalPhase phase = portal.getPhase();
		if (portal.isClosing() || type.boss().isEmpty()
				|| (phase != PortalPhase.WAVE && phase != PortalPhase.BETWEEN_WAVES)) {
			return false;
		}
		startBoss(type);
		return true;
	}

	private void startBoss(PortalType type) {
		queue.clear();
		mobDelay = NO_MOB;
		tracker.reset();
		portal.setPhase(PortalPhase.BOSS);
		delay = portal.playAction(PortalAction.BOSS_EMERGE)
				.map(WaveController::keyTick)
				.orElse(0);
	}

	/** Le boss sort au moment clé de l'animation, puis le portail se ferme. */
	private void releaseBoss(ServerWorld world, PortalType type) {
		if (type.boss().isEmpty()) {
			portal.beginClosing(CloseReason.COMPLETED);
			return;
		}
		boolean[] bound = {false};
		boolean spawned = PortalMobSpawner.spawn(world, portal, MobPoolEntry.of(type.boss().get()), mob -> {
			if (mob instanceof PortalBoss boss) {
				boss.bind(portal, type.rewardLootTable().orElse(null));
				bound[0] = true;
			}
		});
		if (!spawned) {
			delay = RETRY_TICKS;
			return;
		}
		// Un « boss » ordinaire (datapack) ne saurait pas libérer le joueur : le portail s'en charge
		portal.beginClosing(bound[0] ? CloseReason.BOSS_RELEASED : CloseReason.COMPLETED);
	}

	public NbtCompound writeNbt() {
		NbtCompound nbt = new NbtCompound();
		nbt.putIntArray(NBT_QUEUE, queue.stream().mapToInt(Integer::intValue).toArray());
		nbt.putInt(NBT_WAVE_SIZE, waveSize);
		nbt.putInt(NBT_DELAY, delay);
		nbt.putInt(NBT_MOB_DELAY, mobDelay);
		nbt.put(NBT_TRACKER, tracker.writeNbt());
		return nbt;
	}

	public void readNbt(NbtCompound nbt) {
		queue.clear();
		for (int index : nbt.getIntArray(NBT_QUEUE)) {
			queue.add(index);
		}
		// Ancienne sauvegarde : seul le nombre était connu, les indices invalides seront retirés à la sortie
		for (int i = queue.size(); i < nbt.getInt(NBT_MOBS_LEFT); i++) {
			queue.add(INVALID_INDEX);
		}
		waveSize = nbt.getInt(NBT_WAVE_SIZE);
		delay = nbt.getInt(NBT_DELAY);
		tracker.readNbt(nbt.getCompound(NBT_TRACKER));
		mobDelay = nbt.contains(NBT_MOB_DELAY) ? nbt.getInt(NBT_MOB_DELAY) : NO_MOB;
	}
}
