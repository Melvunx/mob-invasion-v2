package net.melvunx.mobinvasion;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.registry.ModBlocks;
import net.melvunx.mobinvasion.registry.ModCommands;
import net.melvunx.mobinvasion.registry.ModComponents;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.melvunx.mobinvasion.registry.ModEvents;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.registry.ModRecipes;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.melvunx.mobinvasion.registry.ModResources;
import net.melvunx.mobinvasion.registry.ModTrades;
import net.melvunx.mobinvasion.registry.ModTravel;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MobInvasion implements ModInitializer {
	public static final String MOD_ID = "mob-invasion";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModEffects.register();
		ModParticles.register();
		ModComponents.register();
		ModBlocks.register();
		ModItems.register();
		ModRecipes.register();
		ModEntities.register();
		ModCommands.register();
		ModResources.register();
		ModEvents.register();
		ModTrades.register();
		ModTravel.register();
		ModNetworking.register();

		// La config est relue à chaque démarrage de serveur (dédié ou intégré au solo)
		ServerLifecycleEvents.SERVER_STARTING.register(server ->
				ModConfig.load(FabricLoader.getInstance().getConfigDir()));
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
