package net.melvunx.mobinvasion.mob;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Le Garde-porte (grade B) : un zombie abrité derrière une porte de cabine de foreuse. De face, la porte encaisse
 * les coups et les flèches à sa place ; le feu, les potions et les coups dans le dos passent. Quand elle a pris trop
 * de dégâts (la hache compte double), elle éclate : il perd de l'armure, court et frappe à mains nues.
 * Règles : MOB.md, point 25.
 */
public class GatekeeperEntity extends ModZombieEntity {
	/** État de la porte, synchronisé : le client masque ce qui n'existe plus. */
	public enum Door {
		INTACT, BREAKING, BROKEN
	}

	private static final double HEALTH = 55;
	private static final double ARMOR = 8;
	private static final double BROKEN_ARMOR_LOSS = 4;
	private static final double DAMAGE = 6;
	/** Provisoire (MOB.md point 21) : même marche lente que les autres zombies du mod. */
	private static final double SPEED = 0.18;
	private static final double FOLLOW_RANGE = 35;
	/** La porte et les morts débordent jusqu'à environ 2,5 blocs de la hitbox. */
	private static final double VISIBILITY_MARGIN = 2.5;
	private static final int BASH_HIT_TICK = 10;
	private static final int ATTACK_HIT_TICK = 8;
	private static final int BREAK_TICKS = 20;
	/** Les animations de mort durent 1,5 s, la variante « c » 1,8 s. */
	private static final int DEATH_TICKS = 30;
	private static final int LONG_DEATH_TICKS = 36;
	private static final int LONG_DEATH_VARIANT = 2;
	private static final float AXE_MULTIPLIER = 2;
	/** Délai entre deux coups comptés par la porte, comme l'invulnérabilité vanilla après un coup. */
	private static final int HIT_PROTECTION_TICKS = 20;
	private static final Identifier RUN_SPEED_ID = MobInvasion.id("gatekeeper_run_speed");
	private static final Identifier BROKEN_ARMOR_ID = MobInvasion.id("gatekeeper_broken_armor");
	private static final Identifier KNOCKBACK_RESISTANCE_ID = MobInvasion.id("gatekeeper_knockback_resistance");
	private static final String NBT_DOOR_DAMAGE = "DoorDamage";
	private static final String NBT_DOOR_BROKEN = "DoorBroken";

	private static final TrackedData<Integer> DOOR =
			DataTracker.registerData(GatekeeperEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Boolean> CRACKED =
			DataTracker.registerData(GatekeeperEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	private float doorDamage;
	private int breakTicks;

	public GatekeeperEntity(EntityType<? extends ZombieEntity> type, World world) {
		super(type, world);
		// Massif : il recule moins. Modificateur temporaire (non sauvegardé), pour que la config s'applique
		// aussi aux Garde-portes déjà dans le monde quand ils sont rechargés
		EntityAttributeInstance resistance = getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
		if (resistance != null) {
			resistance.addTemporaryModifier(new EntityAttributeModifier(KNOCKBACK_RESISTANCE_ID,
					ModConfig.get().gatekeeperKnockbackResistance(), EntityAttributeModifier.Operation.ADD_VALUE));
		}
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(DOOR, Door.INTACT.ordinal());
		builder.add(CRACKED, false);
	}

	@Override
	protected void initCustomGoals() {
		super.initCustomGoals();
		// Immobile pendant que la porte éclate : ses morceaux, attachés au modèle, glisseraient avec lui
		goalSelector.add(1, new Goal() {
			{
				setControls(EnumSet.of(Control.MOVE, Control.LOOK));
			}

			@Override
			public boolean canStart() {
				return door() == Door.BREAKING;
			}

			@Override
			public void start() {
				getNavigation().stop();
			}
		});
	}

	public Door door() {
		return Door.values()[dataTracker.get(DOOR)];
	}

	/** Vrai à partir de la moitié des dégâts que la porte peut encaisser. */
	public boolean isDoorCracked() {
		return dataTracker.get(CRACKED);
	}

	// --- La porte ---

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (getWorld().isClient() || isDead() || door() != Door.INTACT || !hitsDoor(source)) {
			return super.damage(source, amount);
		}
		// La foreuse remet ce compteur à zéro avant chaque coup, comme pour les PV
		if (timeUntilRegen > HIT_PROTECTION_TICKS / 2) {
			return false;
		}
		timeUntilRegen = HIT_PROTECTION_TICKS;
		if (source.getAttacker() instanceof LivingEntity attacker) {
			// Sans dégâts subis, il ne riposterait pas
			setAttacker(attacker);
		}
		boolean axe = source.getSource() instanceof LivingEntity wielder && wielder.getMainHandStack().isIn(ItemTags.AXES);
		absorb(axe ? amount * AXE_MULTIPLIER : amount);
		// Faux pour un projectile : la flèche rebondit sur la porte. Vrai pour un coup : l'arme s'use
		return !(source.getSource() instanceof ProjectileEntity);
	}

	/** Mêmes règles qu'un bouclier vanilla (tout ce qui vient de la moitié avant), sauf le feu qui passe. */
	private boolean hitsDoor(DamageSource source) {
		Vec3d origin = source.getPosition();
		if (origin == null || source.isIn(DamageTypeTags.BYPASSES_SHIELD) || source.isIn(DamageTypeTags.IS_FIRE)
				|| source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		Vec3d facing = Vec3d.fromPolar(0, bodyYaw);
		Vec3d toOrigin = origin.subtract(getPos()).multiply(1, 0, 1);
		return toOrigin.dotProduct(facing) > 0;
	}

	private void absorb(float amount) {
		doorDamage += amount;
		int health = ModConfig.get().gatekeeperDoorHealth();
		dataTracker.set(CRACKED, doorDamage >= health / 2.0F);
		if (doorDamage >= health) {
			breakDoor();
			return;
		}
		playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.0F, 0.8F + random.nextFloat() * 0.2F);
		spawnDebris(4);
	}

	private void breakDoor() {
		dataTracker.set(DOOR, Door.BREAKING.ordinal());
		breakTicks = BREAK_TICKS;
		cancelAttack();
		playVariant("shield_break");
		playSound(SoundEvents.ITEM_SHIELD_BREAK, 1.2F, 0.8F);
		weaken();
	}

	private void weaken() {
		addModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, RUN_SPEED_ID, ModConfig.get().gatekeeperRunSpeedBonus(),
				EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		addModifier(EntityAttributes.GENERIC_ARMOR, BROKEN_ARMOR_ID, -BROKEN_ARMOR_LOSS,
				EntityAttributeModifier.Operation.ADD_VALUE);
	}

	private void addModifier(RegistryEntry<EntityAttribute> attribute, Identifier id, double value,
							 EntityAttributeModifier.Operation operation) {
		EntityAttributeInstance instance = getAttributeInstance(attribute);
		if (instance != null && !instance.hasModifier(id)) {
			instance.addPersistentModifier(new EntityAttributeModifier(id, value, operation));
		}
	}

	private void spawnDebris(int count) {
		if (getWorld() instanceof ServerWorld world) {
			Vec3d front = getPos().add(Vec3d.fromPolar(0, bodyYaw).multiply(0.5));
			world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Items.IRON_INGOT)),
					front.x, front.y + 1.1, front.z, count, 0.2, 0.3, 0.2, 0.08);
		}
	}

	@Override
	public void tick() {
		super.tick();
		// Hors de mobTick, qui s'arrête quand il est étourdi : la porte finit toujours de casser
		if (!getWorld().isClient() && isAlive() && breakTicks > 0) {
			// Les morceaux volent au milieu de l'animation
			if (breakTicks == BREAK_TICKS / 2) {
				spawnDebris(24);
			}
			if (--breakTicks == 0) {
				dataTracker.set(DOOR, Door.BROKEN.ordinal());
			}
		}
	}

	// --- Combat ---

	@Override
	protected boolean isBusy() {
		return super.isBusy() || door() == Door.BREAKING;
	}

	@Override
	protected boolean onWounded() {
		// « hurt » remplacerait l'animation de casse
		return door() != Door.BREAKING;
	}

	@Override
	protected String attackAnimation() {
		return door() == Door.INTACT ? "shield_bash" : "attack";
	}

	@Override
	protected int attackHitTick() {
		return door() == Door.INTACT ? BASH_HIT_TICK : ATTACK_HIT_TICK;
	}

	/** La charge de porte repousse fort. */
	@Override
	protected void onHit(LivingEntity target) {
		double knockback = ModConfig.get().gatekeeperBashKnockback();
		if (door() == Door.INTACT && knockback > 0) {
			target.takeKnockback(knockback, getX() - target.getX(), getZ() - target.getZ());
			target.velocityModified = true;
		}
		// Seul le coup de porte étourdit, et pas à travers un bouclier : on n'arrive ici que si le coup a blessé
		if (door() == Door.INTACT) {
			ModConfig config = ModConfig.get();
			double chance = switch (getWorld().getDifficulty()) {
				case PEACEFUL -> 0;
				case EASY -> config.gatekeeperStunChanceEasy();
				case NORMAL -> config.gatekeeperStunChanceNormal();
				case HARD -> config.gatekeeperStunChanceHard();
			};
			Stun.tryApply(target, chance, 0, this);
		}
	}

	@Override
	protected String[] extraActions() {
		return new String[]{"shield_bash", "shield_break"};
	}

	@Override
	protected String moveAnimation() {
		return door() == Door.BROKEN ? "run" : "walk";
	}

	@Override
	protected int deathTicks() {
		return deathVariant() == LONG_DEATH_VARIANT ? LONG_DEATH_TICKS : DEATH_TICKS;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putFloat(NBT_DOOR_DAMAGE, doorDamage);
		nbt.putBoolean(NBT_DOOR_BROKEN, door() != Door.INTACT);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		doorDamage = nbt.getFloat(NBT_DOOR_DAMAGE);
		dataTracker.set(CRACKED, doorDamage >= ModConfig.get().gatekeeperDoorHealth() / 2.0F);
		if (nbt.getBoolean(NBT_DOOR_BROKEN)) {
			// L'animation de casse ne se rejoue pas après un rechargement
			dataTracker.set(DOOR, Door.BROKEN.ordinal());
			weaken();
		}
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
		return "gatekeeper";
	}

	@Override
	public Box getVisibilityBoundingBox() {
		return super.getVisibilityBoundingBox().expand(VISIBILITY_MARGIN);
	}
}
