package net.melvunx.mobinvasion.mob;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.effect.Interruptible;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Base des zombies du mod : ils héritent du zombie pour garder son IA, le feu au soleil et les villageois pour cibles.
 * Réunit ce que tous partagent : variantes de texture et d'animation tirées par le serveur, coup porté au bon instant
 * de l'animation, mort plus longue, et rien du tirage vanilla qui changerait le modèle.
 */
public abstract class ModZombieEntity extends ZombieEntity implements GeoEntity, Interruptible {
	private static final TrackedData<Integer> TEXTURE_VARIANT =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> MOVE_VARIANT =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> DEATH_VARIANT =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Boolean> CHAINING =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Integer> CHAIN_VARIANT =
			DataTracker.registerData(ModZombieEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final Identifier CHAIN_SPEED_ID = MobInvasion.id("chain_attack_speed");
	private static final String NBT_TEXTURE = "TextureVariant";
	private static final String NBT_MOVE = "WalkVariant";

	private static final String[] ANIMATION_VARIANTS = {"a", "b", "c"};
	/** Suffixes des fichiers de texture : {@code <id>.png}, {@code <id>_b.png}, {@code <id>_c.png}. */
	private static final String[] TEXTURE_SUFFIXES = {"", "_b", "_c"};
	private static final String ACTION_CONTROLLER = "action";
	private static final String CHAIN_CONTROLLER = "chain";
	private static final int TRANSITION_TICKS = 4;
	/** Les animations de mort durent 1,5 s, contre 1 s en vanilla. */
	private static final int DEATH_TICKS = 30;

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private int attackDelay;
	private int chainElapsed;
	private int recoveryTicks;
	@Nullable
	private Entity attackTarget;
	/** Bloc que ce mob est en train de creuser (serveur) : les autres mineurs le laissent. */
	@Nullable
	BlockPos miningClaim;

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

	/** Animation d'un coup simple (sans la variante). */
	protected String attackAnimation() {
		return "attack";
	}

	/** Appelée côté serveur quand un coup simple a blessé sa cible. */
	protected void onHit(LivingEntity target) {
	}

	/** Annule le coup en préparation : il ne portera pas. */
	protected void cancelAttack() {
		attackDelay = 0;
		attackTarget = null;
	}

	/** Étourdi : le coup préparé ne partira pas, la chaîne s'arrête. */
	@Override
	public void interrupt() {
		cancelAttack();
		ChainAttack chain = chainAttack();
		if (chain != null && isChaining()) {
			endChain(chain);
		}
	}

	/** Attaque en chaîne du mob, ou null s'il n'en a pas. */
	@Nullable
	protected ChainAttack chainAttack() {
		return null;
	}

	/** Animations déclenchables propres au mob, en plus de « attack » et « hurt » (sans la variante). */
	protected String[] extraActions() {
		return new String[0];
	}

	/** Animation qui remplace marche et idle (creuser, par exemple), ou null. Lue aussi par le client. */
	@Nullable
	protected String overrideAnimation() {
		return null;
	}

	/** Vrai si l'animation de {@link #overrideAnimation()} tourne en boucle ; sinon elle reste sur sa dernière image. */
	protected boolean overrideLoops() {
		return true;
	}

	/** Appelée côté serveur quand le mob est blessé et survit. Faux : pas d'animation « hurt » pour ce coup. */
	protected boolean onWounded() {
		return true;
	}

	/** Vitesse des animations déclenchables (coup, blessure). */
	protected double actionSpeed() {
		return 1;
	}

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
		builder.add(CHAINING, false);
		builder.add(CHAIN_VARIANT, 0);
	}

	// --- Combat ---

	@Override
	public boolean damage(DamageSource source, float amount) {
		boolean hurt = super.damage(source, amount);
		// Pas pendant un coup en préparation : l'animation « attaque » doit rester visible
		if (hurt && !getWorld().isClient() && isAlive() && onWounded() && attackDelay == 0 && !isChaining()) {
			playVariant("hurt");
		}
		return hurt;
	}

	/** L'attaque démarre l'animation ; les dégâts partent au moment où le coup touche. */
	@Override
	public boolean tryAttack(Entity target) {
		if (!isBusy()) {
			attackTarget = target;
			ChainAttack chain = chainAttack();
			if (chain != null && random.nextFloat() < chain.chance()) {
				startChain(chain);
			} else {
				// +1 : mobTick passe déjà une fois dans le tick qui lance l'attaque
				attackDelay = attackHitTick() + 1;
				playVariant(attackAnimation());
			}
		}
		return true;
	}

	/** Vrai tant qu'un coup se prépare, qu'une chaîne dure ou que le mob récupère. */
	protected boolean isBusy() {
		return attackDelay > 0 || recoveryTicks > 0 || isChaining();
	}

	private boolean isChaining() {
		return dataTracker.get(CHAINING);
	}

	private void startChain(ChainAttack chain) {
		chainElapsed = 0;
		dataTracker.set(CHAIN_VARIANT, random.nextInt(ANIMATION_VARIANTS.length));
		dataTracker.set(CHAINING, true);
		EntityAttributeInstance speed = getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed != null && !speed.hasModifier(CHAIN_SPEED_ID)) {
			speed.addTemporaryModifier(new EntityAttributeModifier(CHAIN_SPEED_ID, chain.speedBonus(),
					EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	private void tickChain(ChainAttack chain) {
		chainElapsed++;
		if (!(attackTarget instanceof LivingEntity living) || !living.isAlive() || chainElapsed > chain.durationTicks()) {
			endChain(chain);
			return;
		}
		if (chainElapsed % chain.hitIntervalTicks() == 0 && isInAttackRange(living) && getVisibilityCache().canSee(living)) {
			hitWithoutKnockback(living, chain.damageMultiplier());
		}
	}

	/** Sans recul : sinon le premier coup éjecterait la cible hors de portée des suivants. */
	private void hitWithoutKnockback(LivingEntity target, float multiplier) {
		Vec3d velocity = target.getVelocity();
		float amount = (float) getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * multiplier;
		if (target.damage(getDamageSources().mobAttack(this), amount)) {
			target.setVelocity(velocity);
			target.velocityModified = false;
		}
	}

	private void endChain(ChainAttack chain) {
		dataTracker.set(CHAINING, false);
		recoveryTicks = chain.recoveryTicks();
		attackTarget = null;
		EntityAttributeInstance speed = getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed != null) {
			speed.removeModifier(CHAIN_SPEED_ID);
		}
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		ChainAttack chain = chainAttack();
		if (chain != null && isChaining()) {
			tickChain(chain);
		} else if (recoveryTicks > 0) {
			recoveryTicks--;
		}
		if (attackDelay > 0 && --attackDelay == 0) {
			// La cible a pu mourir ou reculer entre-temps : le coup passe alors dans le vide
			if (attackTarget instanceof LivingEntity living && living.isAlive() && isInAttackRange(living)) {
				if (super.tryAttack(living)) {
					onHit(living);
				}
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
	protected void playVariant(String action) {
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
			String override = overrideAnimation();
			if (override != null) {
				return state.setAndContinue(overrideLoops() ? RawAnimation.begin().thenLoop(prefix + override)
						: RawAnimation.begin().thenPlayAndHold(prefix + override));
			}
			String name = state.isMoving()
					? moveAnimation() + "_" + ANIMATION_VARIANTS[dataTracker.get(MOVE_VARIANT)] : "idle";
			return state.setAndContinue(RawAnimation.begin().thenLoop(prefix + name));
		}));

		AnimationController<ModZombieEntity> action = new AnimationController<>(this, ACTION_CONTROLLER,
				TRANSITION_TICKS, state -> PlayState.STOP);
		List<String> actions = new ArrayList<>(List.of("attack", "hurt"));
		actions.addAll(List.of(extraActions()));
		for (String variant : ANIMATION_VARIANTS) {
			for (String type : actions) {
				String name = type + "_" + variant;
				action.triggerableAnim(name, RawAnimation.begin().thenPlay(prefix + name));
			}
		}
		action.setAnimationSpeedHandler(mob -> mob.actionSpeed());
		controllers.add(action);

		// Enregistré en dernier : il l'emporte sur les os qu'il anime. Ceux qu'il n'anime pas (les jambes d'une animation
		// dédiée) continuent de suivre la marche du controller principal.
		// Sans transition : les coups visibles doivent tomber en même temps que les dégâts
		controllers.add(new AnimationController<>(this, CHAIN_CONTROLLER, 0, state -> {
			ChainAttack chain = chainAttack();
			if (chain == null || !isChaining() || isDead()) {
				// La prochaine chaîne repart du début
				state.getController().forceAnimationReset();
				return PlayState.STOP;
			}
			String name = chain.animation() + "_" + ANIMATION_VARIANTS[dataTracker.get(CHAIN_VARIANT)];
			return state.setAndContinue(RawAnimation.begin().thenPlayAndHold(prefix + name));
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
