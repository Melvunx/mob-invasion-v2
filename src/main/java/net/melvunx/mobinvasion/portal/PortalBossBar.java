package net.melvunx.mobinvasion.portal;

import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.List;

/** Barre de progression d'un portail, montrée aux joueurs proches (option désactivée par défaut). */
class PortalBossBar {
	private static final String TITLE_KEY = "bossbar.mob-invasion.portal";
	private static final int PLAYER_REFRESH_TICKS = 10;

	private final ServerBossBar bar = new ServerBossBar(Text.empty(), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);

	void tick(PortalEntity portal, ServerWorld world, PortalType type, float progress) {
		ModConfig config = ModConfig.get();
		if (!config.portalBossBarEnabled() || portal.getWave() == 0) {
			clear();
			return;
		}
		bar.setName(Text.translatable(TITLE_KEY,
				Text.translatable(portal.getPortalType().toTranslationKey("portal_type")),
				portal.getWave(), type.waves(portal.getDifficulty()).size()));
		bar.setPercent(progress);
		if (portal.age % PLAYER_REFRESH_TICKS == 0 || bar.getPlayers().isEmpty()) {
			updatePlayers(portal, world, Balance.PORTAL_BOSS_BAR_RADIUS);
		}
	}

	private void updatePlayers(PortalEntity portal, ServerWorld world, double radius) {
		List<ServerPlayerEntity> nearby = world.getPlayers(player -> player.isInRange(portal, radius));
		for (ServerPlayerEntity player : List.copyOf(bar.getPlayers())) {
			if (!nearby.contains(player)) {
				bar.removePlayer(player);
			}
		}
		nearby.forEach(bar::addPlayer);
	}

	void clear() {
		bar.clearPlayers();
	}
}
