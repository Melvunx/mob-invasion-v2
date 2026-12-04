package net.melvunx.mobinvasion.portal;

import net.minecraft.world.World;

/** Définition de la nuit pour les portails (spawn naturel, rituel, fermeture à l'aube). */
public final class NightCycle {
	public static final long DAY_LENGTH = 24000L;
	public static final long NIGHT_START = 13000L;
	public static final long NIGHT_END = 23000L;

	private NightCycle() {
	}

	/** Les dimensions à heure fixe (Nether, End) n'ont pas d'aube : on les considère toujours nocturnes. */
	public static boolean isNight(World world) {
		if (world.getDimension().hasFixedTime()) {
			return true;
		}
		long time = Math.floorMod(world.getTimeOfDay(), DAY_LENGTH);
		return time >= NIGHT_START && time < NIGHT_END;
	}

	/** Numéro du jour en cours : permet de savoir si une aube est passée entre deux moments. */
	public static long dayNumber(World world) {
		return Math.floorDiv(world.getTimeOfDay(), DAY_LENGTH);
	}
}
