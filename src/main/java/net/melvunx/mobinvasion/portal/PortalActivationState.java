package net.melvunx.mobinvasion.portal;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Quel joueur a un portail rituel en cours : un seul à la fois, mémorisé avec le monde. */
public class PortalActivationState extends PersistentState {
	private static final String KEY = MobInvasion.MOD_ID + "_activations";
	private static final String NBT_ACTIVATIONS = "Activations";
	private static final String NBT_PLAYER = "Player";
	private static final String NBT_PORTAL = "Portal";
	private static final String NBT_DAY = "Day";

	// Type de data fixer nul : accepté par Fabric et NeoForge pour les données de mods
	private static final Type<PortalActivationState> TYPE =
			new Type<>(PortalActivationState::new, PortalActivationState::fromNbt, null);

	/** @param day jour d'ouverture : un portail ne vit qu'une nuit, même si son chunk est déchargé */
	private record Activation(UUID portal, long day) {
	}

	private final Map<UUID, Activation> activations = new HashMap<>();

	/** Rangé dans l'Overworld pour être commun à toutes les dimensions. */
	public static PortalActivationState get(MinecraftServer server) {
		return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, KEY);
	}

	public boolean isActive(UUID player, long day) {
		Activation activation = activations.get(player);
		return activation != null && activation.day() == day;
	}

	public void activate(UUID player, UUID portal, long day) {
		activations.put(player, new Activation(portal, day));
		markDirty();
	}

	/** Libère le joueur, seulement si le portail indiqué est bien celui qui le bloque. */
	public void release(UUID player, UUID portal) {
		Activation activation = activations.get(player);
		if (activation != null && activation.portal().equals(portal)) {
			activations.remove(player);
			markDirty();
		}
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		NbtList list = new NbtList();
		activations.forEach((player, activation) -> {
			NbtCompound entry = new NbtCompound();
			entry.putUuid(NBT_PLAYER, player);
			entry.putUuid(NBT_PORTAL, activation.portal());
			entry.putLong(NBT_DAY, activation.day());
			list.add(entry);
		});
		nbt.put(NBT_ACTIVATIONS, list);
		return nbt;
	}

	private static PortalActivationState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		PortalActivationState state = new PortalActivationState();
		for (NbtElement element : nbt.getList(NBT_ACTIVATIONS, NbtElement.COMPOUND_TYPE)) {
			NbtCompound entry = (NbtCompound) element;
			state.activations.put(entry.getUuid(NBT_PLAYER),
					new Activation(entry.getUuid(NBT_PORTAL), entry.getLong(NBT_DAY)));
		}
		return state;
	}
}
