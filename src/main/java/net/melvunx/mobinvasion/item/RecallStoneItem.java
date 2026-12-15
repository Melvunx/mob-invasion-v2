package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.travel.Recall;
import net.melvunx.mobinvasion.travel.TeleportCheck;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Usage unique : ramène au point de réapparition de la dimension courante, hors combat uniquement. */
public class RecallStoneItem extends Item {
	public static final String TOOLTIP_KEY = "item.mob-invasion.recall_stone.tooltip";

	public RecallStoneItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		// Seul le serveur connaît les cibles des mobs et le point de réapparition
		if (!(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.success(stack, world.isClient());
		}
		TeleportCheck.Result check = TeleportCheck.outOfCombat(player);
		if (check != TeleportCheck.Result.ALLOWED) {
			return refuse(player, stack, check.translationKey());
		}
		if (!Recall.toSpawnPoint(player)) {
			return refuse(player, stack, Recall.NO_SPAWN_HERE_KEY);
		}
		stack.decrementUnlessCreative(1, player);
		return TypedActionResult.success(stack);
	}

	private static TypedActionResult<ItemStack> refuse(ServerPlayerEntity player, ItemStack stack, String key) {
		player.sendMessage(Text.translatable(key).formatted(Formatting.RED), true);
		player.playSoundToPlayer(SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.6F, 1.4F);
		return TypedActionResult.fail(stack);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
