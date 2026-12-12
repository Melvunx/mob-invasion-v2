package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.melvunx.mobinvasion.mob.DiverEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;

/**
 * Traction du Plongeur, appliquée par le client du joueur visé : c'est lui qui décide de son déplacement, et ses touches
 * continuent donc d'agir (il peut fuir en sprintant). Plusieurs Plongeurs ne s'additionnent pas.
 */
public final class DiverPull {
	private static final double SEARCH_RADIUS = 24;

	private DiverPull() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(DiverPull::tick);
	}

	private static void tick(MinecraftClient client) {
		ClientPlayerEntity player = client.player;
		if (player == null || client.world == null || client.isPaused() || player.isSpectator()
				|| player.getAbilities().flying) {
			return;
		}
		client.world.getEntitiesByClass(DiverEntity.class, player.getBoundingBox().expand(SEARCH_RADIUS),
						diver -> diver.isAlive() && diver.action() == DiverEntity.Action.SUCK
								&& diver.suckTargetId() == player.getId())
				.stream()
				.min(Comparator.comparingDouble(diver -> diver.squaredDistanceTo(player)))
				.ifPresent(diver -> {
					Vec3d toDiver = diver.getPos().subtract(player.getPos()).multiply(1, 0, 1);
					// move() gère les collisions et ne dépend pas de la friction : même traction au sol et en sautant
					player.move(MovementType.SELF, toDiver.normalize().multiply(diver.suckPull()));
				});
	}
}
