package net.melvunx.mobinvasion.stabilizer;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestType;

/**
 * Zone protégée des portails naturels. Les stabilisateurs allumés sont des « points d'intérêt » vanilla :
 * le jeu les retient avec le monde, même chunk déchargé, et les retire quand l'état change.
 */
public final class StabilizerProtection {
	public static final RegistryKey<PointOfInterestType> POI_KEY =
			RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, MobInvasion.id("stabilizer"));

	private StabilizerProtection() {
	}

	/** Distance horizontale : un stabilisateur en surface protège aussi les grottes sous la base. */
	public static boolean isProtected(ServerWorld world, BlockPos pos) {
		int radius = ModConfig.get().stabilizerRadius();
		return world.getPointOfInterestStorage()
				.getInSquare(type -> type.matchesKey(POI_KEY), pos, radius, PointOfInterestStorage.OccupationStatus.ANY)
				.anyMatch(poi -> {
					double dx = poi.getPos().getX() - pos.getX();
					double dz = poi.getPos().getZ() - pos.getZ();
					return dx * dx + dz * dz <= (double) radius * radius;
				});
	}
}
