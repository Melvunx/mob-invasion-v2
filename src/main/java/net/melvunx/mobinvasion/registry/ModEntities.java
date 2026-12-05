package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.boss.ZombieLordEntity;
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

	public static final EntityType<ZombieLordEntity> ZOMBIE_LORD = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("zombie_lord"),
			EntityType.Builder.<ZombieLordEntity>create(ZombieLordEntity::new, SpawnGroup.MONSTER)
					// Dimensions d'un zombie : l'attribut d'échelle les agrandit
					.dimensions(0.6F, 1.95F)
					.eyeHeight(1.74F)
					.maxTrackingRange(10)
					.build("zombie_lord"));

	private ModEntities() {
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(ZOMBIE_LORD, ZombieLordEntity.createAttributes());
	}
}
