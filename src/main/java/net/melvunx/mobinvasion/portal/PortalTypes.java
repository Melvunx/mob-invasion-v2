package net.melvunx.mobinvasion.portal;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Types de portails chargés depuis les données ; rechargés par {@code /reload}. Côté serveur uniquement. */
public class PortalTypes implements SynchronousResourceReloader {
	private static final String DIRECTORY = "portal_type";
	private static final String EXTENSION = ".json";

	private static volatile Map<Identifier, PortalType> types = Map.of();

	public static Optional<PortalType> get(Identifier id) {
		return Optional.ofNullable(types.get(id));
	}

	public static Set<Identifier> ids() {
		return types.keySet();
	}

	@Override
	public void reload(ResourceManager manager) {
		Map<Identifier, PortalType> loaded = new HashMap<>();
		manager.findResources(DIRECTORY, file -> file.getPath().endsWith(EXTENSION)).forEach((file, resource) -> {
			String path = file.getPath();
			Identifier id = file.withPath(path.substring(DIRECTORY.length() + 1, path.length() - EXTENSION.length()));
			parse(file, resource).ifPresent(type -> loaded.put(id, type));
		});
		types = Map.copyOf(loaded);
		MobInvasion.LOGGER.info("{} type(s) de portail chargé(s)", types.size());
	}

	private static Optional<PortalType> parse(Identifier file, Resource resource) {
		try (Reader reader = resource.getReader()) {
			return PortalType.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
					.resultOrPartial(error -> MobInvasion.LOGGER.error("Type de portail invalide {} : {}", file, error));
		} catch (IOException | JsonParseException e) {
			MobInvasion.LOGGER.error("Type de portail illisible {}", file, e);
			return Optional.empty();
		}
	}
}
