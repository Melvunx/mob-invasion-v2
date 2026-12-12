package net.melvunx.mobinvasion.mob;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.item.DivingHelmetItem;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

/**
 * Immobilise le Plongeur pendant qu'il aspire (annonce, aspiration, fin) et pendant que son casque se brise.
 * Il prend les contrôles de déplacement et de regard : le but d'attaque s'arrête tout seul.
 * La traction elle-même est appliquée par le client du joueur visé ({@code client/DiverPull}).
 */
class DiverSuckGoal extends Goal {
	private static final int START_TICKS = 15;
	private static final int END_TICKS = 12;
	/** Arrivé à cette distance, le joueur n'est plus aspiré. */
	private static final double STOP_DISTANCE = 2;
	/** Marge au-delà de la portée avant de considérer que le joueur a fui. */
	private static final double ESCAPE_MARGIN = 2;
	private static final double SPRINT_BLOCKS_PER_TICK = 0.28;
	/** Le bout de la tornade : les particules ne commencent qu'après. */
	private static final double VORTEX_LENGTH = 2.4;
	private static final int PARTICLE_INTERVAL = 3;
	private static final double PARTICLE_SPEED = 0.25;

	private final DiverEntity diver;
	private int ticks;
	private int cooldown;
	private boolean done;

	DiverSuckGoal(DiverEntity diver) {
		this.diver = diver;
		setControls(EnumSet.of(Control.MOVE, Control.LOOK));
	}

	@Override
	public boolean shouldRunEveryTick() {
		return true;
	}

	@Override
	public boolean canStart() {
		if (diver.action() == DiverEntity.Action.HELMET_BREAK) {
			return true;
		}
		if (cooldown > 0) {
			// canStart n'est appelé qu'un tick sur deux
			cooldown -= 2;
			return false;
		}
		ModConfig config = ModConfig.get();
		if (diver.isPanicking() || diver.isBusy() || !(diver.getTarget() instanceof PlayerEntity player) || !player.isAlive()) {
			return false;
		}
		double distance = diver.distanceTo(player);
		return distance >= config.diverSuckMinDistance() && distance <= config.diverSuckMaxDistance()
				&& diver.getVisibilityCache().canSee(player);
	}

	@Override
	public boolean shouldContinue() {
		return !done;
	}

	@Override
	public void start() {
		done = false;
		ticks = 0;
		diver.consumeInterruption();
		if (diver.action() != DiverEntity.Action.HELMET_BREAK) {
			diver.rollActionVariant();
			diver.setAction(DiverEntity.Action.SUCK_START);
			diver.playSound(SoundEvents.ENTITY_BREEZE_INHALE, 1.0F, 0.8F);
		}
	}

	@Override
	public void tick() {
		diver.getNavigation().stop();
		LivingEntity target = diver.getTarget();
		if (target != null) {
			diver.getLookControl().lookAt(target, 30, 30);
		}
		DiverEntity.Action action = diver.action();
		// Le casque peut céder en pleine aspiration : son compteur est à part, pour jouer toute l'animation
		if (action == DiverEntity.Action.HELMET_BREAK) {
			diver.setSuckTarget(0, 0);
			if (--diver.breakTicks <= 0) {
				finish();
			}
			return;
		}
		ticks++;
		if (action == DiverEntity.Action.SUCK_END) {
			if (ticks >= END_TICKS) {
				finish();
			}
			return;
		}
		if (diver.consumeInterruption() || !canPull(target)) {
			endSuck();
		} else if (action == DiverEntity.Action.SUCK_START) {
			if (ticks >= START_TICKS) {
				ticks = 0;
				diver.setAction(DiverEntity.Action.SUCK);
				diver.setSuckTarget(target.getId(), pull(target));
			}
		} else if (ticks >= ModConfig.get().diverSuckTicks() || diver.distanceTo(target) <= STOP_DISTANCE) {
			endSuck();
		} else {
			// Recalculée à chaque tick : le casque peut être mis en pleine aspiration
			diver.setSuckTarget(target.getId(), pull(target));
			if (ticks % PARTICLE_INTERVAL == 0) {
				spawnParticles(target);
			}
		}
	}

	private boolean canPull(LivingEntity target) {
		return target != null && target.isAlive() && !target.isRemoved()
				&& diver.distanceTo(target) <= ModConfig.get().diverSuckMaxDistance() + ESCAPE_MARGIN
				&& diver.getVisibilityCache().canSee(target);
	}

	/** Un casque de plongée, quel qu'il soit, retient son porteur. */
	private static float pull(LivingEntity target) {
		ModConfig config = ModConfig.get();
		double pull = config.diverSuckPull() * SPRINT_BLOCKS_PER_TICK;
		if (target.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof DivingHelmetItem) {
			pull *= 1 - config.diverHelmetPullResistance();
		}
		return (float) pull;
	}

	private void endSuck() {
		ticks = 0;
		diver.setSuckTarget(0, 0);
		diver.setAction(DiverEntity.Action.SUCK_END);
	}

	private void finish() {
		done = true;
	}

	private void spawnParticles(LivingEntity target) {
		Vec3d eyes = diver.getEyePos();
		Vec3d toTarget = target.getPos().add(0, target.getHeight() / 2, 0).subtract(eyes);
		double length = toTarget.length();
		if (length <= VORTEX_LENGTH) {
			return;
		}
		Vec3d direction = toTarget.normalize();
		double along = VORTEX_LENGTH + diver.getRandom().nextDouble() * (length - VORTEX_LENGTH);
		Vec3d at = eyes.add(direction.multiply(along));
		// Nombre 0 : les trois valeurs deviennent une vitesse, ici vers le Plongeur
		((ServerWorld) diver.getWorld()).spawnParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0,
				-direction.x, -direction.y, -direction.z, PARTICLE_SPEED);
	}

	@Override
	public void stop() {
		diver.setSuckTarget(0, 0);
		diver.setAction(DiverEntity.Action.NONE);
		cooldown = ModConfig.get().diverSuckCooldownSeconds() * 20;
	}
}
