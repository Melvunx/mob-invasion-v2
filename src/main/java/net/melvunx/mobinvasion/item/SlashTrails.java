package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * Les traînées de coup, envoyées par le serveur. Avec un nombre de particules à 0, le jeu lit les trois « écarts »
 * comme une vitesse : on s'en sert pour transmettre l'angle du coup et l'id de l'attaquant (le client dessine plus
 * petit et plus transparent les traînées du joueur en première personne).
 */
public final class SlashTrails {
	/** Hauteur d'une traînée d'épée ou de hache, en part de la taille de l'attaquant. */
	private static final double HEIGHT = 0.6;
	/** L'onde de la pelle est posée juste au-dessus du sol, pour ne pas scintiller avec lui. */
	private static final double GROUND_OFFSET = 0.08;
	/** Hauteur du centre de l'image des débris au-dessus de son sol, en part de sa demi-largeur. */
	private static final double DEBRIS_LIFT = 0.6;

	private SlashTrails() {
	}

	/**
	 * Coup porté avec l'objet en main principale : épée, hache ou pelle. Les mobs n'ont de traînée qu'avec une épée
	 * ou une pelle.
	 */
	public static void hit(LivingEntity attacker, Entity target) {
		HitColor color = color(attacker, target);
		if (!(attacker.getWorld() instanceof ServerWorld world)) {
			return;
		}
		ItemStack weapon = attacker.getMainHandStack();
		if (weapon.getItem() instanceof SwordItem) {
			swing(world, attacker, ModParticles.slash(ModParticles.SLASH_SWORD, color));
		} else if (weapon.getItem() instanceof AxeItem && attacker instanceof PlayerEntity) {
			swing(world, attacker, ModParticles.slash(ModParticles.SLASH_AXE, color));
		} else if (weapon.getItem() instanceof ShovelItem) {
			// Onde au sol sous la cible, et débris qui en jaillissent
			Vec3d ground = new Vec3d(target.getX(), target.getY() + GROUND_OFFSET, target.getZ());
			spawn(world, ModParticles.slash(ModParticles.SLASH_SHOVEL, color), attacker, ground);
			// L'image des débris a son sol près du bas : on la remonte pour qu'il tombe au niveau du vrai
			spawn(world, ModParticles.slash(ModParticles.SLASH_SHOVEL_DEBRIS, color), attacker,
					ground.add(0, Balance.SLASH_DEBRIS_SIZE * DEBRIS_LIFT, 0));
		}
	}

	/** Seuls les joueurs ont des traînées colorées : la couleur leur signale leurs bonus. */
	private static HitColor color(LivingEntity attacker, Entity target) {
		if (attacker instanceof PlayerEntity player && target instanceof LivingEntity living) {
			return HitColor.of(living, player, BonusHits.isCritical(player, living));
		}
		return HitColor.WHITE;
	}

	/** Traînée devant l'attaquant, dans la direction qu'il regarde. */
	public static void swing(ServerWorld world, LivingEntity attacker, SimpleParticleType type) {
		Vec3d forward = Vec3d.fromPolar(0, attacker.getHeadYaw()).multiply(Balance.SLASH_REACH);
		spawn(world, type, attacker, attacker.getPos().add(forward.x, attacker.getHeight() * HEIGHT, forward.z));
	}

	/** Anneau du Tourbillon, centré sur le joueur. */
	public static void whirl(ServerWorld world, LivingEntity attacker) {
		spawn(world, ModParticles.SLASH_WHIRL, attacker,
				new Vec3d(attacker.getX(), attacker.getBodyY(0.5), attacker.getZ()));
	}

	private static void spawn(ServerWorld world, SimpleParticleType type, LivingEntity attacker, Vec3d pos) {
		world.spawnParticles(type, pos.x, pos.y, pos.z, 0, attacker.getHeadYaw(), attacker.getId(), 0, 1.0);
	}
}
