package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.effect.Stun;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * Lame du déterré : une épée dont le clic droit lance la Fente ({@link RisenBladeLunge}). Les coups normaux
 * restent ceux d'une épée.
 */
public class RisenBladeItem extends SwordItem {
	public static final String TOOLTIP_KEY = "item.mob-invasion.risen_blade.tooltip";

	public RisenBladeItem(ToolMaterial material, Settings settings) {
		super(material, settings);
	}

	/**
	 * Clic droit dans le vide (sur un bloc interactif, c'est le bloc qui répond). Seul le serveur décide : le
	 * client renvoie « consommé » pour que la main ne balance pas à la façon d'un coup.
	 */
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.getItemCooldownManager().isCoolingDown(this) || Stun.isStunned(user)) {
			return TypedActionResult.fail(stack);
		}
		if (user instanceof ServerPlayerEntity player && !RisenBladeLunge.start(player, hand)) {
			return TypedActionResult.fail(stack);
		}
		return TypedActionResult.consume(stack);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
