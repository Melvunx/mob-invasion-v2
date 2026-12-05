package net.melvunx.mobinvasion.boss;

import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Boss du portail zombie, <b>version provisoire</b> : un zombie agrandi coiffé d'un casque d'or.
 * La logique (lien avec le portail, récompense, aube) restera quand le vrai modèle arrivera.
 */
public class ZombieLordEntity extends ZombieEntity implements PortalBoss {
	private static final String NBT_BOND = "PortalBond";
	private static final int EXPERIENCE = 50;
	private static final int VANISH_PARTICLES = 80;

	// Statistiques provisoires, à revoir avec la session des créatures
	private static final double HEALTH = 100;
	private static final double DAMAGE = 8;
	private static final double SPEED = 0.25;
	private static final double ARMOR = 4;
	private static final double KNOCKBACK_RESISTANCE = 0.8;
	private static final double FOLLOW_RANGE = 64;
	private static final double SCALE = 1.6;

	private final ServerBossBar bossBar = new ServerBossBar(Text.empty(), BossBar.Color.GREEN, BossBar.Style.PROGRESS);
	@Nullable
	private BossBond bond;

	public ZombieLordEntity(EntityType<? extends ZombieEntity> type, World world) {
		super(type, world);
		experiencePoints = EXPERIENCE;
		equipStack(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
		setEquipmentDropChance(EquipmentSlot.HEAD, 0);
		// Le jeu ne recalcule la hitbox que si l'échelle change : on applique celle de départ
		calculateDimensions();
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return ZombieEntity.createZombieAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, DAMAGE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, SPEED)
				.add(EntityAttributes.GENERIC_ARMOR, ARMOR)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, FOLLOW_RANGE)
				.add(EntityAttributes.GENERIC_SCALE, SCALE)
				.add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0);
	}

	@Override
	public void bind(PortalEntity portal, @Nullable Identifier rewardTable) {
		bond = BossBond.of(portal, rewardTable);
	}

	@Override
	public void tick() {
		super.tick();
		if (!(getWorld() instanceof ServerWorld world) || !isAlive()) {
			return;
		}
		if (bond != null && bond.isDawnPassed(world)) {
			vanish(world);
			return;
		}
		bossBar.setName(getDisplayName());
		bossBar.setPercent(getHealth() / getMaxHealth());
	}

	/** L'aube chasse le boss : aucune récompense. */
	private void vanish(ServerWorld world) {
		world.spawnParticles(ParticleTypes.REVERSE_PORTAL, getX(), getBodyY(0.5), getZ(), VANISH_PARTICLES, 0.5, 1.0, 0.5, 0.05);
		playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0F, 0.5F);
		bond.notifyActivator(world, Text.translatable(BossBond.VANISH_KEY, getDisplayName()).formatted(Formatting.GRAY));
		discard();
	}

	@Override
	public void onDeath(DamageSource source) {
		boolean first = !isRemoved() && !dead;
		super.onDeath(source);
		if (first && bond != null && getWorld() instanceof ServerWorld world) {
			bond.reward(world, this);
			bond.release(world);
		}
	}

	@Override
	public void remove(RemovalReason reason) {
		bossBar.clearPlayers();
		// Disparition (aube, Paisible, commande) : le joueur ne doit pas rester bloqué
		if (reason.shouldDestroy() && bond != null && getWorld() instanceof ServerWorld world) {
			bond.release(world);
		}
		super.remove(reason);
	}

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity player) {
		super.onStartedTrackingBy(player);
		bossBar.addPlayer(player);
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity player) {
		super.onStoppedTrackingBy(player);
		bossBar.removePlayer(player);
	}

	// --- Un boss n'a rien d'un zombie ordinaire ---

	/** Aucun tirage vanilla : pas de bébé, de jockey, d'équipement aléatoire ni de « chef zombie ». */
	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
													  SpawnReason spawnReason, @Nullable EntityData data) {
		return data;
	}

	@Override
	protected void initAttributes() {
	}

	@Override
	public void setBaby(boolean baby) {
	}

	@Override
	protected boolean burnsInDaylight() {
		return false;
	}

	@Override
	protected boolean canConvertInWater() {
		return false;
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	public boolean canUsePortals(boolean allowVehicles) {
		return false;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		if (bond != null) {
			nbt.put(NBT_BOND, bond.writeNbt());
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		bond = nbt.contains(NBT_BOND) ? BossBond.fromNbt(nbt.getCompound(NBT_BOND)) : null;
	}
}
