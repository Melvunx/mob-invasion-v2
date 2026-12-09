package net.melvunx.mobinvasion.travel;

import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Portail violet de l'Allumeur du Nether : à sens unique, 2 × 3 blocs. Seule l'entité existe pour l'instant (modèle,
 * animations, fermeture) ; la traversée vers l'autre dimension viendra avec l'objet.
 */
public class NetherIgniterPortalEntity extends TemporaryPortalEntity {
	public static final float WIDTH = 2.0F;
	public static final float HEIGHT = 3.0F;
	/** Durée de l'animation close : 0,8 s. */
	private static final int CLOSE_TICKS = 16;
	/** Le modèle fait 2,5 × 3,5 avec la couronne ; marge pour les braises qui montent. */
	private static final double VISIBILITY_WIDTH = 4.0;
	private static final double VISIBILITY_HEIGHT = 4.5;

	public NetherIgniterPortalEntity(EntityType<? extends NetherIgniterPortalEntity> type, World world) {
		super(type, world);
	}

	/** Crée un portail sur place. {@code yaw} est la direction de sa face avant. */
	public static NetherIgniterPortalEntity spawn(ServerWorld world, Vec3d pos, float yaw, long expireTime) {
		NetherIgniterPortalEntity portal = new NetherIgniterPortalEntity(ModEntities.NETHER_IGNITER_PORTAL, world);
		portal.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, 0);
		portal.setExpireTime(expireTime);
		world.spawnEntity(portal);
		return portal;
	}

	@Override
	protected int closeTicks() {
		return CLOSE_TICKS;
	}

	@Override
	protected double visibilityWidth() {
		return VISIBILITY_WIDTH;
	}

	@Override
	protected double visibilityHeight() {
		return VISIBILITY_HEIGHT;
	}

	@Override
	protected void tickOpen(ServerWorld world) {
		// La traversée (Overworld ↔ Nether, aller simple) sera ajoutée avec l'Allumeur du Nether
	}
}
