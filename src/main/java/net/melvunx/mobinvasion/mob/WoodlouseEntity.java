package net.melvunx.mobinvasion.mob;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Le Cloporte (grade D) : petit, rapide et fragile, un seau sur la tête.
 * Statistiques : tableau de MOB.md §2 ; vitesse d'un bébé zombie vanilla (MOB.md, point incertain 19).
 * Son saut d'attaque est dans l'animation : le code ne le pousse pas.
 */
public class WoodlouseEntity extends ModZombieEntity {
	private static final double HEALTH = 12;
	private static final double DAMAGE = 3;
	/** Vitesse du zombie (0,23) augmentée de 50 %, comme un bébé. */
	private static final double SPEED = 0.345;
	private static final double ARMOR = 0;
	private static final double FOLLOW_RANGE = 35;
	/** À sa mort, le seau roule à environ un bloc : marge pour qu'il reste dessiné au bord de l'écran. */
	private static final double VISIBILITY_MARGIN = 1.0;
	/** Voix plus aiguë, à sa taille. */
	private static final float PITCH_BONUS = 0.5F;

	public WoodlouseEntity(EntityType<? extends ZombieEntity> type, World world) {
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
		return "woodlouse";
	}

	@Override
	protected String moveAnimation() {
		return "run";
	}

	@Override
	protected int attackHitTick() {
		return 8;
	}

	@Override
	public float getSoundPitch() {
		return super.getSoundPitch() + PITCH_BONUS;
	}

	@Override
	public Box getVisibilityBoundingBox() {
		return super.getVisibilityBoundingBox().expand(VISIBILITY_MARGIN);
	}
}
