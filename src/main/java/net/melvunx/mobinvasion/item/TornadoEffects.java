package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * Les particules de la Tornade, envoyées par le serveur : des volutes et de la poussière qui tournent autour du
 * porteur ({@code client/TornadoParticle}), et des éclats du bloc qu'il a sous les pieds (particule vanilla
 * {@code block} : sable, herbe, neige… sans rien dessiner).
 */
final class TornadoEffects {
	private static final int INTERVAL_TICKS = 2;
	/** Étages de l'entonnoir, voir {@code client/TornadoParticle}. */
	private static final int LEVELS = 4;
	/** Décalages (radians) qui dispersent les volutes d'une salve à l'autre et d'un étage à l'autre. */
	private static final double ANGLE_PER_TICK = 1.9;
	private static final double ANGLE_PER_LEVEL = 1.6;
	private static final int DEBRIS_POINTS = 4;
	private static final double DEBRIS_RADIUS = 1.2;

	private TornadoEffects() {
	}

	static void spawn(ServerPlayerEntity player, int elapsed) {
		if (elapsed % INTERVAL_TICKS != 0 || !ModConfig.get().tornadoParticlesEnabled()) {
			return;
		}
		ServerWorld world = player.getServerWorld();
		double angle = elapsed * ANGLE_PER_TICK;
		for (int level = 0; level < LEVELS; level++) {
			orbit(world, player, ModParticles.TORNADO_WISP, angle + level * ANGLE_PER_LEVEL, level);
		}
		orbit(world, player, ModParticles.TORNADO_DUST, angle + Math.PI, world.random.nextInt(LEVELS));
		orbit(world, player, ModParticles.TORNADO_DUST, angle + Math.PI / 2, world.random.nextInt(LEVELS));
		debris(world, player, angle);
	}

	private static void orbit(ServerWorld world, ServerPlayerEntity player, SimpleParticleType type, double angle, int level) {
		// Nombre 0 : le « décalage » est lu comme la vitesse par le client, qui y trouve ces trois valeurs
		world.spawnParticles(type, player.getX(), player.getY(), player.getZ(), 0, player.getId(), angle, level, 1.0);
	}

	private static void debris(ServerWorld world, ServerPlayerEntity player, double angle) {
		BlockState ground = world.getBlockState(BlockPos.ofFloored(player.getX(), player.getY() - 0.2, player.getZ()));
		if (ground.getRenderType() == BlockRenderType.INVISIBLE) {
			return;
		}
		BlockStateParticleEffect effect = new BlockStateParticleEffect(ParticleTypes.BLOCK, ground);
		for (int i = 0; i < DEBRIS_POINTS; i++) {
			double a = angle + i * 2 * Math.PI / DEBRIS_POINTS;
			world.spawnParticles(effect, player.getX() + Math.cos(a) * DEBRIS_RADIUS, player.getY() + 0.1,
					player.getZ() + Math.sin(a) * DEBRIS_RADIUS, 2, 0.15, 0.05, 0.15, 0.05);
		}
	}
}
