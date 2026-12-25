package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.registry.ModComponents;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

/**
 * Lance-côtes : une arme à distance à tambour. Clic droit maintenu = viser, relâcher = tirer un éventail de
 * trois éclats ; R (ou un clic droit sur un tambour vide) = recharger, V maintenu = choisir la munition. Le contenu du tambour (le type de chaque cran, dans
 * l'ordre de tir) est un composant de l'objet ; la mécanique est dans {@link RibLauncher}.
 */
public class RibLauncherItem extends Item {
	public static final int BASE_DRUM = 3;
	/** Maintien « infini » : la recharge se termine d'elle-même, la visée quand on relâche. */
	public static final int MAX_USE_TICKS = 72000;
	private static final int DRY_CLICK_COOLDOWN_TICKS = 10;

	public RibLauncherItem(Settings settings) {
		super(settings);
	}

	/** Les crans du tambour, du prochain tir au dernier ; vide si rien n'est chargé. */
	public static List<Integer> drum(ItemStack stack) {
		return stack.getOrDefault(ModComponents.RIB_DRUM, List.of());
	}

	/** Capacité du tambour : 3, plus un cran par niveau de Tambour étendu. */
	public static int capacity(ItemStack stack) {
		return BASE_DRUM + ModEnchantments.level(ModEnchantments.RIBCAGE_DRUM, stack);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.getItemCooldownManager().isCoolingDown(this) || Stun.isStunned(user)) {
			return TypedActionResult.fail(stack);
		}
		if (drum(stack).isEmpty()) {
			// Tambour vide : le clic recharge. « consume » empêche la main gauche (un bouclier, par exemple) de
			// réagir au même clic, ce qui annulerait la recharge
			if (RibLauncher.hasAmmo(user, null)) {
				if (user instanceof ServerPlayerEntity player) {
					RibLauncher.requestReload(player);
				}
				return TypedActionResult.consume(stack);
			}
			// Clic sec : rien ne part, il faut recharger
			world.playSound(user, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_DISPENSER_FAIL,
					SoundCategory.PLAYERS, 0.8F, 1.6F);
			user.getItemCooldownManager().set(this, DRY_CLICK_COOLDOWN_TICKS);
			return TypedActionResult.fail(stack);
		}
		if (RibLauncher.isReloading(user)) {
			return TypedActionResult.fail(stack);
		}
		user.setCurrentHand(hand);
		if (user instanceof ServerPlayerEntity player) {
			RibLauncher.startAim(player, hand);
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

	@Override
	public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
		if (user instanceof ServerPlayerEntity player) {
			RibLauncher.usageTick(player, stack, MAX_USE_TICKS - remainingUseTicks);
		}
	}

	/** Relâcher la visée tire ; relâcher une recharge trop tôt, ou changer d'objet, annule le geste. */
	@Override
	public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
		if (user instanceof ServerPlayerEntity player) {
			RibLauncher.stopped(player, stack, MAX_USE_TICKS - remainingUseTicks);
		}
	}

	/** Se répare avec une plaque de métal. */
	@Override
	public boolean canRepair(ItemStack stack, ItemStack ingredient) {
		return ingredient.isOf(ModItems.STEEL_PLATE);
	}

	/** Méthode Fabric : sans cela, chaque tir ou rechargement relancerait l'animation de changement d'objet. */
	@Override
	public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
		return !oldStack.isOf(newStack.getItem());
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.mob-invasion.rib_launcher.tooltip").formatted(Formatting.GRAY));
		List<Integer> drum = drum(stack);
		tooltip.add(Text.translatable("item.mob-invasion.rib_launcher.drum", drum.size(), capacity(stack))
				.formatted(Formatting.DARK_GRAY));
		for (int ammo : drum) {
			tooltip.add(Text.literal("  ").append(Text.translatable("item.mob-invasion.rib_launcher.ammo."
					+ RibAmmoItem.Kind.byOrdinal(ammo).name().toLowerCase())).formatted(Formatting.DARK_GRAY));
		}
	}
}
