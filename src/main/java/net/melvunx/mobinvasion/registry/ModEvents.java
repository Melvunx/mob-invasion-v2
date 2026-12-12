package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.melvunx.mobinvasion.item.DivingVision;
import net.melvunx.mobinvasion.loot.ChestLoot;
import net.melvunx.mobinvasion.loot.PortalShardDrops;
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
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> PortalShardDrops.onDeath(entity));
		LootTableEvents.MODIFY.register((key, table, source, registries) -> {
			// On ne touche pas aux tables remplacées par un datapack
			if (source.isBuiltin()) {
				ChestLoot.poolsFor(key).forEach(table::pool);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(DivingVision::tick));

		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world.getRegistryKey() == World.OVERWORLD) {
				NaturalPortalSpawner.tick(world, ModEntities.PORTAL);
			}
		});
	}
}
