package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.melvunx.mobinvasion.portal.spawn.NaturalPortalSpawner;
import net.melvunx.mobinvasion.portal.wave.PortalMobUpkeep;
import net.minecraft.world.World;

/** Branche la logique du mod sur les événements Fabric. */
public final class ModEvents {
	private ModEvents() {
	}

	public static void register() {
		PortalMobUpkeep mobUpkeep = new PortalMobUpkeep();
		ServerTickEvents.END_WORLD_TICK.register(mobUpkeep::tick);

		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world.getRegistryKey() == World.OVERWORLD) {
				NaturalPortalSpawner.tick(world, ModEntities.PORTAL);
			}
		});
	}
}
