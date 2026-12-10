package net.melvunx.mobinvasion.client.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

/**
 * Calque lumineux des portails. C'est {@code entityTranslucentEmissive} de Minecraft, à une différence près : il
 * écrit aussi la profondeur ({@code ALL_MASK}). La version vanilla n'écrit que la couleur ; or les nuages sont
 * dessinés après les entités, ne trouvaient rien devant eux et passaient par-dessus le vortex.
 * <p>
 * La classe étend {@link RenderPhase} uniquement pour accéder à ses réglages protégés.
 */
final class PortalRenderLayers extends RenderPhase {
	private static final int BUFFER_SIZE = 1536;
	private static final Function<Identifier, RenderLayer> EMISSIVE = Util.memoize(texture -> RenderLayer.of(
			"mob_invasion_portal_emissive", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL,
			VertexFormat.DrawMode.QUADS, BUFFER_SIZE, true, true,
			RenderLayer.MultiPhaseParameters.builder()
					.program(ENTITY_TRANSLUCENT_EMISSIVE_PROGRAM)
					.texture(new RenderPhase.Texture(texture, false, false))
					.transparency(TRANSLUCENT_TRANSPARENCY)
					.cull(DISABLE_CULLING)
					.writeMaskState(ALL_MASK)
					.overlay(ENABLE_OVERLAY_COLOR)
					.build(false)));

	private PortalRenderLayers(String name, Runnable begin, Runnable end) {
		super(name, begin, end);
	}

	static RenderLayer emissive(Identifier texture) {
		return EMISSIVE.apply(texture);
	}
}
