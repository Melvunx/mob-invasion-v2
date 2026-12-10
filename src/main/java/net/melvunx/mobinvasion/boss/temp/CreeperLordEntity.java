package net.melvunx.mobinvasion.boss.temp;

import net.melvunx.mobinvasion.boss.PortalBoss;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.wave.PortalMobSpawner;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** TEMP : boss du portail creeper, un creeper chargé agrandi qui explose sans mourir ni casser de blocs. */
public class CreeperLordEntity extends CreeperEntity implements PortalBoss {
	private static final double SCALE = 1.7;

	private final TempBossLink link = new TempBossLink(this);

	public CreeperLordEntity(EntityType<? extends CreeperEntity> type, World world) {
		super(type, world);
		experiencePoints = TempBossLink.EXPERIENCE;
		// Le jeu ne recalcule la hitbox que si l'échelle change : on applique celle de départ
		calculateDimensions();
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return TempBossLink.attributes(CreeperEntity.createCreeperAttributes(), SCALE);
	}

	@Override
	public void bind(PortalEntity portal, @Nullable Identifier rewardTable) {
		link.bind(portal, rewardTable);
	}

	/** Aucun tirage vanilla : ni équipement aléatoire, ni jockey, ni variante. */
	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
								 SpawnReason spawnReason, @Nullable EntityData data) {
		PortalMobSpawner.charge(this);
		return data;
	}

	private static final float BLAST_POWER = 3.0F;
	/** Répit entre deux explosions. */
	private static final int BLAST_COOLDOWN_TICKS = 100;

	private int blastCooldown;

	/** Appelé par {@code CreeperEntityMixin} à la place de l'explosion vanilla, qui ferait disparaître le boss. */
	public void blast() {
		if (!getWorld().isClient) {
			getWorld().createExplosion(this, getX(), getY(), getZ(), BLAST_POWER, World.ExplosionSourceType.NONE);
		}
		blastCooldown = BLAST_COOLDOWN_TICKS;
		setFuseSpeed(-1);
	}

	@Override
	public void setFuseSpeed(int fuseSpeed) {
		super.setFuseSpeed(blastCooldown > 0 ? -1 : fuseSpeed);
	}

	@Override
	public void tickMovement() {
		super.tickMovement();
		if (blastCooldown > 0) {
			blastCooldown--;
		}
	}

	/** Pas d'allumage au briquet : le creeper vanilla resterait allumé pour toujours. */
	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		return ActionResult.PASS;
	}

	@Override
	public void tick() {
		super.tick();
		link.tick();
	}

	@Override
	public void onDeath(DamageSource source) {
		boolean first = !isRemoved() && !dead;
		super.onDeath(source);
		if (first) {
			link.onDeath();
		}
	}

	@Override
	public void remove(RemovalReason reason) {
		link.onRemove(reason);
		super.remove(reason);
	}

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity player) {
		super.onStartedTrackingBy(player);
		link.startTracking(player);
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity player) {
		super.onStoppedTrackingBy(player);
		link.stopTracking(player);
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
		link.writeNbt(nbt);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		link.readNbt(nbt);
	}
}
