package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.client.render.GeoHelmetRenderer;
import net.melvunx.mobinvasion.item.GeoHelmetItem;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import net.fabricmc.api.ClientModInitializer;
import net.melvunx.mobinvasion.client.render.RibShardRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.melvunx.mobinvasion.client.render.StowedShieldFeature;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.melvunx.mobinvasion.client.compass.CompassClient;
import net.melvunx.mobinvasion.client.render.BeaconRenderer;
import net.melvunx.mobinvasion.client.render.BoundRecallRenderer;
import net.melvunx.mobinvasion.client.render.NetherIgniterRenderer;
import net.melvunx.mobinvasion.client.render.ZombieMobRenderer;
import net.melvunx.mobinvasion.client.render.TemporaryPortalRenderer;
import net.melvunx.mobinvasion.client.render.PortalRenderer;
import net.melvunx.mobinvasion.client.render.StabilizerRenderer;
import net.melvunx.mobinvasion.client.screen.StabilizerScreen;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.BeaconItem;
import net.melvunx.mobinvasion.item.BoundRecallItem;
import net.melvunx.mobinvasion.item.NetherIgniterItem;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.registry.ModBlocks;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.CreeperEntityRenderer;
import net.minecraft.client.render.entity.DrownedEntityRenderer;
import net.minecraft.client.render.entity.EndermanEntityRenderer;
import net.minecraft.client.render.entity.StrayEntityRenderer;
import net.minecraft.client.render.entity.VindicatorEntityRenderer;
import net.minecraft.client.render.entity.WitherSkeletonEntityRenderer;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

public class MobInvasionClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Sur un serveur distant, les réglages d'affichage viennent du fichier du joueur
		ModConfig.load(FabricLoader.getInstance().getConfigDir());

		EntityRendererRegistry.register(ModEntities.PORTAL, PortalRenderer::new);
		// Provisoire : le rendu d'un zombie, agrandi par l'attribut d'échelle
		EntityRendererRegistry.register(ModEntities.ZOMBIE_LORD, ZombieEntityRenderer::new);
		// TEMP : boss provisoires, rendus comme leur mob vanilla
		EntityRendererRegistry.register(ModEntities.SKELETON_LORD, StrayEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.CREEPER_LORD, CreeperEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.DROWNED_LORD, DrownedEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.NETHER_LORD, WitherSkeletonEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.ENDERMAN_LORD, EndermanEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.MIXED_LORD, ZombieEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.PILLAGER_LORD, VindicatorEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.LINKED_PORTAL, TemporaryPortalRenderer::new);
		EntityRendererRegistry.register(ModEntities.NETHER_IGNITER_PORTAL, TemporaryPortalRenderer::new);
		EntityRendererRegistry.register(ModEntities.DEATH_PORTAL, TemporaryPortalRenderer::new);
		EntityRendererRegistry.register(ModEntities.CASTOFF, context -> new ZombieMobRenderer<>(context, 0.5F, false));
		EntityRendererRegistry.register(ModEntities.WOODLOUSE, context -> new ZombieMobRenderer<>(context, 0.3F, false));
		EntityRendererRegistry.register(ModEntities.SHOVELER, context -> new ZombieMobRenderer<>(context, 0.5F, true));
		EntityRendererRegistry.register(ModEntities.DIVER, context -> new ZombieMobRenderer<>(context, 0.5F, true));
		EntityRendererRegistry.register(ModEntities.GATEKEEPER, context -> new ZombieMobRenderer<>(context, 0.6F, true));
		DiverPull.register();
		registerGeoHelmets();
		registerStabilizer();
		registerBeacons();
		registerBoundRecall();
		PlayerGestures.register();
		StunClient.register();
		DoorShieldClient.register();
		RibLauncherKeys.register();
		RibWheelClient.register();
		BonusHitParticle.register();
		TornadoParticle.register();
		SlashParticle.register();
		RibLauncherClient.register();
		// Apparence provisoire : la texture de la munition, face à la caméra
		EntityRendererRegistry.register(ModEntities.RIB_SHARD, RibShardRenderer::new);
		RibShardRenderer.registerModels();
		RibDrumClient.register();
		StuckShardsClient.register();
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof PlayerEntityRenderer player) {
				helper.register(new StowedShieldFeature(player));
			}
		});
		DrillClient.register();
		DrillWalk.register();
		CompassClient.register();
		DeathPortalClient.register();
	}

	/** Stabilisateur : cristal GeckoLib et interface. */
	private static void registerStabilizer() {
		BlockEntityRendererFactories.register(ModBlocks.STABILIZER_ENTITY, context -> new StabilizerRenderer());
		HandledScreens.register(ModBlocks.STABILIZER_SCREEN_HANDLER, StabilizerScreen::new);
	}

	/** Rappel lié : modèle 3D GeckoLib, animé près des portails. */
	private static void registerBoundRecall() {
		BoundRecallItem.setClientHooks(() -> {
			var world = MinecraftClient.getInstance().world;
			return world == null ? null : world.getRegistryKey();
		}, () -> {
			var player = MinecraftClient.getInstance().player;
			return player != null && player.isCreative();
		}, () -> {
			var world = MinecraftClient.getInstance().world;
			return world == null ? 0L : world.getTime();
		});
		BoundRecallItem.setClientRenderer((item, consumer) -> consumer.accept(new GeoRenderProvider() {
			private BoundRecallRenderer renderer;

			@Override
			public BuiltinModelItemRenderer getGeoItemRenderer() {
				if (renderer == null) {
					renderer = new BoundRecallRenderer();
				}
				return renderer;
			}
		}));
	}

	private static void registerGeoHelmets() {
		GeoHelmetItem.setClientHooks((item, consumer) -> consumer.accept(new GeoRenderProvider() {
			private GeoHelmetRenderer renderer;

			@Override
			public <T extends LivingEntity> BipedEntityModel<?> getGeoArmorRenderer(@Nullable T entity, ItemStack stack,
					@Nullable EquipmentSlot slot, @Nullable BipedEntityModel<T> original) {
				if (renderer == null) {
					renderer = new GeoHelmetRenderer();
				}
				return renderer;
			}
		}));
	}

	private static void registerBeacons() {
		BeaconSignalDetector detector = new BeaconSignalDetector();
		ClientTickEvents.END_CLIENT_TICK.register(detector::tick);
		registerNetherIgniter(detector);
		BeaconItem.setClientHooks(detector::signal, (item, consumer) -> consumer.accept(new GeoRenderProvider() {
			private BeaconRenderer renderer;

			@Override
			public BuiltinModelItemRenderer getGeoItemRenderer() {
				// Créé au premier rendu : le jeu n'a pas fini de charger avant
				if (renderer == null) {
					renderer = new BeaconRenderer();
				}
				return renderer;
			}
		}));
	}

	/** Allumeur du Nether : la recharge suit celle du joueur local, les interférences celles des balises. */
	private static void registerNetherIgniter(BeaconSignalDetector detector) {
		NetherIgniterItem.setClientHooks(() -> {
			var player = MinecraftClient.getInstance().player;
			return player != null && player.getItemCooldownManager().isCoolingDown(ModItems.NETHER_IGNITER);
		}, detector::signal, (item, consumer) -> consumer.accept(new GeoRenderProvider() {
			private NetherIgniterRenderer renderer;

			@Override
			public BuiltinModelItemRenderer getGeoItemRenderer() {
				if (renderer == null) {
					renderer = new NetherIgniterRenderer();
				}
				return renderer;
			}
		}));
	}
}
