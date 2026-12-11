package net.melvunx.mobinvasion.mob;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.nbt.NbtCompound;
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
 * Base des zombies du mod : ils héritent du zombie pour garder son IA, le feu au soleil et les villageois pour cibles.
 * Réunit ce que tous partagent : variantes de texture et d'animation tirées par le serveur, coup porté au bon instant
 * de l'animation, mort plus longue, et rien du tirage vanilla qui changerait le modèle.
 */
public abstract class ModZombieEntity extends ZombieEntity implements GeoEntity {
	private static final TrackedData<Integer> TEXTURE_VARIANT =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> MOVE_VARIANT =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> DEATH_VARIANT =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final String NBT_TEXTURE = "TextureVariant";
	private static final String NBT_MOVE = "WalkVariant";

	private static final String[] ANIMATION_VARIANTS = {"a", "b", "c"};
	/** Suffixes des fichiers de texture : {@code <id>.png}, {@code <id>_b.png}, {@code <id>_c.png}. */
	private static final String[] TEXTURE_SUFFIXES = {"", "_b", "_c"};
	private static final String ACTION_CONTROLLER = "action";
	private static final int TRANSITION_TICKS = 4;
	/** Les animations de mort durent 1,5 s, contre 1 s en vanilla. */
	private static final int DEATH_TICKS = 30;

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private int attackDelay;
	@Nullable
	private Entity attackTarget;

	protected ModZombieEntity(EntityType<? extends ZombieEntity> type, World world) {
		super(type, world);
		if (!world.isClient()) {
			dataTracker.set(TEXTURE_VARIANT, random.nextInt(TEXTURE_SUFFIXES.length));
			dataTracker.set(MOVE_VARIANT, random.nextInt(ANIMATION_VARIANTS.length));
			dataTracker.set(DEATH_VARIANT, random.nextInt(ANIMATION_VARIANTS.length));
		}
	}

	/** Nom des fichiers du modèle et préfixe des animations : la fin de l'id. */
	public abstract String assetName();

	/** Nom de l'animation de déplacement : « walk » ou « run ». */
	protected abstract String moveAnimation();

	/** Tick de l'animation d'attaque auquel le coup touche. */
	protected abstract int attackHitTick();

	/** Durée de l'animation de mort en ticks ; une variante plus longue peut l'allonger. */
	protected int deathTicks() {
		return DEATH_TICKS;
	}

	/** Indice (0, 1 ou 2) de la mort tirée : a, b ou c. */
	protected int deathVariant() {
		return dataTracker.get(DEATH_VARIANT);
	}

	public String textureSuffix() {
		return TEXTURE_SUFFIXES[dataTracker.get(TEXTURE_VARIANT)];
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(TEXTURE_VARIANT, 0);
		builder.add(MOVE_VARIANT, 0);
		builder.add(DEATH_VARIANT, 0);
	}

	// --- Combat ---

	@Override
	public boolean damage(DamageSource source, float amount) {
		boolean hurt = super.damage(source, amount);
		// Pas pendant un coup en préparation : l'animation « attaque » doit rester visible
		if (hurt && !getWorld().isClient() && isAlive() && attackDelay == 0) {
			playVariant("hurt");
		}
		return hurt;
	}

	/** L'attaque démarre l'animation ; les dégâts partent au moment où le coup touche. */
	@Override
	public boolean tryAttack(Entity target) {
		if (attackDelay == 0) {
			attackTarget = target;
			// +1 : mobTick passe déjà une fois dans le tick qui lance l'attaque
			attackDelay = attackHitTick() + 1;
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
		if (deathTime >= deathTicks() && !getWorld().isClient() && !isRemoved()) {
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
		nbt.putInt(NBT_TEXTURE, dataTracker.get(TEXTURE_VARIANT));
		nbt.putInt(NBT_MOVE, dataTracker.get(MOVE_VARIANT));
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (nbt.contains(NBT_TEXTURE)) {
			dataTracker.set(TEXTURE_VARIANT, Math.floorMod(nbt.getInt(NBT_TEXTURE), TEXTURE_SUFFIXES.length));
		}
		if (nbt.contains(NBT_MOVE)) {
			dataTracker.set(MOVE_VARIANT, Math.floorMod(nbt.getInt(NBT_MOVE), ANIMATION_VARIANTS.length));
		}
	}

	// --- Animations ---

	/** Tirée par le serveur, pour que tous les joueurs voient la même. */
	private void playVariant(String action) {
		triggerAnim(ACTION_CONTROLLER, action + "_" + ANIMATION_VARIANTS[random.nextInt(ANIMATION_VARIANTS.length)]);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		String prefix = "animation." + assetName() + ".";
		controllers.add(new AnimationController<>(this, "main", TRANSITION_TICKS, state -> {
			if (isDead()) {
				String death = "death_" + ANIMATION_VARIANTS[dataTracker.get(DEATH_VARIANT)];
				return state.setAndContinue(RawAnimation.begin().thenPlayAndHold(prefix + death));
			}
			String name = state.isMoving()
					? moveAnimation() + "_" + ANIMATION_VARIANTS[dataTracker.get(MOVE_VARIANT)] : "idle";
			return state.setAndContinue(RawAnimation.begin().thenLoop(prefix + name));
		}));

		AnimationController<ModZombieEntity> action = new AnimationController<>(this, ACTION_CONTROLLER,
				TRANSITION_TICKS, state -> PlayState.STOP);
		for (String variant : ANIMATION_VARIANTS) {
			for (String name : new String[]{"attack_" + variant, "hurt_" + variant}) {
				action.triggerableAnim(name, RawAnimation.begin().thenPlay(prefix + name));
			}
		}
		controllers.add(action);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
