package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.stabilizer.StabilizerBlock;
import net.melvunx.mobinvasion.stabilizer.StabilizerBlockEntity;
import net.melvunx.mobinvasion.stabilizer.StabilizerProtection;
import net.melvunx.mobinvasion.stabilizer.StabilizerScreenHandler;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.sound.BlockSoundGroup;

/** Enregistrement des blocs, de leurs block entities et de leurs interfaces. */
public final class ModBlocks {
	private static final int STABILIZER_LIGHT = 7;

	public static final Block STABILIZER = Registry.register(Registries.BLOCK, MobInvasion.id("stabilizer"),
			new StabilizerBlock(AbstractBlock.Settings.create()
					.mapColor(MapColor.IRON_GRAY)
					.sounds(BlockSoundGroup.METAL)
					.requiresTool()
					// Dureté 5 (bloc de fer), résistance aux explosions de l'obsidienne
					.strength(5.0F, 1200.0F)
					.luminance(state -> state.get(StabilizerBlock.LIT) ? STABILIZER_LIGHT : 0)
					.nonOpaque()));

	public static final BlockEntityType<StabilizerBlockEntity> STABILIZER_ENTITY = Registry.register(
			Registries.BLOCK_ENTITY_TYPE, MobInvasion.id("stabilizer"),
			BlockEntityType.Builder.<StabilizerBlockEntity>create(
					(pos, state) -> new StabilizerBlockEntity(ModBlocks.STABILIZER_ENTITY, pos, state),
					STABILIZER).build(null));

	public static final ScreenHandlerType<StabilizerScreenHandler> STABILIZER_SCREEN_HANDLER = Registry.register(
			Registries.SCREEN_HANDLER, MobInvasion.id("stabilizer"),
			new ScreenHandlerType<>(StabilizerScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

	private ModBlocks() {
	}

	public static void register() {
		StabilizerBlock.setEntityType(() -> STABILIZER_ENTITY);
		// Seuls les états allumés protègent
		PointOfInterestHelper.register(StabilizerProtection.POI_KEY.getValue(), 0, 1,
				STABILIZER.getStateManager().getStates().stream()
						.filter(state -> state.get(StabilizerBlock.LIT))
						.toList());
	}
}
