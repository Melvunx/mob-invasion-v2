package net.melvunx.mobinvasion.mob;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Le Rebut (grade D) : un zombie lent dont la plaque d'épaule absorbe le premier coup.
 * Il hérite du zombie pour garder son IA, le feu au soleil et les villageois pour cibles.
 * Statistiques et butin : tableau de MOB.md §2 (les objets pas encore créés manquent au butin).
 */
public class CastoffEntity extends ZombieEntity implements GeoEntity {
	private static final TrackedData<Boolean> PLATE =
			DataTracker.registerData(CastoffEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Integer> WALK_VARIANT =
			DataTracker.registerData(CastoffEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> DEATH_VARIANT =
			DataTracker.registerData(CastoffEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final String NBT_PLATE = "ShoulderPlate";
	private static final String NBT_WALK = "WalkVariant";

	private static final String[] VARIANTS = {"a", "b", "c"};
	private static final String PREFIX = "animation.castoff.";
	private static final String ACTION_CONTROLLER = "action";
	private static final int TRANSITION_TICKS = 4;
	/** Instant du coup dans les animations d'attaque (0,45 s). */
	private static final int ATTACK_HIT_TICK = 9;
	/** L'animation de mort dure 1,5 s, contre 1 s en vanilla. */
	private static final int DEATH_TICKS = 30;

	private static final double HEALTH = 20;
	private static final double DAMAGE = 3;
	private static final double SPEED = 0.18;
	private static final double ARMOR = 1;
	private static final double FOLLOW_RANGE = 35;

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private int attackDelay;
	@Nullable
	private Entity attackTarget;

	public CastoffEntity(EntityType<? extends ZombieEntity> type, World world) {
		super(type, world);
		if (!world.isClient()) {
			dataTracker.set(WALK_VARIANT, random.nextInt(VARIANTS.length));
			dataTracker.set(DEATH_VARIANT, random.nextInt(VARIANTS.length));
		}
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
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(PLATE, true);
		builder.add(WALK_VARIANT, 0);
		builder.add(DEATH_VARIANT, 0);
	}

	public boolean hasShoulderPlate() {
		return dataTracker.get(PLATE);
	}

	// --- Combat ---

	/** Le premier coup porté par un être vivant fait tomber la plaque, sans dégâts. */
	@Override
	public boolean damage(DamageSource source, float amount) {
		if (!getWorld().isClient() && hasShoulderPlate() && source.getAttacker() instanceof LivingEntity
				&& !isInvulnerableTo(source)) {
			dataTracker.set(PLATE, false);
			playSound(SoundEvents.ITEM_SHIELD_BREAK, 0.8F, 1.2F);
			return false;
		}
		boolean hurt = super.damage(source, amount);
		// Pas pendant un coup en préparation : l'animation « attaque » doit rester visible
		if (hurt && !getWorld().isClient() && isAlive() && attackDelay == 0) {
			playVariant("hurt");
		}
		return hurt;
	}

	/** L'attaque démarre l'animation ; les dégâts partent au moment où le bras frappe. */
	@Override
	public boolean tryAttack(Entity target) {
		if (attackDelay == 0) {
			attackTarget = target;
			// +1 : mobTick passe déjà une fois dans le tick qui lance l'attaque
			attackDelay = ATTACK_HIT_TICK + 1;
			playVariant("attack");
		}
		return true;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (attackDelay > 0 && --attackDelay == 0) {
			// La cible a pu mourir ou reculer entre-temps : le coup passe alors dans le vide
			if (attackTarget instanceof LivingEntity living && living.isAlive() && isInAttackRange(living)) {
				super.tryAttack(living);
			}
			attackTarget = null;
		}
	}

	@Override
	protected void updatePostDeath() {
		deathTime++;
		if (deathTime >= DEATH_TICKS && !getWorld().isClient() && !isRemoved()) {
			getWorld().sendEntityStatus(this, EntityStatuses.ADD_DEATH_PARTICLES);
			remove(Entity.RemovalReason.KILLED);
		}
	}

	// --- Rien du zombie vanilla qui changerait le modèle ou les règles ---

	/** Aucun tirage vanilla : pas de bébé, de jockey, d'équipement aléatoire ni de « chef zombie ». */
	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
								 SpawnReason spawnReason, @Nullable EntityData data) {
		return data;
	}

	@Override
	protected void initAttributes() {
	}

	@Override
	public void setBaby(boolean baby) {
	}

	@Override
	protected boolean canConvertInWater() {
		return false;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean(NBT_PLATE, hasShoulderPlate());
		nbt.putInt(NBT_WALK, dataTracker.get(WALK_VARIANT));
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (nbt.contains(NBT_PLATE)) {
			dataTracker.set(PLATE, nbt.getBoolean(NBT_PLATE));
		}
		if (nbt.contains(NBT_WALK)) {
			dataTracker.set(WALK_VARIANT, Math.floorMod(nbt.getInt(NBT_WALK), VARIANTS.length));
		}
	}

	// --- Animations ---

	/** Tirée par le serveur, pour que tous les joueurs voient la même. */
	private void playVariant(String action) {
		triggerAnim(ACTION_CONTROLLER, action + "_" + VARIANTS[random.nextInt(VARIANTS.length)]);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "main", TRANSITION_TICKS, state -> {
			if (isDead()) {
				String death = "death_" + VARIANTS[dataTracker.get(DEATH_VARIANT)];
				return state.setAndContinue(RawAnimation.begin().thenPlayAndHold(PREFIX + death));
			}
			String name = state.isMoving() ? "walk_" + VARIANTS[dataTracker.get(WALK_VARIANT)] : "idle";
			return state.setAndContinue(RawAnimation.begin().thenLoop(PREFIX + name));
		}));

		AnimationController<CastoffEntity> action = new AnimationController<>(this, ACTION_CONTROLLER,
				TRANSITION_TICKS, state -> PlayState.STOP);
		for (String variant : VARIANTS) {
			for (String name : new String[]{"attack_" + variant, "hurt_" + variant}) {
				action.triggerableAnim(name, RawAnimation.begin().thenPlay(PREFIX + name));
			}
		}
		controllers.add(action);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
