package net.melvunx.mobinvasion.mob;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Le Pelleteur (grade C) : un zombie de carrière dont le bras est une foreuse à bobine cyan.
 * Statistiques : tableau de MOB.md §2 (dégâts du niveau Normal). {@code mine} sert au
 * creusement, {@code chain} à l'attaque en chaîne et {@code drill_spin} à l'annonce pendant la poursuite.
 */
public class ShovelerEntity extends ModZombieEntity {
	private static final double HEALTH = 30;
	private static final double DAMAGE = 5;
	/** Provisoire : MOB.md (point 20) ne chiffre pas sa vitesse ; même marche lente que le Rebut. */
	private static final double SPEED = 0.18;
	private static final double ARMOR = 2;
	private static final double FOLLOW_RANGE = 35;
	/** La bobine et le foret dépassent du corps, et le foret tombe jusqu'à un bloc de côté à sa mort. */
	private static final double VISIBILITY_MARGIN = 1.0;
	/** La mort « c » dure 1,8 s (le foret se détache), les deux autres 1,5 s. */
	private static final int LONG_DEATH_VARIANT = 2;
	private static final int LONG_DEATH_TICKS = 36;
	/** Annonce : tant qu'il poursuit un joueur, la foreuse tourne (1 s) toutes les 3 s. */
	private static final int SPIN_INTERVAL_TICKS = 60;
	/** Il se souvient d'un joueur hors de vue 20 s (3 s en vanilla), le temps de percer plusieurs couches. */
	private static final int UNSEEN_MEMORY_TICKS = 400;
	/** Un coup sur quatre : 4 touches à 40 % en 2 s, puis 1 s de répit. Valeurs à ajuster en jeu. */
	private static final ChainAttack CHAIN = new ChainAttack("chain", 0.25F, 45, 11, 0.4F, 20, 0.3);
	private static final TrackedData<Integer> MINING =
			DataTracker.registerData(ShovelerEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final int GOAL_PRIORITY = 1;

	private int spinCooldown;

	public ShovelerEntity(EntityType<? extends ZombieEntity> type, World world) {
		super(type, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(MINING, BreakBlocksGoal.NONE);
	}

	/** Avant le but d'attaque (priorité 2) : quand un mur le bloque, il creuse au lieu de tourner en rond. */
	@Override
	protected void initCustomGoals() {
		super.initCustomGoals();
		goalSelector.add(GOAL_PRIORITY, new BreakBlocksGoal(this, direction -> dataTracker.set(MINING, direction)));
		// Passe avant le ciblage vanilla des joueurs (priorité 2), qui oublie au bout de 3 s sans les voir
		targetSelector.add(GOAL_PRIORITY, new ActiveTargetGoal<>(this, PlayerEntity.class, true)
				.setMaxTimeWithoutVisibility(UNSEEN_MEMORY_TICKS));
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (spinCooldown > 0) {
			spinCooldown--;
		} else if (getTarget() instanceof PlayerEntity player && player.isAlive() && !isBusy()
				&& dataTracker.get(MINING) == BreakBlocksGoal.NONE && !isInAttackRange(player)) {
			playVariant("drill_spin");
			spinCooldown = SPIN_INTERVAL_TICKS;
		}
	}

	@Override
	protected String[] extraActions() {
		return new String[]{"drill_spin"};
	}

	@Override
	protected ChainAttack chainAttack() {
		return CHAIN;
	}

	/** {@code mine_a} devant, {@code mine_b} vers le haut, {@code mine_c} vers le bas. */
	@Nullable
	@Override
	protected String overrideAnimation() {
		int direction = dataTracker.get(MINING);
		return direction == BreakBlocksGoal.NONE ? null : "mine_" + "abc".charAt(direction);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return ZombieEntity.createZombieAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, DAMAGE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, SPEED)
				.add(EntityAttributes.GENERIC_ARMOR, ARMOR)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, FOLLOW_RANGE)
				.add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0);
	}

	@Override
	public String assetName() {
		return "shoveler";
	}

	@Override
	protected String moveAnimation() {
		return "walk";
	}

	@Override
	protected int attackHitTick() {
		return 8;
	}

	@Override
	protected int deathTicks() {
		return deathVariant() == LONG_DEATH_VARIANT ? LONG_DEATH_TICKS : super.deathTicks();
	}

	@Override
	public Box getVisibilityBoundingBox() {
		return super.getVisibilityBoundingBox().expand(VISIBILITY_MARGIN);
	}
}
