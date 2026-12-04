package net.melvunx.mobinvasion.portal;

import net.melvunx.mobinvasion.portal.spawn.PortalPlacement;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

import java.util.Locale;

/** Ouverture d'un portail rituel par un joueur : vérifie les conditions puis crée le portail. */
public final class RitualActivation {
	public enum Result {
		OPENED, WRONG_DIMENSION, PEACEFUL, NOT_NIGHT, BAD_SURFACE, ALREADY_ACTIVE, NO_SPACE;

		public String translationKey() {
			return "message.mob-invasion.ritual." + name().toLowerCase(Locale.ROOT);
		}
	}

	private RitualActivation() {
	}

	/**
	 * @param clicked bloc visé par le joueur
	 * @param side    face visée
	 */
	public static Result tryOpen(ServerWorld world, EntityType<PortalEntity> entityType, Identifier typeId,
								 ServerPlayerEntity player, BlockPos clicked, Direction side) {
		if (world.getRegistryKey() != World.OVERWORLD) {
			return Result.WRONG_DIMENSION;
		}
		if (world.getDifficulty() == Difficulty.PEACEFUL) {
			return Result.PEACEFUL;
		}
		if (!NightCycle.isNight(world)) {
			return Result.NOT_NIGHT;
		}

		// Viser de l'herbe haute ou une couche de neige fine revient à viser le sol qui la porte
		BlockState state = world.getBlockState(clicked);
		boolean plant = state.isReplaceable() && state.getCollisionShape(world, clicked).isEmpty()
				&& state.getFluidState().isEmpty();
		if (!plant && side != Direction.UP) {
			return Result.BAD_SURFACE;
		}
		BlockPos pos = plant ? clicked : clicked.up();
		if (!world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), Direction.UP)) {
			return Result.BAD_SURFACE;
		}

		PortalActivationState activations = PortalActivationState.get(world.getServer());
		long day = NightCycle.dayNumber(world);
		if (activations.isActive(player.getUuid(), day)) {
			return Result.ALREADY_ACTIVE;
		}

		Direction facing = player.getHorizontalFacing().getOpposite();
		boolean fits = PortalTypes.get(typeId)
				.map(type -> PortalPlacement.canPlace(world, entityType, type, pos, facing))
				.orElse(false);
		if (!fits) {
			return Result.NO_SPACE;
		}

		PortalEntity portal = PortalEntity.spawn(world, entityType, typeId, PortalOrigin.RITUAL,
				pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, facing.asRotation());
		portal.setActivator(player.getUuid());
		activations.activate(player.getUuid(), portal.getUuid(), day);
		return Result.OPENED;
	}
}
