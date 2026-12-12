package net.melvunx.mobinvasion.travel;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * Portail turquoise du Portail de point de mort : un ovale sans cadre, à la taille d'un joueur. Même traversée que
 * celui de l'Allumeur ; s'il se ferme sans avoir été franchi, il s'effiloche ({@code expire}) au lieu de se refermer.
 */
public class DeathPortalEntity extends NetherIgniterPortalEntity {
	public static final float WIDTH = 1.6F;
	public static final float HEIGHT = 2.4F;
	/** Durées des animations : close 0,5 s, expire 1,8 s. */
	private static final int CLOSE_TICKS = 10;
	private static final int EXPIRE_TICKS = 36;
	/** La couronne et les âmes débordent de l'ovale. */
	private static final double VISIBILITY_WIDTH = 3.0;
	private static final double VISIBILITY_HEIGHT = 4.0;
	private static final int SOUL_INTERVAL_TICKS = 5;
	private static final int EXPIRE_SOULS = 20;
	private static final double SOUL_SPEED = 0.02;
	private static final TrackedData<Boolean> EXPIRED =
			DataTracker.registerData(DeathPortalEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	public DeathPortalEntity(EntityType<? extends DeathPortalEntity> type, World world) {
		super(type, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(EXPIRED, false);
	}

	@Override
	public void beginClosing() {
		if (!isClosing() && !crossed && getWorld() instanceof ServerWorld world) {
			// Avant super : c'est lui qui lit la durée de l'animation
			dataTracker.set(EXPIRED, true);
			spawnSouls(world, EXPIRE_SOULS);
		}
		super.beginClosing();
	}

	@Override
	protected void tickOpen(ServerWorld world) {
		if (age % SOUL_INTERVAL_TICKS == 0) {
			spawnSouls(world, 1);
		}
		super.tickOpen(world);
	}

	private void spawnSouls(ServerWorld world, int count) {
		world.spawnParticles(ParticleTypes.SOUL, getX(), getY() + HEIGHT / 2, getZ(), count,
				WIDTH / 3, HEIGHT / 3, WIDTH / 3, SOUL_SPEED);
	}

	@Override
	protected String closingAnimation() {
		return dataTracker.get(EXPIRED) ? "expire" : "close";
	}

	@Override
	protected int closeTicks() {
		return dataTracker.get(EXPIRED) ? EXPIRE_TICKS : CLOSE_TICKS;
	}

	@Override
	protected double visibilityWidth() {
		return VISIBILITY_WIDTH;
	}

	@Override
	protected double visibilityHeight() {
		return VISIBILITY_HEIGHT;
	}
}
