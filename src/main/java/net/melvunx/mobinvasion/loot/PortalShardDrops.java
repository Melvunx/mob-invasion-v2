package net.melvunx.mobinvasion.loot;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.portal.wave.PortalMobSpawner;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameRules;

/** Les mobs sortis d'un portail ont une chance de lâcher un fragment quand un joueur les tue. */
public final class PortalShardDrops {
	private PortalShardDrops() {
	}

	public static void onDeath(LivingEntity entity) {
		if (entity.getWorld() instanceof ServerWorld world
				&& entity.getCommandTags().contains(PortalMobSpawner.MOB_TAG)
				// Règle vanilla des bâtons de blaze : un joueur (ou son loup) l'a blessé dans les 5 dernières secondes.
				// Sans elle, il suffirait d'attendre que le soleil fasse tomber les fragments.
				&& entity.getPrimeAdversary() instanceof PlayerEntity
				&& world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT)
				&& world.random.nextDouble() < ModConfig.get().portalShardDropChance()) {
			entity.dropItem(ModItems.PORTAL_SHARD);
		}
	}
}
