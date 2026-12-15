package net.melvunx.mobinvasion.travel;

import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Base des portails temporaires créés par un objet (rappel lié, Allumeur du Nether, point de mort) : une entité GeckoLib
 * invulnérable, immobile et jamais sauvegardée, qui joue {@code open} puis {@code idle} en boucle, et {@code close}
 * quand elle se ferme. Les fichiers du modèle sont déduits de l'id du type d'entité, comme pour les balises.
 * <p>
 * Tout le jeu se passe côté serveur ; le client ne reçoit que l'indicateur de fermeture, pour choisir l'animation.
 */
public abstract class TemporaryPortalEntity extends Entity implements GeoEntity {
	private static final TrackedData<Boolean> CLOSING = DataTracker.registerData(TemporaryPortalEntity.class,
			TrackedDataHandlerRegistry.BOOLEAN);
	private static final String CONTROLLER = "main";
	/** Fondu entre deux animations : assez court pour ne pas voir le portail se replier avant de s'ouvrir. */
	private static final int TRANSITION_TICKS = 3;
	/** Épaisseur de traversée de part et d'autre du plan du portail. */
	private static final double HALF_DEPTH = 0.4;

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private long expireTime;
	private int closeEndAge;

	protected TemporaryPortalEntity(EntityType<?> type, World world) {
		super(type, world);
		this.noClip = true;
	}

	/** Durée de l'animation {@code close} en ticks : l'entité reste visible jusque-là, puis disparaît. */
	protected abstract int closeTicks();

	/** Boîte de visibilité (largeur, hauteur) : plus grande que la hitbox, car la couronne du modèle déborde. */
	protected abstract double visibilityWidth();

	protected abstract double visibilityHeight();

	/** Animation jouée à la fermeture (sans préfixe). Lue par le client : elle ne doit dépendre que de données synchronisées. */
	protected String closingAnimation() {
		return "close";
	}

	/** Appelé à chaque tick serveur tant que le portail est ouvert. */
	protected abstract void tickOpen(ServerWorld world);

	public void setExpireTime(long expireTime) {
		this.expireTime = expireTime;
	}

	public boolean isClosing() {
		return dataTracker.get(CLOSING);
	}

	/** Lance l'animation de fermeture ; le portail ne fait plus rien et disparaît quand elle est finie. */
	public void beginClosing() {
		if (!isClosing()) {
			dataTracker.set(CLOSING, true);
			closeEndAge = age + closeTicks();
		}
	}

	/** Nom des fichiers du modèle : la fin de l'id du type d'entité. */
	public String getAssetName() {
		return Registries.ENTITY_TYPE.getId(getType()).getPath();
	}

	@Override
	public void tick() {
		super.tick();
		if (!(getWorld() instanceof ServerWorld world)) {
			return;
		}
		if (isClosing()) {
			if (age >= closeEndAge) {
				discard();
			}
			return;
		}
		if (world.getTime() >= expireTime) {
			beginClosing();
			return;
		}
		tickOpen(world);
	}

	/** Le joueur est dans l'ouverture : repère local au portail (profondeur, côté, hauteur). */
	protected boolean isCrossing(ServerPlayerEntity player) {
		if (player.isSpectator()) {
			return false;
		}
		Vec3d offset = player.getPos().subtract(getPos());
		Vec3d front = Vec3d.fromPolar(0, getYaw());
		double depth = offset.dotProduct(front);
		double side = offset.x * front.z - offset.z * front.x;
		return Math.abs(depth) < HALF_DEPTH && Math.abs(side) < getWidth() / 2
				&& offset.y > -player.getHeight() && offset.y < getHeight();
	}

	@Override
	public Box getVisibilityBoundingBox() {
		double half = visibilityWidth() / 2;
		return new Box(getX() - half, getY(), getZ() - half, getX() + half, getY() + visibilityHeight(), getZ() + half);
	}

	// --- Animations GeckoLib ---

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, CONTROLLER, TRANSITION_TICKS, state -> {
			String prefix = "animation." + getAssetName() + ".";
			// open finit sur la première image d'idle ; la fermeture reste figée sur sa dernière image
			return state.setAndContinue(isClosing()
					? RawAnimation.begin().thenPlayAndHold(prefix + closingAnimation())
					: RawAnimation.begin().thenPlay(prefix + "open").thenLoop(prefix + "idle"));
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}

	// --- Invulnérable, immobile, hors sauvegarde ---

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(CLOSING, false);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		return false;
	}

	@Override
	public PistonBehavior getPistonBehavior() {
		return PistonBehavior.IGNORE;
	}

	@Override
	public boolean isPushedByFluids() {
		return false;
	}
}
