package net.melvunx.mobinvasion.portal.spawn;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

/** Mémoire de l'apparition naturelle, sauvegardée avec le monde. */
public class NaturalSpawnState extends PersistentState {
	public static final long NONE = -1;

	private static final String KEY = MobInvasion.MOD_ID + "_natural_spawn";
	private static final String NBT_ANNOUNCED = "Announced";
	private static final String NBT_ROLLED_DAY = "RolledDay";
	private static final String NBT_SPAWN_AT = "SpawnAt";

	// Type de data fixer nul : accepté par Fabric et NeoForge pour les données de mods
	private static final Type<NaturalSpawnState> TYPE =
			new Type<>(NaturalSpawnState::new, NaturalSpawnState::fromNbt, null);

	private boolean announced;
	private long rolledDay = NONE;
	private long spawnAt = NONE;

	public static NaturalSpawnState get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(TYPE, KEY);
	}

	/** Le message « une force inconnue… » a déjà été envoyé. */
	public boolean isAnnounced() {
		return announced;
	}

	public void setAnnounced() {
		announced = true;
		markDirty();
	}

	/** Dernier jour pour lequel le tirage de la nuit a été fait. */
	public long getRolledDay() {
		return rolledDay;
	}

	public void setRolledDay(long rolledDay) {
		this.rolledDay = rolledDay;
		markDirty();
	}

	/** Heure absolue ({@code getTimeOfDay}) du portail prévu, ou {@link #NONE}. */
	public long getSpawnAt() {
		return spawnAt;
	}

	public void setSpawnAt(long spawnAt) {
		this.spawnAt = spawnAt;
		markDirty();
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		nbt.putBoolean(NBT_ANNOUNCED, announced);
		nbt.putLong(NBT_ROLLED_DAY, rolledDay);
		nbt.putLong(NBT_SPAWN_AT, spawnAt);
		return nbt;
	}

	private static NaturalSpawnState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		NaturalSpawnState state = new NaturalSpawnState();
		state.announced = nbt.getBoolean(NBT_ANNOUNCED);
		state.rolledDay = nbt.getLong(NBT_ROLLED_DAY);
		state.spawnAt = nbt.getLong(NBT_SPAWN_AT);
		return state;
	}
}
