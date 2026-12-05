package net.melvunx.mobinvasion.item.compass;

import net.melvunx.mobinvasion.registry.ModComponents;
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

/** Boussole dimensionnelle : sneak + clic droit change la famille de portails recherchée. */
public class DimensionalCompassItem extends Item {
	public static final String TOOLTIP_KEY = "item.mob-invasion.dimensional_compass.tooltip";

	public DimensionalCompassItem(Settings settings) {
		super(settings);
	}

	public static CompassMode mode(ItemStack stack) {
		return stack.getOrDefault(ModComponents.COMPASS_MODE, CompassMode.INVASION);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!user.isSneaking()) {
			return TypedActionResult.pass(stack);
		}
		if (user instanceof ServerPlayerEntity player) {
			CompassMode mode = mode(stack).next();
			stack.set(ModComponents.COMPASS_MODE, mode);
			player.sendMessage(Text.translatable(mode.translationKey()), true);
			player.playSoundToPlayer(SoundEvents.ITEM_LODESTONE_COMPASS_LOCK, SoundCategory.PLAYERS, 0.6F, 1.4F);
		}
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(mode(stack).translationKey()).formatted(Formatting.LIGHT_PURPLE));
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
