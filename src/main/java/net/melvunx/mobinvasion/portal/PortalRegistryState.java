package net.melvunx.mobinvasion.portal;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.PersistentState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Annuaire des portails d'invasion et rituels ouverts, mémorisé avec le monde.
 * <p>
 * Une entité dans un chunk non chargé n'est pas interrogeable : sans cet annuaire, la boussole ne verrait
 * que les portails proches. Un portail ne bouge pas, donc position et type suffisent, et aucun chunk n'est
 * chargé pour les lire.
 */
public class PortalRegistryState extends PersistentState {
	private static final String KEY = MobInvasion.MOD_ID + "_portal_registry";
	private static final String NBT_PORTALS = "Portals";
	private static final String NBT_ID = "Id";
	private static final String NBT_DIMENSION = "Dimension";
	private static final String NBT_POS = "Pos";
	private static final String NBT_RITUAL = "Ritual";
	private static final String NBT_TYPE = "Type";
	private static final String NBT_ACTIVATOR = "Activator";
	private static final String NBT_DAY = "Day";

	private static final Type<PortalRegistryState> TYPE =
			new Type<>(PortalRegistryState::new, PortalRegistryState::fromNbt, null);

	/**
	 * @param day jour d'ouverture : un portail ne vit qu'une nuit, même si son chunk est déchargé
	 */
	public record Entry(Identifier dimension, BlockPos pos, boolean ritual, Identifier portalType,
						Optional<UUID> activator, long day) {
	}

	private final Map<UUID, Entry> portals = new HashMap<>();

	/** Rangé dans l'Overworld pour être commun à toutes les dimensions. */
	public static PortalRegistryState get(MinecraftServer server) {
		return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, KEY);
	}

	public void register(UUID portal, Entry entry) {
		if (!entry.equals(portals.put(portal, entry))) {
			markDirty();
		}
	}

	public void unregister(UUID portal) {
		if (portals.remove(portal) != null) {
			markDirty();
		}
	}

	/** Un portail désigné par l'annuaire, avec son identifiant d'entité. */
	public record Found(UUID id, Entry entry) {
	}

	/**
	 * Portail ouvert le plus proche dans la dimension du monde donné, dans la limite de {@code maxRange} blocs
	 * ({@code 0} = sans limite). Les portails d'une nuit passée sont retirés au passage : leur entité se
	 * fermera au rechargement du chunk, mais la boussole n'a plus à les montrer.
	 */
	public Optional<Found> nearest(ServerWorld world, Vec3d from, int maxRange) {
		Identifier dimension = world.getRegistryKey().getValue();
		boolean fixedTime = world.getDimension().hasFixedTime();
		long today = NightCycle.dayNumber(world);
		boolean night = NightCycle.isNight(world);
		double maxSquared = maxRange > 0 ? (double) maxRange * maxRange : Double.MAX_VALUE;

		Found best = null;
		double bestDistance = maxSquared;
		boolean removed = false;
		for (Iterator<Map.Entry<UUID, Entry>> it = portals.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<UUID, Entry> mapEntry = it.next();
			Entry entry = mapEntry.getValue();
			if (!entry.dimension().equals(dimension)) {
				continue;
			}
			if (!fixedTime && entry.day() != today) {
				it.remove();
				removed = true;
				continue;
			}
			// Même jour mais plus de nuit (entre 23000 et 24000) : le portail est fini, sans être encore périmé
			if (!fixedTime && !night) {
				continue;
			}
			double distance = Vec3d.ofCenter(entry.pos()).squaredDistanceTo(from);
			if (distance <= bestDistance) {
				bestDistance = distance;
				best = new Found(mapEntry.getKey(), entry);
			}
		}
		if (removed) {
			markDirty();
		}
		return Optional.ofNullable(best);
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		NbtList list = new NbtList();
		portals.forEach((id, entry) -> {
			NbtCompound tag = new NbtCompound();
			tag.putUuid(NBT_ID, id);
			tag.putString(NBT_DIMENSION, entry.dimension().toString());
			tag.putLong(NBT_POS, entry.pos().asLong());
			tag.putBoolean(NBT_RITUAL, entry.ritual());
			tag.putString(NBT_TYPE, entry.portalType().toString());
			entry.activator().ifPresent(activator -> tag.putUuid(NBT_ACTIVATOR, activator));
			tag.putLong(NBT_DAY, entry.day());
			list.add(tag);
		});
		nbt.put(NBT_PORTALS, list);
		return nbt;
	}

	private static PortalRegistryState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		PortalRegistryState state = new PortalRegistryState();
		for (NbtElement element : nbt.getList(NBT_PORTALS, NbtElement.COMPOUND_TYPE)) {
			NbtCompound tag = (NbtCompound) element;
			Identifier dimension = Identifier.tryParse(tag.getString(NBT_DIMENSION));
			Identifier type = Identifier.tryParse(tag.getString(NBT_TYPE));
			if (dimension == null || type == null) {
				MobInvasion.LOGGER.warn("Annuaire des portails : entrée illisible ignorée ({})", tag);
				continue;
			}
			state.portals.put(tag.getUuid(NBT_ID), new Entry(dimension, BlockPos.fromLong(tag.getLong(NBT_POS)),
					tag.getBoolean(NBT_RITUAL), type,
					tag.containsUuid(NBT_ACTIVATOR) ? Optional.of(tag.getUuid(NBT_ACTIVATOR)) : Optional.empty(),
					tag.getLong(NBT_DAY)));
		}
		return state;
	}
}
