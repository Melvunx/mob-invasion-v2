package net.melvunx.mobinvasion.boss.temp;

import net.melvunx.mobinvasion.boss.PortalBoss;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.village.raid.Raid;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** TEMP : boss du portail pillager, un vindicator agrandi coiffé d'une bannière de raid. */
public class PillagerLordEntity extends VindicatorEntity implements PortalBoss {
	private static final double SCALE = 1.6;

	private final TempBossLink link = new TempBossLink(this);

	public PillagerLordEntity(EntityType<? extends VindicatorEntity> type, World world) {
		super(type, world);
		experiencePoints = TempBossLink.EXPERIENCE;
		equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
		setEquipmentDropChance(EquipmentSlot.MAINHAND, 0);
		// Le jeu ne recalcule la hitbox que si l'échelle change : on applique celle de départ
		calculateDimensions();
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return TempBossLink.attributes(VindicatorEntity.createVindicatorAttributes(), SCALE);
	}

	@Override
	public void bind(PortalEntity portal, @Nullable Identifier rewardTable) {
		link.bind(portal, rewardTable);
	}

	/** Aucun tirage vanilla : ni équipement aléatoire, ni jockey, ni variante. */
	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
								 SpawnReason spawnReason, @Nullable EntityData data) {
		// Bannière seule, sans le statut de chef de patrouille : tuer un capitaine donnerait Bad Omen
		equipStack(EquipmentSlot.HEAD,
				Raid.getOminousBanner(world.getRegistryManager().getWrapperOrThrow(RegistryKeys.BANNER_PATTERN)));
		setEquipmentDropChance(EquipmentSlot.HEAD, 0);
		return data;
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
