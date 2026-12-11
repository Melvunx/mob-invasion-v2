package net.melvunx.mobinvasion.travel;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.TeleportTarget;

/** Retour au point de réapparition du joueur (lit, ancre, sinon spawn du monde), sans changer de dimension. */
public final class Recall {
	public static final String MISSING_SPAWN_KEY = "message.mob-invasion.teleport.missing_spawn";
	public static final String NO_SPAWN_HERE_KEY = "message.mob-invasion.teleport.no_spawn_here";
	private static final int PARTICLES = 40;

	private Recall() {
	}

	/**
	 * Ramène le joueur à son point d'apparition, seulement s'il est dans la dimension où il se trouve.
	 * Sans lit ni ancre, ce point est le spawn du monde, donc dans l'Overworld.
	 *
	 * @return faux si le rappel est refusé : rien ne s'est passé
	 */
	public static boolean toSpawnPoint(ServerPlayerEntity player) {
		if (player.getSpawnPointDimension() != player.getServerWorld().getRegistryKey()) {
			return false;
		}
		// « alive » à vrai : le jeu ne consomme pas de charge d'ancre de réapparition
		TeleportTarget target = player.getRespawnTarget(true, TeleportTarget.NO_OP);
		// Ancre détruite ou vide dans le Nether : le jeu renverrait au spawn de l'Overworld
		if (target.world() != player.getServerWorld()) {
			return false;
		}
		effects(player.getServerWorld(), player);
		player.stopRiding();
		player.teleportTo(target);
		// Sinon une chute interrompue par le rappel blesserait à l'arrivée
		player.onLanding();
		effects(player.getServerWorld(), player);
		if (target.missingRespawnBlock()) {
			player.sendMessage(Text.translatable(MISSING_SPAWN_KEY).formatted(Formatting.GRAY), false);
		}
		return true;
	}

	private static void effects(ServerWorld world, ServerPlayerEntity player) {
		world.spawnParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getBodyY(0.5), player.getZ(),
				PARTICLES, 0.3, 0.6, 0.3, 0.02);
		world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 0.8F);
	}
}
