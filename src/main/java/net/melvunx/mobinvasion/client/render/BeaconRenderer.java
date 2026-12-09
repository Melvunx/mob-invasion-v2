package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.BeaconItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class BeaconRenderer extends GeoItemRenderer<BeaconItem> {
	public BeaconRenderer() {
		super(new ItemGeoModel<>());
		// Ajoute la texture « _glowmask » en plein éclairage
		addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}
}
