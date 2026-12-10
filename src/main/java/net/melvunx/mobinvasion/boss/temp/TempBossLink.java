package net.melvunx.mobinvasion.boss.temp;

import net.melvunx.mobinvasion.boss.BossBond;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * TEMP : ce que les boss provisoires partagent (lien avec le portail, récompense, barre de vie, aube).
 * Les boss héritent de mobs vanilla différents, d'où un objet délégué plutôt qu'une classe mère.
 */
public final class TempBossLink {
	private static final String NBT_BOND = "PortalBond";
	private static final int VANISH_PARTICLES = 80;

	// Statistiques provisoires, les mêmes que le seigneur zombie
	private static final double HEALTH = 100;
	private static final double DAMAGE = 8;
	private static final double ARMOR = 4;
	private static final double KNOCKBACK_RESISTANCE = 0.8;
	private static final double FOLLOW_RANGE = 64;
	static final int EXPERIENCE = 50;

	private final MobEntity boss;
	private final ServerBossBar bossBar = new ServerBossBar(Text.empty(), BossBar.Color.GREEN, BossBar.Style.PROGRESS);
	@Nullable
	private BossBond bond;

	TempBossLink(MobEntity boss) {
		this.boss = boss;
	}

	static DefaultAttributeContainer.Builder attributes(DefaultAttributeContainer.Builder vanilla, double scale) {
		return vanilla
				.add(EntityAttributes.GENERIC_MAX_HEALTH, HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, DAMAGE)
				.add(EntityAttributes.GENERIC_ARMOR, ARMOR)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, FOLLOW_RANGE)
				.add(EntityAttributes.GENERIC_SCALE, scale);
	}

	void bind(PortalEntity portal, @Nullable Identifier rewardTable) {
		bond = BossBond.of(portal, rewardTable);
	}

	/** À appeler après le tick du mob. */
	void tick() {
		if (!(boss.getWorld() instanceof ServerWorld world) || !boss.isAlive()) {
			return;
		}
		if (bond != null && bond.isDawnPassed(world)) {
			vanish(world);
			return;
		}
		bossBar.setName(boss.getDisplayName());
		bossBar.setPercent(boss.getHealth() / boss.getMaxHealth());
	}

	/** L'aube chasse le boss : aucune récompense. */
	private void vanish(ServerWorld world) {
		world.spawnParticles(ParticleTypes.REVERSE_PORTAL, boss.getX(), boss.getBodyY(0.5), boss.getZ(),
				VANISH_PARTICLES, 0.5, 1.0, 0.5, 0.05);
		boss.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0F, 0.5F);
		bond.notifyActivator(world, Text.translatable(BossBond.VANISH_KEY, boss.getDisplayName()).formatted(Formatting.GRAY));
		boss.discard();
	}

	void onDeath() {
		if (bond != null && boss.getWorld() instanceof ServerWorld world) {
			bond.reward(world, boss);
			bond.release(world);
		}
	}

	/** Disparition (aube, Paisible, commande) : le joueur ne doit pas rester bloqué. */
	void onRemove(Entity.RemovalReason reason) {
		bossBar.clearPlayers();
		if (reason.shouldDestroy() && bond != null && boss.getWorld() instanceof ServerWorld world) {
			bond.release(world);
		}
	}

	void startTracking(ServerPlayerEntity player) {
		bossBar.addPlayer(player);
	}

	void stopTracking(ServerPlayerEntity player) {
		bossBar.removePlayer(player);
	}

	void writeNbt(NbtCompound nbt) {
		if (bond != null) {
			nbt.put(NBT_BOND, bond.writeNbt());
		}
	}

	void readNbt(NbtCompound nbt) {
		bond = nbt.contains(NBT_BOND) ? BossBond.fromNbt(nbt.getCompound(NBT_BOND)) : null;
	}
}
