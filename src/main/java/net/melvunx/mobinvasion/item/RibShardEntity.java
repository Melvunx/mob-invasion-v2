package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Un éclat en vol. Son type est celui de l'objet qu'il affiche (déjà synchronisé par vanilla) : os et bobine
 * se plantent dans la première cible, la ferraille en traverse quelques-unes en y laissant une marque.
 * Dans un bloc, l'éclat reste planté un moment.
 *
 * <p>Les cibles sont cherchées ici et non par vanilla, pour deux raisons : vanilla n'en touche qu'une par tick, et
 * il manque une cible dont la boîte contient déjà le point de départ (tir à bout portant).
 */
public class RibShardEntity extends ThrownItemEntity {
	/** Marge autour de la boîte d'une cible, en blocs. */
	private static final double MARGIN = 0.15;
	private static final int MAX_AGE = 60;
	/** Planté dans un bloc, l'éclat est placé un peu avant la face touchée, sinon il serait éclairé de l'intérieur. */
	public static final double STUCK_BACK = 0.05;
	/** Sens de l'éclat planté dans un bloc ; nul tant qu'il vole. */
	private static final TrackedData<Vector3f> STUCK =
			DataTracker.registerData(RibShardEntity.class, TrackedDataHandlerRegistry.VECTOR3F);

	private float damage;
	private double stunChance;
	private double falloffStart;
	private double falloffEnd;
	private double travelled;
	private int pierced;
	/** Cibles étourdies par la salve, partagées entre ses trois éclats : le bonus ne vaut que pour les tirs suivants. */
	private Set<LivingEntity> stunnedByVolley = new HashSet<>();
	/** Chemin parcouru depuis la dernière particule de la traînée (client). */
	private double sinceTrail;
	private int stuckTicks;
	private BlockPos stuckBlock;
	private BlockState stuckState;
	private final Set<Integer> alreadyHit = new HashSet<>();

	public RibShardEntity(EntityType<? extends RibShardEntity> type, World world) {
		super(type, world);
	}

	public RibShardEntity(World world, LivingEntity owner, RibAmmoItem.Kind kind) {
		super(ModEntities.RIB_SHARD, owner, world);
		setItem(new ItemStack(item(kind)));
	}

	/** @param damage dégâts de près ; {@code falloffStart} à {@code falloffEnd} : la distance où ils baissent */
	public void arm(float damage, double stunChance, double falloffStart, double falloffEnd,
			Set<LivingEntity> stunnedByVolley) {
		this.stunnedByVolley = stunnedByVolley;
		this.damage = damage;
		this.stunChance = stunChance;
		this.falloffStart = falloffStart;
		this.falloffEnd = falloffEnd;
	}

	private static Item item(RibAmmoItem.Kind kind) {
		return switch (kind) {
			case BONE -> ModItems.BONE_SHARD;
			case SCRAP -> ModItems.SCRAP_SHARD;
			case COIL -> ModItems.COIL_SHARD;
		};
	}

	private RibAmmoItem.Kind kind() {
		return getStack().getItem() instanceof RibAmmoItem ammo ? ammo.kind() : RibAmmoItem.Kind.BONE;
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.BONE_SHARD;
	}

	/** Chute par tick, en blocs : lue des deux côtés, le client prédit la même courbe que le serveur. */
	@Override
	protected double getGravity() {
		ModConfig config = ModConfig.get();
		return switch (kind()) {
			case BONE -> config.ribGravityBone();
			case SCRAP -> config.ribGravityScrap();
			case COIL -> config.ribGravityCoil();
		};
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(STUCK, new Vector3f());
	}

	public boolean isStuck() {
		return dataTracker.get(STUCK).lengthSquared() > 0;
	}

	public Vec3d stuckDirection() {
		return new Vec3d(dataTracker.get(STUCK));
	}

	@Override
	public void tick() {
		if (isStuck()) {
			setVelocity(Vec3d.ZERO);
			// Le bloc retiré emporte l'éclat
			if (!getWorld().isClient && (++stuckTicks > ModConfig.get().rib().stuckBlockSeconds() * 20
					|| getWorld().getBlockState(stuckBlock) != stuckState)) {
				discard();
			}
			return;
		}
		if (getWorld().isClient) {
			trail();
		} else {
			sweep();
			if (isRemoved()) {
				return;
			}
			if (age > MAX_AGE) {
				discard();
				return;
			}
		}
		super.tick();
		if (isStuck()) {
			setVelocity(Vec3d.ZERO);
		}
	}

	/** Traînée de miettes de la munition, posées à intervalle régulier le long du trajet de ce tick. */
	private void trail() {
		double step = ModConfig.get().rib().trailStep();
		Vec3d velocity = getVelocity();
		double length = velocity.length();
		if (step <= 0 || length == 0) {
			return;
		}
		ItemStackParticleEffect effect = new ItemStackParticleEffect(ParticleTypes.ITEM, getStack());
		double d = step - sinceTrail;
		for (; d <= length; d += step) {
			Vec3d at = getPos().add(velocity.multiply(d / length)).add(0, getHeight() / 2, 0);
			getWorld().addParticle(effect, at.x, at.y, at.z, 0, 0, 0);
		}
		sinceTrail = length - (d - step);
	}

	/** Les cibles sur le trajet de ce tick, de la plus proche à la plus lointaine. */
	private void sweep() {
		Vec3d from = getPos();
		Vec3d to = from.add(getVelocity());
		BlockHitResult block = getWorld().raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER,
				RaycastContext.FluidHandling.NONE, this));
		if (block.getType() != HitResult.Type.MISS) {
			to = block.getPos();
		}

		record Hit(LivingEntity target, Vec3d at, double distance) {
		}
		List<Hit> hits = new ArrayList<>();
		for (LivingEntity target : getWorld().getEntitiesByClass(LivingEntity.class, new Box(from, to).expand(1.0),
				this::canDamage)) {
			Box box = target.getBoundingBox().expand(MARGIN);
			Optional<Vec3d> at = box.contains(from) ? Optional.of(from) : box.raycast(from, to);
			at.ifPresent(point -> hits.add(new Hit(target, point, point.distanceTo(from))));
		}
		hits.sort(Comparator.comparingDouble(Hit::distance));

		Vec3d flight = getVelocity();
		for (Hit hit : hits) {
			if (!strike(hit.target(), travelled + hit.distance())) {
				// L'enderman se téléporte et laisse passer ; une porte ou un bouclier brise l'éclat
				if (hit.target() instanceof EndermanEntity) {
					continue;
				}
				shatter(hit.at());
				discard();
				return;
			}
			boolean passes = kind() == RibAmmoItem.Kind.SCRAP && pierced < ModConfig.get().rib().scrapPierce();
			StuckShards.add(hit.target(), kind(), passes, hit.at(), flight);
			if (!passes) {
				discard();
				return;
			}
			pierced++;
		}
		travelled += from.distanceTo(to);
	}

	private boolean canDamage(LivingEntity target) {
		Entity owner = getOwner();
		return !alreadyHit.contains(target.getId())
				&& (!(owner instanceof PlayerEntity player) || RibLauncher.canHit(player, target))
				&& target != owner && target.isAlive() && !target.isSpectator();
	}

	/** @return faux si la cible a refusé les dégâts */
	private boolean strike(LivingEntity target, double distance) {
		alreadyHit.add(target.getId());
		// Trois éclats peuvent toucher la même cible à bout portant : l'invulnérabilité de vanilla n'en annule aucun
		target.timeUntilRegen = 0;
		Entity owner = getOwner();
		float amount = damage * falloff(distance);
		BooleanSupplier hit = () -> target.damage(getDamageSources().thrown(this, owner), amount);
		boolean damaged = stunnedByVolley.contains(target) ? Stun.withoutBonus(target, hit) : hit.getAsBoolean();
		if (damaged) {
			if (owner instanceof LivingEntity living) {
				living.onAttacking(target);
			}
			if (kind() == RibAmmoItem.Kind.COIL) {
				boolean wasStunned = Stun.isStunned(target);
				Stun.tryApply(target, stunChance, 0, owner instanceof LivingEntity living ? living : null);
				if (!wasStunned && Stun.isStunned(target)) {
					stunnedByVolley.add(target);
				}
			}
		}
		return damaged;
	}

	/** 1 de près, puis une baisse régulière jusqu'à {@code rib_falloff_min}, où les dégâts restent. */
	private float falloff(double distance) {
		double min = ModConfig.get().ribFalloffMin();
		if (distance <= falloffStart) {
			return 1.0F;
		}
		double far = falloffEnd <= falloffStart ? 1.0 : Math.min(1.0, (distance - falloffStart) / (falloffEnd - falloffStart));
		return (float) (1.0 - (1.0 - min) * far);
	}

	@Override
	protected boolean canHit(Entity entity) {
		// Les entités sont traitées par sweep() ; vanilla ne garde que les blocs
		return false;
	}

	@Override
	protected void onBlockHit(BlockHitResult hit) {
		super.onBlockHit(hit);
		Vec3d flight = getVelocity().normalize();
		Vec3d at = hit.getPos().subtract(flight.multiply(STUCK_BACK)).subtract(0, getHeight() / 2, 0);
		setVelocity(Vec3d.ZERO);
		setPosition(at);
		if (getWorld().isClient) {
			return;
		}
		if (ModConfig.get().rib().stuckBlockSeconds() <= 0) {
			shatter(hit.getPos());
			discard();
			return;
		}
		stuckBlock = hit.getBlockPos();
		stuckState = getWorld().getBlockState(stuckBlock);
		dataTracker.set(STUCK, flight.toVector3f());
	}

	/** L'éclat se brise : quelques miettes à l'endroit de l'impact. */
	private void shatter(Vec3d at) {
		if (getWorld() instanceof ServerWorld world) {
			world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, getStack()), at.x, at.y, at.z,
					4, 0.05, 0.05, 0.05, 0.05);
		}
	}
}
