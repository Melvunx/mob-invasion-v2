package net.melvunx.mobinvasion.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.melvunx.mobinvasion.client.compass.CompassClient;
import net.melvunx.mobinvasion.client.render.BeaconRenderer;
import net.melvunx.mobinvasion.client.render.PortalRenderer;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.BeaconItem;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

public class MobInvasionClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Sur un serveur distant, les réglages d'affichage viennent du fichier du joueur
		ModConfig.load(FabricLoader.getInstance().getConfigDir());

		EntityRendererRegistry.register(ModEntities.PORTAL, PortalRenderer::new);
		// Provisoire : le rendu d'un zombie, agrandi par l'attribut d'échelle
		EntityRendererRegistry.register(ModEntities.ZOMBIE_LORD, ZombieEntityRenderer::new);
		registerBeacons();
		CompassClient.register();
	}

	private static void registerBeacons() {
		BeaconSignalDetector detector = new BeaconSignalDetector();
		ClientTickEvents.END_CLIENT_TICK.register(detector::tick);
		BeaconItem.setClientHooks(detector::signal, (item, consumer) -> consumer.accept(new GeoRenderProvider() {
			private BeaconRenderer renderer;

			@Override
			public BuiltinModelItemRenderer getGeoItemRenderer() {
				// Créé au premier rendu : le jeu n'a pas fini de charger avant
				if (renderer == null) {
					renderer = new BeaconRenderer();
				}
				return renderer;
			}
		}));
	}
}
