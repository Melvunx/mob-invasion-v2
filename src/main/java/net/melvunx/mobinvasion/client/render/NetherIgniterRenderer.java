package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.NetherIgniterItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class NetherIgniterRenderer extends GeoItemRenderer<NetherIgniterItem> {
	public NetherIgniterRenderer() {
		super(new ItemGeoModel<>());
		addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}
}
