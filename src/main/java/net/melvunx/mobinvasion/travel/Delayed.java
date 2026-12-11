package net.melvunx.mobinvasion.travel;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.List;

/**
 * Actions à lancer quelques ticks plus tard, au rythme d'une animation d'objet. Rien n'est sauvegardé : l'attente
 * est de l'ordre de la seconde, un arrêt du serveur à cet instant la perd.
 */
public final class Delayed {
	private record Task(ServerWorld world, long time, Runnable action) {
	}

	private static final List<Task> TASKS = new ArrayList<>();

	private Delayed() {
	}

	public static void run(ServerWorld world, int ticks, Runnable action) {
		TASKS.add(new Task(world, world.getTime() + ticks, action));
	}

	public static void tick(MinecraftServer server) {
		// Copie : une action peut en programmer une autre
		for (Task task : new ArrayList<>(TASKS)) {
			if (task.world.getTime() >= task.time) {
				TASKS.remove(task);
				task.action.run();
			}
		}
	}

	public static void clear() {
		TASKS.clear();
	}
}
