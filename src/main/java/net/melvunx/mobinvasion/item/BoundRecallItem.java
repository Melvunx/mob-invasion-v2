package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModComponents;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.travel.BoundMark;
import net.melvunx.mobinvasion.travel.LinkedPortalEntity;
import net.melvunx.mobinvasion.travel.TeleportCheck;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Rappel lié : sneak + clic droit enregistre un lieu, clic droit ouvre un portail à ses pieds et un autre au lieu
 * enregistré (même dimension). Les deux restent ouverts quelques secondes et se traversent dans les deux sens.
 * Chaque ouverture consomme un fragment de portail stocké dans l'objet et un point de durabilité ; on les y charge en cliquant avec un
 * fragment sur l'objet dans l'inventaire.
 */
public class BoundRecallItem extends Item implements GeoItem {
	public static final String TOOLTIP_KEY = "item.mob-invasion.bound_recall.tooltip";
	public static final String MARK_KEY = "tooltip.mob-invasion.bound_recall.mark";
	public static final String NO_MARK_KEY = "tooltip.mob-invasion.bound_recall.no_mark";
	public static final String FUEL_KEY = "tooltip.mob-invasion.bound_recall.fuel";
	public static final String MARKED_MESSAGE_KEY = "message.mob-invasion.bound_recall.marked";
	public static final String NO_MARK_MESSAGE_KEY = "message.mob-invasion.bound_recall.no_mark";
	public static final String WRONG_DIMENSION_KEY = "message.mob-invasion.bound_recall.wrong_dimension";
	public static final String NO_FUEL_KEY = "message.mob-invasion.bound_recall.no_fuel";
	public static final String NO_ROOM_HERE_KEY = "message.mob-invasion.bound_recall.no_room_here";
	public static final String NO_ROOM_TARGET_KEY = "message.mob-invasion.bound_recall.no_room_target";
	public static final String OPENED_KEY = "message.mob-invasion.bound_recall.opened";

	/**
	 * Durabilité : un point par ouverture. C'est une constante et non une option de config, parce que la
	 * durabilité est fixée à l'enregistrement de l'objet, avant que la config ne soit lue.
	 */
	public static final int DURABILITY = 300;
	/** Enchantabilité : sans elle (0 par défaut), la table d'enchantement n'offre rien. 15 = fer. */
	private static final int ENCHANTABILITY = 15;
	private static final int TICKS_PER_SECOND = 20;
	private static final int TICKET_LEVEL = 3;

	private static BiConsumer<BoundRecallItem, Consumer<GeoRenderProvider>> renderers = (item, consumer) -> {
	};

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public BoundRecallItem(Settings settings) {
		super(settings);
	}

	/** Appelée une fois par le client : cette classe tourne aussi sur serveur, le rendu vient du client. */
	public static void setClientRenderer(BiConsumer<BoundRecallItem, Consumer<GeoRenderProvider>> source) {
		renderers = source;
	}

	@Override
	public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
		renderers.accept(this, consumer);
	}

	/** Mêmes interférences que les balises ; au repos, l'animation « idle » ne bouge pas. */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(BeaconItem.signalController(this));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}

	public static int fuel(ItemStack stack) {
		return stack.getOrDefault(ModComponents.BOUND_FUEL, 0);
	}

	/** Fragments stockables : base + un palier par niveau de Capacité dimensionnelle. */
	public static int fuelCapacity(ItemStack stack) {
		ModConfig config = ModConfig.get();
		return config.boundRecallFuelCapacity() + config.boundRecallCapacityStep()
				* ModEnchantments.level(ModEnchantments.DIMENSIONAL_CAPACITY, stack);
	}

	@Override
	public int getEnchantability() {
		return ENCHANTABILITY;
	}

	/** Secondes d'ouverture : base + un palier par niveau de Persistance dimensionnelle. */
	public static int openSeconds(World world, ItemStack stack) {
		ModConfig config = ModConfig.get();
		return config.boundRecallOpenSeconds() + config.boundRecallPersistenceStepSeconds()
				* ModEnchantments.level(world, ModEnchantments.DIMENSIONAL_PERSISTENCE, stack);
	}

	/** Secondes de recharge : base moins un palier par niveau d'Efficacité dimensionnelle, jamais négative. */
	public static int cooldownSeconds(World world, ItemStack stack) {
		ModConfig config = ModConfig.get();
		int seconds = config.boundRecallCooldownSeconds() - config.boundRecallEfficiencyStepSeconds()
				* ModEnchantments.level(world, ModEnchantments.DIMENSIONAL_EFFICIENCY, stack);
		return Math.max(0, seconds);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		// Seul le serveur connaît les cibles des mobs, les chunks et l'état du monde
		if (!(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.success(stack, world.isClient());
		}
		if (player.isSneaking()) {
			mark(stack, player);
			return TypedActionResult.success(stack);
		}
		return open(stack, player, hand) ? TypedActionResult.success(stack) : TypedActionResult.fail(stack);
	}

	private void mark(ItemStack stack, ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		BlockPos pos = player.getBlockPos();
		stack.set(ModComponents.BOUND_MARK, new BoundMark(GlobalPos.create(world.getRegistryKey(), pos), player.getYaw()));
		player.sendMessage(Text.translatable(MARKED_MESSAGE_KEY, pos.getX(), pos.getY(), pos.getZ()), true);
		player.playSoundToPlayer(SoundEvents.ITEM_LODESTONE_COMPASS_LOCK, SoundCategory.PLAYERS, 0.6F, 1.0F);
	}

	private boolean open(ItemStack stack, ServerPlayerEntity player, Hand hand) {
		ServerWorld world = player.getServerWorld();
		BoundMark mark = stack.get(ModComponents.BOUND_MARK);
		if (mark == null) {
			return refuse(player, Text.translatable(NO_MARK_MESSAGE_KEY));
		}
		if (!mark.pos().dimension().equals(world.getRegistryKey())) {
			return refuse(player, Text.translatable(WRONG_DIMENSION_KEY));
		}
		TeleportCheck.Result check = TeleportCheck.outOfCombat(player);
		if (check != TeleportCheck.Result.ALLOWED) {
			return refuse(player, Text.translatable(check.translationKey()));
		}
		boolean free = player.isCreative();
		if (!free && fuel(stack) <= 0) {
			return refuse(player, Text.translatable(NO_FUEL_KEY));
		}

		// Départ : le portail s'ouvre devant le joueur, face à lui ; l'on en ressort à l'endroit où il se tient
		Vec3d here = player.getPos();
		float hereYaw = player.getYaw() + 180.0F;
		Vec3d hereFront = Vec3d.fromPolar(0, hereYaw);
		Vec3d hereExit = here;
		Vec3d herePortal = hereExit.subtract(hereFront.multiply(LinkedPortalEntity.EXIT_DISTANCE));
		if (!LinkedPortalEntity.hasRoom(world, herePortal)) {
			return refuse(player, Text.translatable(NO_ROOM_HERE_KEY));
		}

		// Arrivée : on ressort exactement sur le bloc enregistré, face au côté où l'on regardait alors
		BlockPos target = mark.pos().pos();
		Vec3d targetExit = Vec3d.ofBottomCenter(target);
		Vec3d targetFront = Vec3d.fromPolar(0, mark.yaw());
		Vec3d targetPortal = targetExit.subtract(targetFront.multiply(LinkedPortalEntity.EXIT_DISTANCE));
		// Le lieu est peut-être dans un chunk non chargé : on le charge et on le garde le temps de l'ouverture
		world.getChunkManager().addTicket(ChunkTicketType.PORTAL, world.getChunk(target).getPos(), TICKET_LEVEL, target);
		if (!LinkedPortalEntity.hasRoom(world, targetPortal) || !LinkedPortalEntity.hasRoom(world, targetExit)) {
			return refuse(player, Text.translatable(NO_ROOM_TARGET_KEY));
		}

		int openSeconds = openSeconds(world, stack);
		long expire = world.getTime() + (long) openSeconds * TICKS_PER_SECOND;
		LinkedPortalEntity start = LinkedPortalEntity.spawn(world, herePortal, hereYaw, expire);
		LinkedPortalEntity end = LinkedPortalEntity.spawn(world, targetPortal, mark.yaw(), expire);
		LinkedPortalEntity.link(start, end);

		if (!free) {
			stack.set(ModComponents.BOUND_FUEL, fuel(stack) - 1);
		}
		// La recharge est lue avant l'usure : si l'objet casse, la pile est vide et ses enchantements aussi
		int cooldownTicks = cooldownSeconds(world, stack) * TICKS_PER_SECOND;
		player.getItemCooldownManager().set(this, cooldownTicks);
		// Un point par ouverture ; Solidité s'applique d'elle-même, et le créatif n'use rien
		stack.damage(1, player, LivingEntity.getSlotForHand(hand));
		world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.PLAYERS, 0.4F, 1.6F);
		player.sendMessage(Text.translatable(OPENED_KEY, openSeconds), true);
		return true;
	}

	private static boolean refuse(ServerPlayerEntity player, Text message) {
		player.sendMessage(message.copy().formatted(Formatting.RED), true);
		player.playSoundToPlayer(SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.6F, 1.4F);
		return false;
	}

	/** Clic droit avec des fragments sur l'objet, dans l'inventaire : ils sont stockés comme carburant. */
	@Override
	public boolean onClicked(ItemStack stack, ItemStack cursor, Slot slot, ClickType clickType, PlayerEntity player,
							 StackReference cursorReference) {
		if (clickType != ClickType.RIGHT || !cursor.isOf(ModItems.PORTAL_SHARD) || !slot.canTakePartial(player)) {
			return false;
		}
		int moved = Math.min(fuelCapacity(stack) - fuel(stack), cursor.getCount());
		if (moved <= 0) {
			return false;
		}
		stack.set(ModComponents.BOUND_FUEL, fuel(stack) + moved);
		cursor.decrement(moved);
		player.playSound(SoundEvents.ITEM_BUNDLE_INSERT, 0.8F, 1.0F);
		return true;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		BoundMark mark = stack.get(ModComponents.BOUND_MARK);
		if (mark == null) {
			tooltip.add(Text.translatable(NO_MARK_KEY).formatted(Formatting.GRAY));
		} else {
			BlockPos pos = mark.pos().pos();
			tooltip.add(Text.translatable(MARK_KEY, pos.getX(), pos.getY(), pos.getZ(),
					mark.pos().dimension().getValue().toString()).formatted(Formatting.YELLOW));
		}
		tooltip.add(Text.translatable(FUEL_KEY, fuel(stack), fuelCapacity(stack)).formatted(Formatting.GOLD));
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
