package net.melvunx.mobinvasion.mob;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Le Pelleteur (grade C) : un zombie de carrière dont le bras est une foreuse à bobine cyan.
 * Statistiques : tableau de MOB.md §2 (dégâts du niveau Normal). Les animations {@code mine} et {@code drill_spin}
 * sont livrées mais pas encore utilisées : leur rôle (préavis, creusement) reste à décider avec Melvin.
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

	public ShovelerEntity(EntityType<? extends ZombieEntity> type, World world) {
		super(type, world);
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
