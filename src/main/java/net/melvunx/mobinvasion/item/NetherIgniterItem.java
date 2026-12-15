package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.melvunx.mobinvasion.travel.NetherIgniterLaunch;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Allumeur du Nether : ouvre un portail violet à sens unique vers l'autre dimension (Overworld ↔ Nether).
 * Un point de durabilité par portail, puis un temps de recharge que réduit Efficacité dimensionnelle.
 */
public class NetherIgniterItem extends Item implements GeoItem {
	public static final String TOOLTIP_KEY = "item.mob-invasion.nether_igniter.tooltip";
	public static final String WRONG_DIMENSION_KEY = "message.mob-invasion.nether_igniter.wrong_dimension";
	public static final String NO_ROOM_KEY = "message.mob-invasion.nether_igniter.no_room";
	public static final String NO_ARRIVAL_KEY = "message.mob-invasion.nether_igniter.no_arrival";
	/** Constante et non option : la durabilité est fixée avant la lecture de la config. */
	public static final int DURABILITY = 64;

	private static final int ENCHANTABILITY = 15;
	private static final int TICKS_PER_SECOND = 20;
	private static final String CONTROLLER = "main";
	private static final String USE_TRIGGER = "use";
	private static final int TRANSITION_TICKS = 3;
	private static final String PREFIX = "animation.nether_igniter.";

	/** Geste du joueur à l'ouverture (assets/mob-invasion/player_animations/). */
	private static final Identifier CAST_ANIMATION = MobInvasion.id("nether_igniter_cast");

	private static BooleanSupplier recharging = () -> false;
	private static Supplier<BeaconSignal> signal = () -> BeaconSignal.IDLE;
	private static BiConsumer<NetherIgniterItem, Consumer<GeoRenderProvider>> renderers = (item, consumer) -> {
	};

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public NetherIgniterItem(Settings settings) {
		super(settings);
		// Nécessaire pour que le serveur puisse déclencher « use » chez les clients
		SingletonGeoAnimatable.registerSyncedAnimatable(this);
	}

	/** Appelée une fois par le client : la recharge, les portails proches et le rendu ne sont connus que de lui. */
	public static void setClientHooks(BooleanSupplier rechargingSource, Supplier<BeaconSignal> signalSource,
									  BiConsumer<NetherIgniterItem, Consumer<GeoRenderProvider>> rendererSource) {
		recharging = rechargingSource;
		signal = signalSource;
		renderers = rendererSource;
	}

	@Override
	public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
		renderers.accept(this, consumer);
	}

	/** Priorité : « use » (déclenchée, elle passe devant), puis recharge, interférences et repos. */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, CONTROLLER, TRANSITION_TICKS, state -> {
			String name = recharging.getAsBoolean() ? "recharge" : signal.get().animation();
			return state.setAndContinue(RawAnimation.begin().thenLoop(PREFIX + name));
		}).triggerableAnim(USE_TRIGGER, RawAnimation.begin().thenPlay(PREFIX + USE_TRIGGER)));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}

	/** Méthode Fabric (ajoutée à tout Item). Sans cela, l'usure relancerait l'animation de changement d'objet à chaque usage. */
	@Override
	public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
		return !oldStack.isOf(newStack.getItem());
	}

	@Override
	public int getEnchantability() {
		return ENCHANTABILITY;
	}

	public static int cooldownSeconds(World world, ItemStack stack) {
		ModConfig config = ModConfig.get();
		int seconds = config.netherIgniterCooldownSeconds() - config.netherIgniterEfficiencyStepSeconds()
				* ModEnchantments.level(world, ModEnchantments.DIMENSIONAL_EFFICIENCY, stack);
		return Math.max(0, seconds);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.consume(stack);
		}
		String refusal = NetherIgniterLaunch.prepare(player);
		if (refusal != null) {
			player.sendMessage(Text.translatable(refusal).formatted(Formatting.RED), true);
			player.playSoundToPlayer(SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.6F, 1.4F);
			return TypedActionResult.fail(stack);
		}
		triggerAnim(player, GeoItem.getOrAssignId(stack, player.getServerWorld()), CONTROLLER, USE_TRIGGER);
		ModNetworking.playAnimation(player, CAST_ANIMATION, hand);
		// La recharge est lue avant l'usure : si l'objet casse, ses enchantements disparaissent avec lui
		player.getItemCooldownManager().set(this, cooldownSeconds(world, stack) * TICKS_PER_SECOND);
		stack.damage(1, player, LivingEntity.getSlotForHand(hand));
		world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.PLAYERS, 1.0F, 0.8F);
		// « consume » et non « success » : le coup de bras vanilla se mélangerait au geste
		return TypedActionResult.consume(stack);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
