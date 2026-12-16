package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.effect.Stun;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

/**
 * Hache du déterré : une vraie hache (elle écorce les troncs, brise les boucliers) dont le clic droit maintenu
 * charge le Tourbillon ({@link RisenAxeWhirl}). Relâcher avant la fin de la charge l'annule sans rien coûter.
 */
public class RisenAxeItem extends AxeItem {
	public static final String TOOLTIP_KEY = "item.mob-invasion.risen_axe.tooltip";
	/** Maintien « infini » : la charge se termine d'elle-même, par {@code usageTick}. */
	private static final int MAX_USE_TICKS = 72000;

	public RisenAxeItem(ToolMaterial material, Settings settings) {
		super(material, settings);
	}

	/** Sur un tronc, c'est {@code useOnBlock} (écorçage) qui passe d'abord : la charge ne part que dans le vide. */
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.getItemCooldownManager().isCoolingDown(this) || Stun.isStunned(user)
				|| (user instanceof ServerPlayerEntity player && RisenAxeWhirl.isWhirling(player))) {
			return TypedActionResult.fail(stack);
		}
		user.setCurrentHand(hand);
		if (user instanceof ServerPlayerEntity player) {
			RisenAxeWhirl.startCharge(player, hand);
		}
		return TypedActionResult.consume(stack);
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.NONE;
	}

	@Override
	public int getMaxUseTime(ItemStack stack, LivingEntity user) {
		return MAX_USE_TICKS;
	}

	/** Chaque tick de maintien : à la fin de la charge, le serveur lance le Tourbillon et relâche la main. */
	@Override
	public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
		if (!(user instanceof ServerPlayerEntity player)) {
			return;
		}
		if (Stun.isStunned(player)) {
			player.stopUsingItem();
		} else if (MAX_USE_TICKS - remainingUseTicks >= RisenAxeWhirl.CHARGE_TICKS) {
			RisenAxeWhirl.begin(player, player.getActiveHand());
			player.stopUsingItem();
		}
	}

	/** Relâché trop tôt (ou arme changée, étourdissement) : on coupe le geste de charge. */
	@Override
	public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
		if (user instanceof ServerPlayerEntity player && !RisenAxeWhirl.isWhirling(player)) {
			RisenAxeWhirl.cancelCharge(player, player.getActiveHand());
		}
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
