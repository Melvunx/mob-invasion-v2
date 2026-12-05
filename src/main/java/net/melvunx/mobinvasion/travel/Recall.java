package net.melvunx.mobinvasion.travel;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.TeleportTarget;

/** Retour au point de réapparition du joueur (lit, ancre, sinon spawn du monde). */
public final class Recall {
	public static final String MISSING_SPAWN_KEY = "message.mob-invasion.teleport.missing_spawn";
	private static final int PARTICLES = 40;

	private Recall() {
	}

	public static void toSpawnPoint(ServerPlayerEntity player) {
		// « alive » à vrai : le jeu ne consomme pas de charge d'ancre de réapparition
		TeleportTarget target = player.getRespawnTarget(true, TeleportTarget.NO_OP);
		effects(player.getServerWorld(), player);
		player.stopRiding();
		player.teleportTo(target);
		// Sinon une chute interrompue par le rappel blesserait à l'arrivée
		player.onLanding();
		effects(player.getServerWorld(), player);
		if (target.missingRespawnBlock()) {
			player.sendMessage(Text.translatable(MISSING_SPAWN_KEY).formatted(Formatting.GRAY), false);
		}
	}

	private static void effects(ServerWorld world, ServerPlayerEntity player) {
		world.spawnParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getBodyY(0.5), player.getZ(),
				PARTICLES, 0.3, 0.6, 0.3, 0.02);
		world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 0.8F);
	}
}
