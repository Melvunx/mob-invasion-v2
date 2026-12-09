package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.boss.ZombieLordEntity;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.travel.LinkedPortalEntity;
import net.melvunx.mobinvasion.travel.NetherIgniterPortalEntity;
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

	/** Moitié d'une paire de portails du rappel lié : temporaire, jamais sauvegardée. */
	public static final EntityType<LinkedPortalEntity> LINKED_PORTAL = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("linked_portal"),
			EntityType.Builder.<LinkedPortalEntity>create(LinkedPortalEntity::new, SpawnGroup.MISC)
					.dimensions(LinkedPortalEntity.WIDTH, LinkedPortalEntity.HEIGHT)
					.makeFireImmune()
					.disableSaving()
					.disableSummon()
					.maxTrackingRange(8)
					.build("linked_portal"));

	/** Portail violet de l'Allumeur du Nether : temporaire, à sens unique, jamais sauvegardé. */
	public static final EntityType<NetherIgniterPortalEntity> NETHER_IGNITER_PORTAL = Registry.register(
			Registries.ENTITY_TYPE, MobInvasion.id("nether_igniter_portal"),
			EntityType.Builder.<NetherIgniterPortalEntity>create(NetherIgniterPortalEntity::new, SpawnGroup.MISC)
					.dimensions(NetherIgniterPortalEntity.WIDTH, NetherIgniterPortalEntity.HEIGHT)
					.makeFireImmune()
					.disableSaving()
					.disableSummon()
					.maxTrackingRange(8)
					.build("nether_igniter_portal"));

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
