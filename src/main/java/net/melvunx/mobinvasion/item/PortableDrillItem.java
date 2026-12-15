package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.registry.ModToolMaterials;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.LongPredicate;

/**
 * Foreuse portative : une pioche (niveau du fer) en 3D, tenue à deux mains. Sa bobine s'éteint quand elle
 * est presque usée.
 */
public class PortableDrillItem extends PickaxeItem implements GeoItem, ItemTextureState, TwoHandedItem {
	public static final String TOOLTIP_KEY = "item.mob-invasion.portable_drill.tooltip";

	/** Part de durabilité restante sous laquelle la bobine s'éteint. */
	private static final float EXPIRED_REMAINING = 0.1F;
	private static final String CONTROLLER = "main";
	private static final int TRANSITION_TICKS = 4;
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.portable_drill.idle");
	private static final RawAnimation MINING = RawAnimation.begin().thenLoop("animation.portable_drill.mining");

	private static LongPredicate mining = instanceId -> false;
	private static BiConsumer<PortableDrillItem, Consumer<GeoRenderProvider>> renderers = (item, consumer) -> {
	};

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public PortableDrillItem(Settings settings) {
		super(ModToolMaterials.DRILL, settings);
	}

	/** Appelée une fois par le client : lui seul sait qui est en train de casser un bloc, et comment dessiner. */
	public static void setClientHooks(LongPredicate miningSource,
									  BiConsumer<PortableDrillItem, Consumer<GeoRenderProvider>> rendererSource) {
		mining = miningSource;
		renderers = rendererSource;
	}

	@Override
	public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
		renderers.accept(this, consumer);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, CONTROLLER, TRANSITION_TICKS, state -> {
			ItemStack stack = state.getData(DataTickets.ITEMSTACK);
			boolean busy = stack != null && mining.test(GeoItem.getId(stack));
			return state.setAndContinue(busy ? MINING : IDLE);
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}

	/** Donne à chaque foreuse son identifiant : sans lui, toutes s'animeraient en même temps. */
	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		if (world instanceof ServerWorld serverWorld) {
			GeoItem.getOrAssignId(stack, serverWorld);
		}
	}

	/**
	 * Méthode Fabric : sans elle, l'usure relancerait l'animation de changement d'objet à chaque bloc. Passer
	 * d'une foreuse à une autre doit en revanche la jouer : chacune a son identifiant GeckoLib.
	 */
	@Override
	public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
		return !oldStack.isOf(newStack.getItem()) || GeoItem.getId(oldStack) != GeoItem.getId(newStack);
	}

	/** Méthode Fabric : un composant qui change en plein minage (Raccommodage…) ne doit pas faire repartir de zéro. */
	@Override
	public boolean allowContinuingBlockBreaking(PlayerEntity player, ItemStack oldStack, ItemStack newStack) {
		return oldStack.isOf(newStack.getItem()) && GeoItem.getId(oldStack) == GeoItem.getId(newStack);
	}

	@Override
	public String textureSuffix(ItemStack stack) {
		return stack.getMaxDamage() - stack.getDamage() <= stack.getMaxDamage() * EXPIRED_REMAINING ? "_expired" : "";
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
