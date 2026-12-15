package net.melvunx.mobinvasion.mixin.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.player.BlockBreakingInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lit la liste privée des blocs en cours de casse, indexée par l'identifiant de l'entité qui casse. */
@Mixin(WorldRenderer.class)
public interface WorldRendererAccessor {
	@Accessor("blockBreakingInfos")
	Int2ObjectMap<BlockBreakingInfo> mobinvasion$getBlockBreakingInfos();
}
