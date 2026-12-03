package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Enregistrement des entités du mod. */
public final class ModEntities {
	// Taille de l'arche du modèle zombie (les racines débordent un peu)
	private static final float PORTAL_WIDTH = 3.5F;
	private static final float PORTAL_HEIGHT = 3.75F;

	public static final EntityType<PortalEntity> PORTAL = Registry.register(Registries.ENTITY_TYPE, MobInvasion.id("portal"),
			EntityType.Builder.<PortalEntity>create(PortalEntity::new, SpawnGroup.MISC)
					.dimensions(PORTAL_WIDTH, PORTAL_HEIGHT)
					.makeFireImmune()
					.maxTrackingRange(10)
					.trackingTickInterval(20)
					.build("portal"));

	private ModEntities() {
	}

	public static void register() {
	}
}
