package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.RitualActivation;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;

import java.util.List;

/** Clic droit sur le sol, la nuit : ouvre un portail rituel et consomme l'amulette. */
public class InvocationAmuletItem extends Item {
	public static final String TOOLTIP_KEY = "item.mob-invasion.invocation_amulet.tooltip";

	public InvocationAmuletItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		// Le client se contente d'animer le bras : toutes les conditions sont vérifiées par le serveur
		if (!(context.getWorld() instanceof ServerWorld world)) {
			return ActionResult.SUCCESS;
		}
		if (!(context.getPlayer() instanceof ServerPlayerEntity player)) {
			return ActionResult.PASS;
		}
		RitualActivation.Result result = RitualActivation.tryOpen(world, ModEntities.PORTAL, PortalEntity.DEFAULT_TYPE,
				player, context.getBlockPos(), context.getSide());
		if (result != RitualActivation.Result.OPENED) {
			player.sendMessage(Text.translatable(result.translationKey()).formatted(Formatting.RED), true);
			return ActionResult.FAIL;
		}
		world.playSound(null, context.getBlockPos(), SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 1.0F, 0.6F);
		context.getStack().decrementUnlessCreative(1, player);
		return ActionResult.CONSUME;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
