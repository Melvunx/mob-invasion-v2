package net.melvunx.mobinvasion.mob;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Le Plongeur (grade C) : un zombie en scaphandre. Casque intact, il aspire le joueur vers le vortex de son casque ;
 * casque brisé (sous la moitié de ses PV), il panique et court frapper. À sa mort, une rafale repousse tout autour de lui.
 * Règles : MOB.md, « Mécanique du Plongeur ».
 */
public class DiverEntity extends ModZombieEntity {
	/** Ce que fait le Plongeur, synchronisé pour l'animation et la traction côté client. */
	public enum Action {
		NONE, SUCK_START, SUCK, SUCK_END, HELMET_BREAK
	}

	private static final double HEALTH = 26;
	private static final double ARMOR = 3;
	private static final double DAMAGE = 4;
	/** Provisoire (MOB.md point 21) : même marche lente que le Rebut et le Pelleteur. */
	private static final double SPEED = 0.18;
	private static final double FOLLOW_RANGE = 35;
	/** La tornade s'étend à environ 2,4 blocs devant lui. */
	private static final double VISIBILITY_MARGIN = 2.5;
	private static final double PANIC_SPEED_BONUS = 0.5;
	/** Les animations de mort durent 2,1 s, la variante « c » 2,4 s. */
	private static final int DEATH_TICKS = 42;
	private static final int LONG_DEATH_TICKS = 48;
	private static final int LONG_DEATH_VARIANT = 2;
	private static final int GUST_TICK = 12;
	private static final int BREAK_TICKS = 10;
	private static final double EFFECT_RADIUS = 3;
	private static final double GUST_RADIUS = 4;
	private static final double GUST_STRENGTH = 1.1;
	private static final double GUST_LIFT = 0.45;
	private static final float CLOUD_RADIUS = 1.5F;
	private static final int CLOUD_TICKS = 100;
	private static final Identifier PANIC_SPEED_ID = MobInvasion.id("diver_panic_speed");
	private static final Identifier PANIC_DAMAGE_ID = MobInvasion.id("diver_panic_damage");
	private static final String NBT_PANIC = "HelmetBroken";
	private static final String[] VARIANTS = {"a", "b", "c"};

	private static final TrackedData<Integer> ACTION =
			DataTracker.registerData(DiverEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> ACTION_VARIANT =
			DataTracker.registerData(DiverEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Boolean> PANICKING =
			DataTracker.registerData(DiverEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Integer> SUCK_TARGET =
			DataTracker.registerData(DiverEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Float> SUCK_PULL =
			DataTracker.registerData(DiverEntity.class, TrackedDataHandlerRegistry.FLOAT);

	/** Blessé pendant l'aspiration : le but l'arrête au tick suivant. */
	private boolean suckInterrupted;
	/** Temps restant de la casse du casque, décompté par le but. */
	int breakTicks;

	public DiverEntity(EntityType<? extends ZombieEntity> type, World world) {
		super(type, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(ACTION, Action.NONE.ordinal());
		builder.add(ACTION_VARIANT, 0);
		builder.add(PANICKING, false);
		builder.add(SUCK_TARGET, 0);
		builder.add(SUCK_PULL, 0F);
	}

	@Override
	protected void initCustomGoals() {
		super.initCustomGoals();
		// Le coup du zombie est remplacé par une version dont le rythme s'accélère en panique
		goalSelector.clear(goal -> goal instanceof ZombieAttackGoal);
		goalSelector.add(1, new DiverSuckGoal(this));
		goalSelector.add(2, new ZombieAttackGoal(this, 1.0, false) {
			@Override
			protected boolean isCooledDown() {
				int shortened = isPanicking()
						? getMaxCooldown() - getTickCount(ModConfig.get().diverPanicAttackTicks()) : 0;
				return getCooldown() <= Math.max(0, shortened);
			}
		});
	}

	public Action action() {
		return Action.values()[dataTracker.get(ACTION)];
	}

	void setAction(Action action) {
		dataTracker.set(ACTION, action.ordinal());
	}

	/** La même lettre sert à {@code suck_start}, {@code suck} et {@code suck_end}. */
	void rollActionVariant() {
		dataTracker.set(ACTION_VARIANT, random.nextInt(VARIANTS.length));
	}

	public boolean isPanicking() {
		return dataTracker.get(PANICKING);
	}

	/** Id de l'entité aspirée, pour que son client applique la traction. */
	public int suckTargetId() {
		return dataTracker.get(SUCK_TARGET);
	}

	/** Déplacement imposé à la cible, en blocs par tick (réglage du serveur). */
	public float suckPull() {
		return dataTracker.get(SUCK_PULL);
	}

	void setSuckTarget(int entityId, float pull) {
		dataTracker.set(SUCK_TARGET, entityId);
		dataTracker.set(SUCK_PULL, pull);
	}

	boolean consumeInterruption() {
		boolean interrupted = suckInterrupted;
		suckInterrupted = false;
		return interrupted;
	}

	@Override
	protected boolean isBusy() {
		return super.isBusy() || action() != Action.NONE;
	}

	@Override
	protected boolean onWounded() {
		if (!isPanicking() && getHealth() <= getMaxHealth() * ModConfig.get().diverPanicHealth()) {
			breakHelmet();
			return false;
		}
		if (action() == Action.SUCK_START || action() == Action.SUCK) {
			suckInterrupted = true;
		}
		return action() != Action.HELMET_BREAK;
	}

	private void breakHelmet() {
		dataTracker.set(PANICKING, true);
		rollActionVariant();
		setAction(Action.HELMET_BREAK);
		breakTicks = BREAK_TICKS;
		addModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, PANIC_SPEED_ID, PANIC_SPEED_BONUS);
		addModifier(EntityAttributes.GENERIC_ATTACK_DAMAGE, PANIC_DAMAGE_ID, ModConfig.get().diverPanicDamage() - 1);
		playSound(SoundEvents.BLOCK_GLASS_BREAK, 1.0F, 0.8F);
	}

	private void addModifier(RegistryEntry<EntityAttribute> attribute, Identifier id, double value) {
		EntityAttributeInstance instance = getAttributeInstance(attribute);
		if (instance != null && !instance.hasModifier(id)) {
			instance.addPersistentModifier(new EntityAttributeModifier(id, value,
					EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	@Override
	@Nullable
	protected String overrideAnimation() {
		String variant = VARIANTS[dataTracker.get(ACTION_VARIANT)];
		return switch (action()) {
			case NONE -> null;
			case SUCK_START -> "suck_start_" + variant;
			case SUCK -> "suck_" + variant;
			case SUCK_END -> "suck_end_" + variant;
			case HELMET_BREAK -> "helmet_break_" + variant;
		};
	}

	@Override
	protected boolean overrideLoops() {
		return action() == Action.SUCK;
	}

	@Override
	protected String moveAnimation() {
		return isPanicking() ? "panic" : "walk";
	}

	@Override
	protected int attackHitTick() {
		return isPanicking() ? 6 : 8;
	}

	@Override
	protected double actionSpeed() {
		return isPanicking() ? 8.0 / 6.0 : 1;
	}

	@Override
	protected int deathTicks() {
		return deathVariant() == LONG_DEATH_VARIANT ? LONG_DEATH_TICKS : DEATH_TICKS;
	}

	@Override
	protected void updatePostDeath() {
		if (deathTime + 1 == GUST_TICK && getWorld() instanceof ServerWorld world) {
			lastBreath(world);
		}
		super.updatePostDeath();
	}

	/** Dernier souffle : transmet ses effets aux proches, puis repousse tout, sans dégâts. */
	private void lastBreath(ServerWorld world) {
		for (Entity entity : world.getOtherEntities(this, getBoundingBox().expand(GUST_RADIUS),
				other -> !other.isSpectator())) {
			if (entity instanceof LivingEntity living && squaredDistanceTo(living) <= EFFECT_RADIUS * EFFECT_RADIUS) {
				for (StatusEffectInstance effect : getStatusEffects()) {
					living.addStatusEffect(new StatusEffectInstance(effect), this);
				}
			}
			Vec3d away = entity.getPos().subtract(getPos()).multiply(1, 0, 1);
			double distance = away.length();
			if (distance <= GUST_RADIUS) {
				double force = GUST_STRENGTH * (1 - distance / (GUST_RADIUS + 1));
				Vec3d push = away.normalize().multiply(force);
				entity.addVelocity(push.x, GUST_LIFT, push.z);
				entity.velocityModified = true;
			}
		}
		if (!getStatusEffects().isEmpty()) {
			AreaEffectCloudEntity cloud = new AreaEffectCloudEntity(world, getX(), getY(), getZ());
			cloud.setRadius(CLOUD_RADIUS);
			cloud.setDuration(CLOUD_TICKS);
			cloud.setRadiusGrowth(-CLOUD_RADIUS / CLOUD_TICKS);
			getStatusEffects().forEach(effect -> cloud.addEffect(new StatusEffectInstance(effect)));
			world.spawnEntity(cloud);
		}
		world.spawnParticles(ParticleTypes.GUST_EMITTER_SMALL, getX(), getY() + 1, getZ(), 1, 0, 0, 0, 0);
		playSound(SoundEvents.ENTITY_BREEZE_WIND_BURST.value(), 1.0F, 1.0F);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean(NBT_PANIC, isPanicking());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		dataTracker.set(PANICKING, nbt.getBoolean(NBT_PANIC));
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return ZombieEntity.createZombieAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, DAMAGE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, SPEED)
				.add(EntityAttributes.GENERIC_ARMOR, ARMOR)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, FOLLOW_RANGE)
				.add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0);
	}

	@Override
	public String assetName() {
		return "diver";
	}

	@Override
	public Box getVisibilityBoundingBox() {
		return super.getVisibilityBoundingBox().expand(VISIBILITY_MARGIN);
	}
}
