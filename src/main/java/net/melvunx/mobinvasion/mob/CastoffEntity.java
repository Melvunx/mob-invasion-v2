package net.melvunx.mobinvasion.mob;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Le Rebut (grade D) : un zombie lent dont la plaque d'épaule absorbe le premier coup.
 * Statistiques et butin : tableau de MOB.md §2 (les objets pas encore créés manquent au butin).
 */
public class CastoffEntity extends ModZombieEntity {
	private static final TrackedData<Boolean> PLATE =
			DataTracker.registerData(CastoffEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final String NBT_PLATE = "ShoulderPlate";

	private static final double HEALTH = 20;
	private static final double DAMAGE = 3;
	private static final double SPEED = 0.18;
	private static final double ARMOR = 1;
	private static final double FOLLOW_RANGE = 35;

	public CastoffEntity(EntityType<? extends ZombieEntity> type, World world) {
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
		return "castoff";
	}

	@Override
	protected String moveAnimation() {
		return "walk";
	}

	@Override
	protected int attackHitTick() {
		return 9;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(PLATE, true);
	}

	public boolean hasShoulderPlate() {
		return dataTracker.get(PLATE);
	}

	/** Le premier coup porté par un être vivant fait tomber la plaque, sans dégâts. */
	@Override
	public boolean damage(DamageSource source, float amount) {
		if (!getWorld().isClient() && hasShoulderPlate() && source.getAttacker() instanceof LivingEntity
				&& !isInvulnerableTo(source)) {
			dataTracker.set(PLATE, false);
			playSound(SoundEvents.ITEM_SHIELD_BREAK, 0.8F, 1.2F);
			return false;
		}
		return super.damage(source, amount);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean(NBT_PLATE, hasShoulderPlate());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (nbt.contains(NBT_PLATE)) {
			dataTracker.set(PLATE, nbt.getBoolean(NBT_PLATE));
		}
	}
}
