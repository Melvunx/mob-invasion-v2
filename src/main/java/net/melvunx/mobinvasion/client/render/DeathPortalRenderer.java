package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.DeathPortalItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Rendu de la montre : la lueur turquoise vient de la texture « _glowmask » (vide quand elle est éteinte). */
public class DeathPortalRenderer extends GeoItemRenderer<DeathPortalItem> {
	public DeathPortalRenderer() {
		super(new ItemGeoModel<>());
		addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}
}
