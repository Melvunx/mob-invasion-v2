package net.melvunx.mobinvasion.portal.wave;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.boss.PortalBoss;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.portal.NightCycle;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.AbstractPiglinEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;
import java.util.function.Consumer;

/** Fait sortir un mob par la face avant d'un portail. */
public final class PortalMobSpawner {
	/** Étiquette qui permet de reconnaître les mobs venus d'un portail. */
	public static final String MOB_TAG = MobInvasion.MOD_ID + ".portal";

	/** Étiquette des mobs qui doivent disparaître après l'aube. */
	public static final String DESPAWNS_TAG = MOB_TAG + ".despawns";

	private static final int ATTEMPTS = 8;
	private static final double MIN_FORWARD = 1.0;
	private static final double FORWARD_SPREAD = 0.8;
	private static final double SIDE_SPREAD = 2.0;
	private static final int SEARCH_UP = 1;
	private static final int SEARCH_DOWN = 3;
	private static final double EXIT_SPEED = 0.25;
	private static final double EXIT_LIFT = 0.15;

	private PortalMobSpawner() {
	}

	/** @return faux si aucun emplacement libre n'a été trouvé (portail muré) : il faudra réessayer */
	public static boolean spawn(ServerWorld world, PortalEntity portal, MobPoolEntry entry,
								Consumer<MobEntity> onSpawn) {
		Entity entity = entry.entity().create(world);
		if (!(entity instanceof MobEntity mob)) {
			MobInvasion.LOGGER.warn("Mob de vague ignoré, ce n'est pas un mob : {}", entry.entity());
			return true;
		}
		Optional<Vec3d> position = findPosition(world, portal, mob);
		if (position.isEmpty()) {
			return false;
		}

		Vec3d pos = position.get();
		float yaw = portal.getYaw();
		mob.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, 0);
		// Pour les zombies, on impose adulte ou bébé et on interdit le jockey à poulet : la composition vient du JSON
		EntityData data = mob instanceof ZombieEntity ? new ZombieEntity.ZombieData(entry.baby(), false) : null;
		mob.initialize(world, world.getLocalDifficulty(mob.getBlockPos()), SpawnReason.EVENT, data);
		mob.setHeadYaw(yaw);
		mob.setBodyYaw(yaw);
		equip(mob, entry);
		mob.setPersistent();
		mob.addCommandTag(MOB_TAG);
		if (entry.despawnsAfterDawn()) {
			mob.addCommandTag(DESPAWNS_TAG);
		}
		extendFollowRange(mob);
		Vec3d push = Vec3d.fromPolar(0, yaw).multiply(EXIT_SPEED);
		mob.setVelocity(push.x, EXIT_LIFT, push.z);
		world.spawnEntityAndPassengers(mob);
		// Cible désignée dès la sortie, sans attendre le prochain passage du suivi
		PortalMobUpkeep.updateTarget(world, mob, NightCycle.isNight(world));
		onSpawn.accept(mob);
		return true;
	}

	/** Applique ce que l'entrée du pool ajoute au tirage vanilla. */
	private static void equip(MobEntity mob, MobPoolEntry entry) {
		entry.mainhand().ifPresent(item -> mob.equipStack(EquipmentSlot.MAINHAND, new ItemStack(item)));
		// Le vanilla donne parfois un trident à un noyé : seul le JSON en décide, sinon le plafond serait faux
		if (entry.mainhand().isEmpty() && !(mob instanceof PortalBoss)
				&& mob instanceof DrownedEntity && mob.getMainHandStack().isOf(Items.TRIDENT)) {
			mob.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		}
		if (entry.charged() && mob instanceof CreeperEntity creeper) {
			charge(creeper);
		}
		// Lore : les piglins des frères portent un sérum d'anti-zombification
		if (mob instanceof AbstractPiglinEntity piglin) {
			piglin.setImmuneToZombification(true);
		}
	}

	/** Pas de setter public pour l'état chargé : on passe par la sauvegarde de l'entité. */
	public static void charge(CreeperEntity creeper) {
		NbtCompound nbt = creeper.writeNbt(new NbtCompound());
		nbt.putBoolean("powered", true);
		creeper.readNbt(nbt);
	}

	/** Pour que le mob garde sa cible de loin et calcule un chemin jusqu'à elle. */
	private static void extendFollowRange(MobEntity mob) {
		EntityAttributeInstance range = mob.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE);
		if (range != null) {
			range.setBaseValue(Math.max(range.getBaseValue(), ModConfig.get().portalMobTargetRange()));
		}
	}

	private static Optional<Vec3d> findPosition(ServerWorld world, PortalEntity portal, MobEntity mob) {
		Vec3d forward = Vec3d.fromPolar(0, portal.getYaw());
		Vec3d side = Vec3d.fromPolar(0, portal.getYaw() + 90);
		for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
			Vec3d target = portal.getPos()
					.add(forward.multiply(MIN_FORWARD + world.random.nextDouble() * FORWARD_SPREAD))
					.add(side.multiply((world.random.nextDouble() - 0.5) * SIDE_SPREAD));
			BlockPos column = BlockPos.ofFloored(target);
			for (int dy = SEARCH_UP; dy >= -SEARCH_DOWN; dy--) {
				BlockPos floor = column.up(dy - 1);
				Vec3d pos = new Vec3d(target.x, column.getY() + dy, target.z);
				if (!world.getBlockState(floor).getCollisionShape(world, floor).isEmpty() && fits(world, mob, pos)) {
					return Optional.of(pos);
				}
			}
		}
		// Dernier recours : au centre du portail, s'il n'a pas été rempli de blocs
		return fits(world, mob, portal.getPos()) ? Optional.of(portal.getPos()) : Optional.empty();
	}

	private static boolean fits(ServerWorld world, MobEntity mob, Vec3d pos) {
		// Dimensions de l'entité et non du type : elles tiennent compte de l'échelle (boss)
		return world.isSpaceEmpty(mob.getDimensions(mob.getPose()).getBoxAt(pos));
	}
}
