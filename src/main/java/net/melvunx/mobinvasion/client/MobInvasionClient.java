package net.melvunx.mobinvasion.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.melvunx.mobinvasion.client.render.PortalRenderer;
import net.melvunx.mobinvasion.registry.ModEntities;

public class MobInvasionClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.PORTAL, PortalRenderer::new);
	}
}
