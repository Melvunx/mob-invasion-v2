package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.RibShardEntity;
import net.melvunx.mobinvasion.boss.ZombieLordEntity;
import net.melvunx.mobinvasion.boss.temp.SkeletonLordEntity;
import net.melvunx.mobinvasion.boss.temp.CreeperLordEntity;
import net.melvunx.mobinvasion.boss.temp.DrownedLordEntity;
import net.melvunx.mobinvasion.boss.temp.NetherLordEntity;
import net.melvunx.mobinvasion.boss.temp.EndermanLordEntity;
import net.melvunx.mobinvasion.boss.temp.MixedLordEntity;
import net.melvunx.mobinvasion.boss.temp.PillagerLordEntity;
import net.melvunx.mobinvasion.mob.CastoffEntity;
import net.melvunx.mobinvasion.mob.DiverEntity;
import net.melvunx.mobinvasion.mob.GatekeeperEntity;
import net.melvunx.mobinvasion.mob.ShovelerEntity;
import net.melvunx.mobinvasion.mob.WoodlouseEntity;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.travel.LinkedPortalEntity;
import net.melvunx.mobinvasion.travel.DeathPortalEntity;
import net.melvunx.mobinvasion.travel.NetherIgniterPortalEntity;
import net.minecraft.entity.Entity;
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

	/** Portail turquoise du point de mort : mêmes règles que celui de l'Allumeur, modèle et taille à part. */
	public static final EntityType<DeathPortalEntity> DEATH_PORTAL = Registry.register(
			Registries.ENTITY_TYPE, MobInvasion.id("death_portal"),
			EntityType.Builder.<DeathPortalEntity>create(DeathPortalEntity::new, SpawnGroup.MISC)
					.dimensions(DeathPortalEntity.WIDTH, DeathPortalEntity.HEIGHT)
					.makeFireImmune()
					.disableSaving()
					.disableSummon()
					.maxTrackingRange(8)
					.build("death_portal"));

	/** Éclat du Lance-côtes en vol. Il ne vit que quelques secondes : inutile de le sauvegarder. */
	public static final EntityType<RibShardEntity> RIB_SHARD = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("rib_shard"),
			EntityType.Builder.<RibShardEntity>create(RibShardEntity::new, SpawnGroup.MISC)
					.dimensions(0.25F, 0.25F).maxTrackingRange(6).trackingTickInterval(10).disableSaving()
					.build("rib_shard"));

	public static final EntityType<ZombieLordEntity> ZOMBIE_LORD = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("zombie_lord"),
			EntityType.Builder.<ZombieLordEntity>create(ZombieLordEntity::new, SpawnGroup.MONSTER)
					// Dimensions d'un zombie : l'attribut d'échelle les agrandit
					.dimensions(0.6F, 1.95F)
					.eyeHeight(1.74F)
					.maxTrackingRange(10)
					.build("zombie_lord"));

	// TEMP : boss provisoires, dimensions de leur mob vanilla (l'attribut d'échelle les agrandit)

	public static final EntityType<SkeletonLordEntity> SKELETON_LORD = boss("skeleton_lord",
			EntityType.Builder.<SkeletonLordEntity>create(SkeletonLordEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 1.99F)
					.eyeHeight(1.74F));

	public static final EntityType<CreeperLordEntity> CREEPER_LORD = boss("creeper_lord",
			EntityType.Builder.<CreeperLordEntity>create(CreeperLordEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 1.7F));

	public static final EntityType<DrownedLordEntity> DROWNED_LORD = boss("drowned_lord",
			EntityType.Builder.<DrownedLordEntity>create(DrownedLordEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 1.95F)
					.eyeHeight(1.74F));

	public static final EntityType<NetherLordEntity> NETHER_LORD = boss("nether_lord",
			EntityType.Builder.<NetherLordEntity>create(NetherLordEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.7F, 2.4F)
					.eyeHeight(2.1F)
					.makeFireImmune());

	public static final EntityType<EndermanLordEntity> ENDERMAN_LORD = boss("enderman_lord",
			EntityType.Builder.<EndermanLordEntity>create(EndermanLordEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 2.9F)
					.eyeHeight(2.55F));

	public static final EntityType<MixedLordEntity> MIXED_LORD = boss("mixed_lord",
			EntityType.Builder.<MixedLordEntity>create(MixedLordEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 1.95F)
					.eyeHeight(1.74F));

	public static final EntityType<PillagerLordEntity> PILLAGER_LORD = boss("pillager_lord",
			EntityType.Builder.<PillagerLordEntity>create(PillagerLordEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 1.95F));

	/** Premier zombie custom (MOB.md) : pas encore dans les vagues des portails. */
	public static final EntityType<CastoffEntity> CASTOFF = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("castoff"),
			EntityType.Builder.<CastoffEntity>create(CastoffEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 1.95F)
					.eyeHeight(1.74F)
					.maxTrackingRange(8)
					.build("castoff"));

	public static final EntityType<WoodlouseEntity> WOODLOUSE = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("woodlouse"),
			EntityType.Builder.<WoodlouseEntity>create(WoodlouseEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.5F, 0.95F)
					.eyeHeight(0.8F)
					.maxTrackingRange(8)
					.build("woodlouse"));

	public static final EntityType<ShovelerEntity> SHOVELER = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("shoveler"),
			EntityType.Builder.<ShovelerEntity>create(ShovelerEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 2.1F)
					.eyeHeight(1.9F)
					.maxTrackingRange(8)
					.build("shoveler"));

	public static final EntityType<DiverEntity> DIVER = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("diver"),
			EntityType.Builder.<DiverEntity>create(DiverEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 2.0F)
					.eyeHeight(1.75F)
					.maxTrackingRange(8)
					.build("diver"));

	public static final EntityType<GatekeeperEntity> GATEKEEPER = Registry.register(Registries.ENTITY_TYPE,
			MobInvasion.id("gatekeeper"),
			EntityType.Builder.<GatekeeperEntity>create(GatekeeperEntity::new, SpawnGroup.MONSTER)
					.dimensions(0.6F, 2.1F)
					.eyeHeight(1.9F)
					.maxTrackingRange(8)
					.build("gatekeeper"));

	private ModEntities() {
	}

	private static <T extends Entity> EntityType<T> boss(String name, EntityType.Builder<T> builder) {
		return Registry.register(Registries.ENTITY_TYPE, MobInvasion.id(name), builder.maxTrackingRange(10).build(name));
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(CASTOFF, CastoffEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(WOODLOUSE, WoodlouseEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SHOVELER, ShovelerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DIVER, DiverEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GATEKEEPER, GatekeeperEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ZOMBIE_LORD, ZombieLordEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SKELETON_LORD, SkeletonLordEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CREEPER_LORD, CreeperLordEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DROWNED_LORD, DrownedLordEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(NETHER_LORD, NetherLordEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ENDERMAN_LORD, EndermanLordEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MIXED_LORD, MixedLordEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PILLAGER_LORD, PillagerLordEntity.createAttributes());
	}
}
