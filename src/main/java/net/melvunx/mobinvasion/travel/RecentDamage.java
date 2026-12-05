package net.melvunx.mobinvasion.travel;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Moment du dernier coup reçu par chaque joueur. Le jeu ne l'expose pas assez longtemps pour la règle
 * « hors combat ». Non sauvegardé : quelques secondes de mémoire suffisent.
 */
public final class RecentDamage {
	/** Valeurs en ticks du serveur, communes à toutes les dimensions. */
	private static final Map<UUID, Integer> LAST_HIT = new HashMap<>();

	private RecentDamage() {
	}

	public static void record(ServerPlayerEntity player) {
		LAST_HIT.put(player.getUuid(), player.server.getTicks());
	}

	public static void forget(ServerPlayerEntity player) {
		LAST_HIT.remove(player.getUuid());
	}

	/** À l'arrêt du serveur : en solo, le monde suivant repartirait avec d'anciennes valeurs. */
	public static void clear() {
		LAST_HIT.clear();
	}

	public static long ticksSince(ServerPlayerEntity player) {
		Integer hit = LAST_HIT.get(player.getUuid());
		return hit == null ? Long.MAX_VALUE : player.server.getTicks() - hit;
	}
}
