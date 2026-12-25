package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModComponents;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Le Lance-côtes côté serveur : visée, tir et recharge.
 *
 * <p>Chaque tir lance trois {@link RibShardEntity}, de vraies entités : elles ont un temps de vol et une chute.
 *
 * <p>Les noms d'animation sont ceux de player_animations/rib_launcher.json, et le client les reprend pour son
 * geste en première personne.
 */
public final class RibLauncher {
	public static final Identifier AIM = MobInvasion.id("rib_launcher_aim");
	public static final Identifier SHOOT = MobInvasion.id("rib_launcher_shoot");
	public static final Identifier RELOAD = MobInvasion.id("rib_launcher_reload");
	/** Durée de la recharge (1,8 s) : celle de l'animation. */
	private static final int RELOAD_TICKS = 36;
	/** Les bruits du tambour qui sort puis s'enclenche, calés sur l'animation. */
	private static final int DRUM_OUT_TICK = 8;
	private static final int DRUM_IN_TICK = 24;
	private static final int TICKS_PER_SECOND = 20;

	/** La visée en cours (clic droit maintenu). */
	private static final Set<UUID> AIMING = new HashSet<>();
	/** Les recharges en cours : la main qui tient le lance-côtes et le tick serveur du départ. */
	private static final Map<UUID, Reload> RELOADS = new HashMap<>();

	private record Reload(Hand hand, int startTick, RibAmmoItem.Kind kind) {
	}

	private RibLauncher() {
	}

	/** Durée de l'armement complet, en ticks. Concentration l'allonge : c'est le prix de son cône serré. */
	public static int drawTicks(World world, ItemStack launcher) {
		int focus = ModEnchantments.level(world, ModEnchantments.RIBCAGE_FOCUS, launcher);
		double seconds = Balance.RIB_DRAW_SECONDS + focus * Balance.RIB_FOCUS_DRAW_STEP;
		return Math.max(1, (int) Math.round(seconds * TICKS_PER_SECOND));
	}

	/**
	 * Puissance du tir après {@code ticks} de visée, de 0 à 1. Même courbe que l'arc vanilla
	 * ({@code BowItem#getPullProgress}) : elle monte lentement au début, plus vite à la fin.
	 */
	public static float power(float ticks, int drawTicks) {
		float pull = Math.min(1.0F, ticks / drawTicks);
		return (pull * pull + 2 * pull) / 3;
	}

	public static void startAim(ServerPlayerEntity player, Hand hand) {
		AIMING.add(player.getUuid());
		ModNetworking.playAnimation(player, AIM, hand);
	}

	public static boolean isReloading(PlayerEntity player) {
		return RELOADS.containsKey(player.getUuid());
	}

	/**
	 * Recharge (touche R, ou clic droit sur un tambour vide) : elle part si le tambour a de la place ou doit changer
	 * de munition, s'il y a de quoi le remplir et si le joueur n'est pas déjà en train de viser ou de recharger. Elle
	 * se fait sans rien maintenir : le serveur la mène à terme tant que le joueur garde le lance-côtes en main.
	 */
	public static void requestReload(ServerPlayerEntity player) {
		Hand hand = launcherHand(player);
		if (hand == null || isReloading(player) || player.isUsingItem() || Stun.isStunned(player)) {
			return;
		}
		ItemStack stack = player.getStackInHand(hand);
		RibAmmoItem.Kind kind = nextKind(player, stack);
		boolean swap = drumKind(stack) != null && drumKind(stack) != kind;
		if (!swap && RibLauncherItem.drum(stack).size() >= RibLauncherItem.capacity(stack) || !hasAmmo(player, kind)) {
			return;
		}
		RELOADS.put(player.getUuid(), new Reload(hand, player.server.getTicks(), kind));
		ModNetworking.playAnimation(player, RELOAD, hand);
		player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ITEM_CROSSBOW_LOADING_START.value(), SoundCategory.PLAYERS, 0.8F, 0.9F);
	}

	/**
	 * Munition choisie à la roue : on la retient sur l'arme, puis on recharge avec elle. Une recharge en cours vers
	 * une autre munition repart de zéro.
	 */
	public static void select(ServerPlayerEntity player, int ordinal) {
		Hand hand = launcherHand(player);
		RibAmmoItem.Kind kind = RibAmmoItem.Kind.byOrdinal(ordinal);
		if (hand == null || !hasAmmo(player, kind)) {
			return;
		}
		player.getStackInHand(hand).set(ModComponents.RIB_CHOICE, kind.ordinal());
		Reload current = RELOADS.get(player.getUuid());
		if (current != null) {
			if (current.kind() == kind) {
				return;
			}
			RELOADS.remove(player.getUuid());
			ModNetworking.playAnimation(player, RisenAxeWhirl.STOP, current.hand());
		}
		requestReload(player);
	}

	private static Hand launcherHand(PlayerEntity player) {
		return player.getMainHandStack().getItem() instanceof RibLauncherItem ? Hand.MAIN_HAND
				: player.getOffHandStack().getItem() instanceof RibLauncherItem ? Hand.OFF_HAND : null;
	}

	/** Chaque tick serveur : mène la recharge à terme, ou l'annule si le joueur lâche le lance-côtes. */
	public static void tick(ServerPlayerEntity player) {
		// Changer d'objet coupe l'usage sans passer par onStoppedUsing : sans cela, les bras resteraient en visée
		if (AIMING.contains(player.getUuid())
				&& !(player.isUsingItem() && player.getActiveItem().getItem() instanceof RibLauncherItem)) {
			AIMING.remove(player.getUuid());
			ModNetworking.playAnimation(player, RisenAxeWhirl.STOP, Hand.MAIN_HAND);
		}
		Reload reload = RELOADS.get(player.getUuid());
		if (reload == null) {
			return;
		}
		ItemStack stack = player.getStackInHand(reload.hand());
		if (!player.isAlive() || !(stack.getItem() instanceof RibLauncherItem) || player.isUsingItem()
				|| Stun.isStunned(player)) {
			RELOADS.remove(player.getUuid());
			ModNetworking.playAnimation(player, RisenAxeWhirl.STOP, reload.hand());
			return;
		}
		int elapsed = player.server.getTicks() - reload.startTick();
		if (elapsed == DRUM_OUT_TICK) {
			sound(player, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, 0.4F, 1.8F);
		} else if (elapsed == DRUM_IN_TICK) {
			sound(player, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, 0.5F, 1.6F);
		}
		if (elapsed >= RELOAD_TICKS) {
			RELOADS.remove(player.getUuid());
			reload(player, stack, reload.kind());
		}
	}

	public static void forget(UUID player) {
		AIMING.remove(player);
		RELOADS.remove(player);
	}

	/** Le type des éclats déjà dans le tambour, ou null s'il est vide : un tambour n'en contient qu'un seul. */
	private static RibAmmoItem.Kind drumKind(ItemStack launcher) {
		List<Integer> drum = RibLauncherItem.drum(launcher);
		return drum.isEmpty() ? null : RibAmmoItem.Kind.byOrdinal(drum.getFirst());
	}

	/**
	 * Le type qu'aura le tambour après la recharge : la munition choisie à la roue s'il en reste, sinon celle déjà
	 * dans le tambour, sinon la première trouvée. Le client s'en sert aussi pour montrer le bon pendant le geste.
	 */
	public static RibAmmoItem.Kind nextKind(PlayerEntity player, ItemStack launcher) {
		Integer choice = launcher.get(ModComponents.RIB_CHOICE);
		if (choice != null && hasAmmo(player, RibAmmoItem.Kind.byOrdinal(choice))) {
			return RibAmmoItem.Kind.byOrdinal(choice);
		}
		RibAmmoItem.Kind kind = drumKind(launcher);
		if (kind != null) {
			return kind;
		}
		ItemStack ammo = findAmmo(player, null);
		if (ammo != null) {
			return ((RibAmmoItem) ammo.getItem()).kind();
		}
		return choice == null ? RibAmmoItem.Kind.BONE : RibAmmoItem.Kind.byOrdinal(choice);
	}

	/** Il y a de quoi recharger : une munition du bon type ({@code null} : n'importe lequel), ou le créatif. */
	public static boolean hasAmmo(PlayerEntity player, RibAmmoItem.Kind kind) {
		return player.isCreative() || findAmmo(player, kind) != null;
	}

	/** La première munition du type demandé : main secondaire d'abord, puis l'inventaire dans l'ordre. */
	private static ItemStack findAmmo(PlayerEntity player, RibAmmoItem.Kind kind) {
		if (matches(player.getOffHandStack(), kind)) {
			return player.getOffHandStack();
		}
		for (int slot = 0; slot < player.getInventory().size(); slot++) {
			ItemStack stack = player.getInventory().getStack(slot);
			if (matches(stack, kind)) {
				return stack;
			}
		}
		return null;
	}

	private static boolean matches(ItemStack stack, RibAmmoItem.Kind kind) {
		return stack.getItem() instanceof RibAmmoItem ammo && (kind == null || ammo.kind() == kind);
	}

	/** Chaque tick de visée : les sons de l'armement ; un joueur étourdi lâche son arme. */
	public static void usageTick(ServerPlayerEntity player, ItemStack stack, int used) {
		if (Stun.isStunned(player)) {
			player.stopUsingItem();
			return;
		}
		if (used == 1) {
			sound(player, SoundEvents.ITEM_CROSSBOW_LOADING_MIDDLE.value(), 0.7F, 1.2F);
		} else if (used == drawTicks(player.getWorld(), stack)) {
			// Le déclic : le tir est à pleine puissance
			sound(player, SoundEvents.BLOCK_TRIPWIRE_CLICK_ON, 0.6F, 1.8F);
		}
	}

	private static void sound(ServerPlayerEntity player, SoundEvent event, float volume, float pitch) {
		player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), event, SoundCategory.PLAYERS,
				volume, pitch);
	}

	/** La main est relâchée (ou l'usage interrompu) : la visée tire si elle est assez armée, le reste s'annule. */
	public static void stopped(ServerPlayerEntity player, ItemStack stack, int used) {
		if (!AIMING.remove(player.getUuid())) {
			return;
		}
		float power = power(used, drawTicks(player.getWorld(), stack));
		if (power >= Balance.RIB_MIN_POWER && !Stun.isStunned(player) && !RibLauncherItem.drum(stack).isEmpty()) {
			fire(player, stack, power);
		} else {
			ModNetworking.playAnimation(player, RisenAxeWhirl.STOP, player.getActiveHand());
		}
	}

	/**
	 * Remplit le tambour : une munition par cran libre, prise dans l'inventaire (rien n'est pris en créatif). Si le
	 * type change, les éclats restants sont d'abord rendus au joueur.
	 */
	private static void reload(ServerPlayerEntity player, ItemStack launcher, RibAmmoItem.Kind kind) {
		// L'inventaire a pu changer pendant le geste : sans munition, on garde le tambour tel quel
		if (!hasAmmo(player, kind)) {
			return;
		}
		List<Integer> drum = new ArrayList<>(RibLauncherItem.drum(launcher));
		if (drumKind(launcher) != null && drumKind(launcher) != kind) {
			if (!player.isCreative()) {
				player.getInventory().offerOrDrop(new ItemStack(ammoItem(drumKind(launcher)), drum.size()));
			}
			drum.clear();
		}
		int capacity = RibLauncherItem.capacity(launcher);
		while (drum.size() < capacity) {
			ItemStack ammo = findAmmo(player, kind);
			if (ammo != null) {
				if (!player.isCreative()) {
					ammo.decrement(1);
				}
			} else if (!player.isCreative()) {
				break;
			}
			drum.add(kind.ordinal());
		}
		launcher.set(ModComponents.RIB_DRUM, List.copyOf(drum));
		launcher.set(ModComponents.RIB_CHOICE, kind.ordinal());
		player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ITEM_CROSSBOW_LOADING_END.value(), SoundCategory.PLAYERS, 0.8F, 1.0F);
	}

	/** L'objet munition d'un type. */
	public static Item ammoItem(RibAmmoItem.Kind kind) {
		return switch (kind) {
			case BONE -> ModItems.BONE_SHARD;
			case SCRAP -> ModItems.SCRAP_SHARD;
			case COIL -> ModItems.COIL_SHARD;
		};
	}

	/**
	 * Tire le premier cran du tambour : trois éclats en éventail, dans le plan horizontal du regard. La puissance
	 * de l'armement réduit les dégâts, la portée et la chance d'étourdir.
	 */
	private static void fire(ServerPlayerEntity player, ItemStack launcher, float power) {
		List<Integer> drum = new ArrayList<>(RibLauncherItem.drum(launcher));
		RibAmmoItem.Kind kind = RibAmmoItem.Kind.byOrdinal(drum.remove(0));
		launcher.set(ModComponents.RIB_DRUM, List.copyOf(drum));

		ServerWorld world = player.getServerWorld();
		int rangeLevel = ModEnchantments.level(world, ModEnchantments.RIBCAGE_RANGE, launcher);
		int spreadLevel = ModEnchantments.level(world, ModEnchantments.RIBCAGE_SPREAD, launcher);
		int focusLevel = ModEnchantments.level(world, ModEnchantments.RIBCAGE_FOCUS, launcher);
		// Les dégâts baissent entre ces deux distances ; Portée osseuse les repousse toutes les deux
		double falloffStart = Balance.RIB_FALLOFF_START + rangeLevel * Balance.RIB_RANGE_STEP;
		double falloffEnd = Balance.RIB_RANGE + rangeLevel * Balance.RIB_RANGE_STEP;
		// Éventail large : cône plus ouvert, éclats moins forts. Concentration : cône resserré (jamais moins de 2°),
		// éclats plus forts
		double angle = Math.max(2.0, Balance.RIB_SPREAD + spreadLevel * Balance.RIB_SPREAD_STEP
				- focusLevel * Balance.RIB_FOCUS_STEP);
		double damage = Balance.RIB_DAMAGE * (1.0 + (focusLevel - spreadLevel) * Balance.RIB_DAMAGE_STEP) * power;

		double speed = switch (kind) {
			case BONE -> Balance.RIB_SPEED_BONE;
			case SCRAP -> Balance.RIB_SPEED_SCRAP;
			case COIL -> Balance.RIB_SPEED_COIL;
		};
		Set<LivingEntity> stunnedByVolley = new HashSet<>();
		for (int pellet = -1; pellet <= 1; pellet++) {
			Vec3d direction = Vec3d.fromPolar(player.getPitch(), player.getHeadYaw() + (float) (pellet * angle));
			RibShardEntity shard = new RibShardEntity(world, player, kind);
			shard.arm((float) damage, Balance.RIB_STUN_CHANCE * power, falloffStart, falloffEnd, stunnedByVolley);
			// Un tir peu armé part plus lentement, donc tombe plus tôt
			shard.setVelocity(direction.multiply(speed * (0.35 + 0.65 * power)));
			world.spawnEntity(shard);
		}

		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SKELETON_SHOOT,
				SoundCategory.PLAYERS, 1.0F, 1.5F);
		launcher.damage(Balance.RIB_WEAR, player, LivingEntity.getSlotForHand(player.getActiveHand()));
		player.getItemCooldownManager().set(launcher.getItem(),
				(int) Math.round(Balance.RIB_COOLDOWN_SECONDS * TICKS_PER_SECOND));
		ModNetworking.playAnimation(player, SHOOT, player.getActiveHand());
	}

	static boolean canHit(PlayerEntity player, LivingEntity target) {
		return target != player && target.isAlive() && !target.isSpectator() && !(target instanceof ArmorStandEntity)
				&& target != player.getVehicle()
				&& !(target instanceof TameableEntity pet && pet.isOwner(player))
				&& !(target instanceof PlayerEntity other && !player.shouldDamagePlayer(other));
	}
}
