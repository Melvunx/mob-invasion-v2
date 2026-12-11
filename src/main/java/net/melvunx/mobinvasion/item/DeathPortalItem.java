package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.travel.DeathPortalLaunch;
import net.melvunx.mobinvasion.travel.Delayed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Portail de point de mort : une montre qui ouvre un portail à sens unique vers le dernier lieu de mort du joueur,
 * dans un délai maximum après la mort. Usage unique.
 * <p>
 * Le portail s'ouvre à 0,5 s de l'animation « use » et l'objet n'est consommé qu'à 1,2 s, quand elle finit : jusque-là
 * il reste dans la main, pour qu'on la voie jouer.
 */
public class DeathPortalItem extends Item implements GeoItem, ItemTextureState {
	public static final String TOOLTIP_KEY = "item.mob-invasion.death_portal.tooltip";
	public static final String NO_RECENT_DEATH_KEY = "message.mob-invasion.death_portal.no_recent_death";
	public static final String NO_ARRIVAL_KEY = "message.mob-invasion.death_portal.no_arrival";

	/** État de la montre, qui décide de son animation et de sa texture. */
	public enum State {
		/** Aucune mort, ou délai dépassé : la montre est éteinte. */
		EXPIRED("idle", "_expired"),
		READY("ready", ""),
		/** Il reste peu de temps. */
		URGENT("urgent", "");

		private final String animation;
		private final String textureSuffix;

		State(String animation, String textureSuffix) {
			this.animation = animation;
			this.textureSuffix = textureSuffix;
		}
	}

	private static final String MAIN = "main";
	private static final String ACTION = "action";
	private static final String USE_TRIGGER = "use";
	private static final String PREFIX = "animation.death_portal.";
	private static final int TRANSITION_TICKS = 10;
	/** Instants de l'animation « use » (1,2 s) : choix A de Melvin. */
	private static final int OPEN_TICKS = 10;
	private static final int CONSUME_TICKS = 24;

	/** Objets en cours d'utilisation (par identifiant GeckoLib) : un second clic ne doit pas rouvrir un portail. */
	private static final Set<Long> USING = new HashSet<>();

	private static Supplier<State> clientState = () -> State.EXPIRED;
	private static BiConsumer<DeathPortalItem, Consumer<GeoRenderProvider>> renderers = (item, consumer) -> {
	};

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public DeathPortalItem(Settings settings) {
		super(settings);
		// Nécessaire pour que le serveur puisse déclencher « use » chez les clients
		SingletonGeoAnimatable.registerSyncedAnimatable(this);
	}

	/** Appelée une fois par le client : lui seul reçoit le temps restant et sait quel rendu utiliser. */
	public static void setClientHooks(Supplier<State> stateSource,
									  BiConsumer<DeathPortalItem, Consumer<GeoRenderProvider>> rendererSource) {
		clientState = stateSource;
		renderers = rendererSource;
	}

	public static void clear() {
		USING.clear();
	}

	@Override
	public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
		renderers.accept(this, consumer);
	}

	@Override
	public String textureSuffix(ItemStack stack) {
		return clientState.get().textureSuffix;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, MAIN, TRANSITION_TICKS,
				state -> state.setAndContinue(RawAnimation.begin().thenLoop(PREFIX + clientState.get().animation))));
		// Sans fondu : le geste doit commencer à l'instant du clic
		controllers.add(new AnimationController<>(this, ACTION, 0, state -> PlayState.STOP)
				.triggerableAnim(USE_TRIGGER, RawAnimation.begin().thenPlay(PREFIX + USE_TRIGGER)));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}

	/** Un identifiant par objet : sans lui, l'animation d'usage se jouerait sur tous les exemplaires. */
	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		if (world instanceof ServerWorld serverWorld) {
			GeoItem.getOrAssignId(stack, serverWorld);
		}
	}

	/** Méthode Fabric : sans cela, tout changement de la pile relancerait l'animation de changement d'objet. */
	@Override
	public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
		return !oldStack.isOf(newStack.getItem());
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.success(stack, world.isClient());
		}
		ServerWorld serverWorld = player.getServerWorld();
		long id = GeoItem.getOrAssignId(stack, serverWorld);
		if (USING.contains(id)) {
			return TypedActionResult.fail(stack);
		}
		DeathPortalLaunch.Check check = DeathPortalLaunch.prepare(player);
		if (check.refusal() != null) {
			player.sendMessage(Text.translatable(check.refusal()).formatted(Formatting.RED), true);
			player.playSoundToPlayer(SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.6F, 1.4F);
			return TypedActionResult.fail(stack);
		}
		USING.add(id);
		triggerAnim(player, id, ACTION, USE_TRIGGER);
		boolean[] opened = {false};
		Delayed.run(serverWorld, OPEN_TICKS, () -> {
			// Le joueur peut être mort ou parti pendant la demi-seconde d'animation
			if (player.isAlive() && !player.isRemoved()) {
				DeathPortalLaunch.open(player, check.plan());
				opened[0] = true;
			}
		});
		Delayed.run(serverWorld, CONSUME_TICKS, () -> {
			USING.remove(id);
			if (opened[0] && !player.isCreative()) {
				consume(player, id);
			}
		});
		return TypedActionResult.success(stack);
	}

	/**
	 * Retire l'objet utilisé, où qu'il soit allé pendant l'animation : inventaire, curseur ou au sol. On le cherche par
	 * son identifiant, pas par sa main : le joueur a pu le déplacer.
	 */
	private void consume(ServerPlayerEntity player, long id) {
		for (ItemStack candidate : player.getInventory().main) {
			if (isUsed(candidate, id)) {
				candidate.decrement(1);
				return;
			}
		}
		for (ItemStack candidate : List.of(player.getOffHandStack(), player.currentScreenHandler.getCursorStack())) {
			if (isUsed(candidate, id)) {
				candidate.decrement(1);
				return;
			}
		}
		for (ItemEntity dropped : player.getWorld().getEntitiesByClass(ItemEntity.class,
				player.getBoundingBox().expand(8), entity -> isUsed(entity.getStack(), id))) {
			dropped.discard();
			return;
		}
	}

	private boolean isUsed(ItemStack stack, long id) {
		return stack.isOf(this) && GeoItem.getId(stack) == id;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
