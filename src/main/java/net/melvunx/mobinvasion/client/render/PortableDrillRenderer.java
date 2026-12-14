package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.PortableDrillItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Rendu de la foreuse : la bobine brille grâce à la texture « _glowmask ». */
public class PortableDrillRenderer extends GeoItemRenderer<PortableDrillItem> {
	public PortableDrillRenderer() {
		super(new ItemGeoModel<>());
		addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}
}
