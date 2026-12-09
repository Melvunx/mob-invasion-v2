package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.item.BoundRecallItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Rendu du rappel lié : modèle statique, le cristal brille grâce à la texture « _glowmask ». */
public class BoundRecallRenderer extends GeoItemRenderer<BoundRecallItem> {
	public BoundRecallRenderer() {
		super(new ItemGeoModel<>());
		addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}
}
