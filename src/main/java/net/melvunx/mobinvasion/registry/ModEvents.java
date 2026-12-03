package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.melvunx.mobinvasion.portal.spawn.NaturalPortalSpawner;
import net.minecraft.world.World;

/** Branche la logique du mod sur les événements Fabric. */
public final class ModEvents {
	private ModEvents() {
	}

	public static void register() {
		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world.getRegistryKey() == World.OVERWORLD) {
				NaturalPortalSpawner.tick(world, ModEntities.PORTAL);
			}
		});
	}
}
