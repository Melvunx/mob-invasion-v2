package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModComponents;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.registry.ModNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Le Lance-côtes côté serveur : visée, tir et recharge.
 *
 * <p>Les éclats sont tirés en <b>hitscan</b> (un rayon par éclat, instantané) plutôt qu'avec une entité
 * projectile : à ces portées (une douzaine de blocs), la trajectoire ne se voit pas, et il n'y a ainsi ni
 * entité, ni moteur de rendu, ni synchronisation à écrire. Une traînée de particules montre le tir.
 *
 * <p>Les noms d'animation sont ceux de player_animations/rib_launcher.json, et le client les reprend pour son
 * geste en première personne.
 */
public final class RibLauncher {
	public static final Identifier AIM = MobInvasion.id("rib_launcher_aim");
	public static final Identifier SHOOT = MobInvasion.id("rib_launcher_shoot");
	public static final Identifier RELOAD = MobInvasion.id("rib_launcher_reload");
	/** Visée minimale avant que le relâchement tire : évite un tir par simple clic. */
	private static final int MIN_AIM_TICKS = 5;
	/** Durée de la recharge (1,8 s) : celle de l'animation. */
	private static final int RELOAD_TICKS = 36;
	private static final int TICKS_PER_SECOND = 20;
	private static final double PARTICLE_STEP = 0.6;

	/** La visée en cours (clic droit maintenu). */
	private static final Set<UUID> AIMING = new HashSet<>();
	/** Les recharges en cours : la main qui tient le lance-côtes et le tick serveur du départ. */
	private static final Map<UUID, Reload> RELOADS = new HashMap<>();

	private record Reload(Hand hand, int startTick) {
	}

	private RibLauncher() {
	}

	public static void startAim(ServerPlayerEntity player, Hand hand) {
		AIMING.add(player.getUuid());
		ModNetworking.playAnimation(player, AIM, hand);
	}

	public static boolean isReloading(PlayerEntity player) {
		return RELOADS.containsKey(player.getUuid());
	}

	/**
	 * Touche de recharge : lance la recharge si le tambour a de la place, s'il y a de quoi le remplir et si le
	 * joueur n'est pas déjà en train de viser ou de recharger. Elle se fait sans rien maintenir : le serveur la
	 * mène à terme tant que le joueur garde le lance-côtes en main.
	 */
	public static void requestReload(ServerPlayerEntity player) {
		Hand hand = player.getMainHandStack().getItem() instanceof RibLauncherItem ? Hand.MAIN_HAND
				: player.getOffHandStack().getItem() instanceof RibLauncherItem ? Hand.OFF_HAND : null;
		if (hand == null || isReloading(player) || player.isUsingItem() || Stun.isStunned(player)) {
			return;
		}
		ItemStack stack = player.getStackInHand(hand);
		if (RibLauncherItem.drum(stack).size() >= RibLauncherItem.capacity(stack) || !hasAmmo(player)) {
			return;
		}
		RELOADS.put(player.getUuid(), new Reload(hand, player.server.getTicks()));
		ModNetworking.playAnimation(player, RELOAD, hand);
		player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ITEM_CROSSBOW_LOADING_START.value(), SoundCategory.PLAYERS, 0.8F, 0.9F);
	}

	/** Chaque tick serveur : mène la recharge à terme, ou l'annule si le joueur lâche le lance-côtes. */
	public static void tick(ServerPlayerEntity player) {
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
		if (player.server.getTicks() - reload.startTick() >= RELOAD_TICKS) {
			RELOADS.remove(player.getUuid());
			reload(player, stack);
		}
	}

	public static void forget(UUID player) {
		AIMING.remove(player);
		RELOADS.remove(player);
	}

	/** Il y a de quoi recharger : une munition dans l'inventaire, ou le créatif. */
	public static boolean hasAmmo(PlayerEntity player) {
		return player.isCreative() || findAmmo(player) != null;
	}

	/** La première munition : main secondaire d'abord, puis l'inventaire dans l'ordre. */
	private static ItemStack findAmmo(PlayerEntity player) {
		if (player.getOffHandStack().getItem() instanceof RibAmmoItem) {
			return player.getOffHandStack();
		}
		for (int slot = 0; slot < player.getInventory().size(); slot++) {
			ItemStack stack = player.getInventory().getStack(slot);
			if (stack.getItem() instanceof RibAmmoItem) {
				return stack;
			}
		}
		return null;
	}

	/** Chaque tick de visée : un joueur étourdi lâche son arme. */
	public static void usageTick(ServerPlayerEntity player, ItemStack stack, int used) {
		if (Stun.isStunned(player)) {
			player.stopUsingItem();
		}
	}

	/** La main est relâchée (ou l'usage interrompu) : la visée tire si elle a duré assez, le reste s'annule. */
	public static void stopped(ServerPlayerEntity player, ItemStack stack, int used) {
		if (!AIMING.remove(player.getUuid())) {
			return;
		}
		if (used >= MIN_AIM_TICKS && !Stun.isStunned(player) && !RibLauncherItem.drum(stack).isEmpty()) {
			fire(player, stack);
		} else {
			ModNetworking.playAnimation(player, RisenAxeWhirl.STOP, player.getActiveHand());
		}
	}

	/** Remplit le tambour : une munition par cran libre, prise dans l'inventaire (rien n'est pris en créatif). */
	private static void reload(ServerPlayerEntity player, ItemStack launcher) {
		List<Integer> drum = new ArrayList<>(RibLauncherItem.drum(launcher));
		int capacity = RibLauncherItem.capacity(launcher);
		while (drum.size() < capacity) {
			ItemStack ammo = findAmmo(player);
			if (ammo != null) {
				drum.add(((RibAmmoItem) ammo.getItem()).kind().ordinal());
				if (!player.isCreative()) {
					ammo.decrement(1);
				}
			} else if (player.isCreative()) {
				drum.add(RibAmmoItem.Kind.BONE.ordinal());
			} else {
				break;
			}
		}
		launcher.set(ModComponents.RIB_DRUM, List.copyOf(drum));
		player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ITEM_CROSSBOW_LOADING_END.value(), SoundCategory.PLAYERS, 0.8F, 1.0F);
	}

	/** Tire le premier cran du tambour : trois éclats en éventail, dans le plan horizontal du regard. */
	private static void fire(ServerPlayerEntity player, ItemStack launcher) {
		List<Integer> drum = new ArrayList<>(RibLauncherItem.drum(launcher));
		RibAmmoItem.Kind kind = RibAmmoItem.Kind.byOrdinal(drum.remove(0));
		launcher.set(ModComponents.RIB_DRUM, List.copyOf(drum));

		ServerWorld world = player.getServerWorld();
		ModConfig config = ModConfig.get();
		int rangeLevel = ModEnchantments.level(world, ModEnchantments.RIBCAGE_RANGE, launcher);
		int spreadLevel = ModEnchantments.level(world, ModEnchantments.RIBCAGE_SPREAD, launcher);
		int focusLevel = ModEnchantments.level(world, ModEnchantments.RIBCAGE_FOCUS, launcher);
		double range = config.ribRange() + rangeLevel * config.ribRangeStep();
		// Éventail large : cône plus ouvert, éclats moins forts. Concentration : cône resserré (jamais moins de 2°),
		// éclats plus forts
		double angle = Math.max(2.0, config.ribSpread() + (spreadLevel - focusLevel) * config.ribSpreadStep());
		double damage = config.ribDamage() * (1.0 + (focusLevel - spreadLevel) * config.ribDamageStep());

		DamageSource source = player.getDamageSources().playerAttack(player);
		Vec3d eye = player.getEyePos();
		for (int pellet = -1; pellet <= 1; pellet++) {
			Vec3d direction = Vec3d.fromPolar(player.getPitch(), player.getHeadYaw() + (float) (pellet * angle));
			shootRay(player, world, eye, direction, range, kind, (float) damage, source, config);
		}

		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SKELETON_SHOOT,
				SoundCategory.PLAYERS, 1.0F, 1.5F);
		launcher.damage(config.ribWear(), player, LivingEntity.getSlotForHand(player.getActiveHand()));
		player.getItemCooldownManager().set(launcher.getItem(),
				(int) Math.round(config.ribCooldownSeconds() * TICKS_PER_SECOND));
		ModNetworking.playAnimation(player, SHOOT, player.getActiveHand());
	}

	/** Un éclat : il s'arrête au premier bloc ; l'os et la bobine touchent la première cible, la ferraille toutes. */
	private static void shootRay(ServerPlayerEntity player, ServerWorld world, Vec3d eye, Vec3d direction, double range,
								 RibAmmoItem.Kind kind, float damage, DamageSource source, ModConfig config) {
		Vec3d end = eye.add(direction.multiply(range));
		var block = world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.COLLIDER,
				RaycastContext.FluidHandling.NONE, player));
		if (block.getType() != HitResult.Type.MISS) {
			end = block.getPos();
		}
		Vec3d rayEnd = end;
		List<LivingEntity> hits = new ArrayList<>();
		List<Double> distances = new ArrayList<>();
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class,
				new Box(eye, rayEnd).expand(1.0), candidate -> canHit(player, candidate))) {
			Optional<Vec3d> hit = target.getBoundingBox().expand(0.15).raycast(eye, rayEnd);
			if (hit.isPresent()) {
				hits.add(target);
				distances.add(hit.get().squaredDistanceTo(eye));
			}
		}
		List<LivingEntity> ordered = hits.stream()
				.sorted(Comparator.comparingDouble(target -> distances.get(hits.indexOf(target)))).toList();
		for (LivingEntity target : ordered) {
			// Trois éclats peuvent toucher la même cible à bout portant : l'invulnérabilité de vanilla n'en annule aucun
			target.timeUntilRegen = 0;
			if (target.damage(source, damage)) {
				player.onAttacking(target);
				if (kind == RibAmmoItem.Kind.COIL) {
					Stun.tryApply(target, config.ribStunChance(), 0, player);
				}
			}
			if (kind != RibAmmoItem.Kind.SCRAP) {
				// Seul l'éclat de ferraille continue sa route : l'os et la bobine s'arrêtent là
				rayEnd = target.getBoundingBox().expand(0.15).raycast(eye, rayEnd).orElse(rayEnd);
				break;
			}
		}
		trail(world, eye, rayEnd, kind);
	}

	/** Traînée de petits éclats, aux couleurs de la munition. */
	private static void trail(ServerWorld world, Vec3d from, Vec3d to, RibAmmoItem.Kind kind) {
		Item shard = switch (kind) {
			case BONE -> ModItems.BONE_SHARD;
			case SCRAP -> ModItems.SCRAP_SHARD;
			case COIL -> ModItems.COIL_SHARD;
		};
		ItemStackParticleEffect effect = new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(shard));
		Vec3d step = to.subtract(from);
		double length = step.length();
		for (double d = 1.0; d < length; d += PARTICLE_STEP) {
			Vec3d at = from.add(step.multiply(d / length));
			world.spawnParticles(effect, at.x, at.y, at.z, 1, 0.02, 0.02, 0.02, 0.0);
		}
	}

	private static boolean canHit(PlayerEntity player, LivingEntity target) {
		return target != player && target.isAlive() && !target.isSpectator() && !(target instanceof ArmorStandEntity)
				&& target != player.getVehicle()
				&& !(target instanceof TameableEntity pet && pet.isOwner(player))
				&& !(target instanceof PlayerEntity other && !player.shouldDamagePlayer(other));
	}
}
