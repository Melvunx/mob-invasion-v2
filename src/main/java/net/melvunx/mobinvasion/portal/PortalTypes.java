package net.melvunx.mobinvasion.portal;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.portal.wave.MobPoolEntry;
import net.melvunx.mobinvasion.portal.wave.WaveDefinition;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Types de portails chargés depuis les données ; rechargés par {@code /reload}. Côté serveur uniquement. */
public class PortalTypes implements SynchronousResourceReloader {
	private static final String DIRECTORY = "portal_type";
	private static final String EXTENSION = ".json";
	private static final int WEIGHT_TOTAL = 100;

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
			parse(file, resource).ifPresent(type -> {
				checkWaves(file, type);
				loaded.put(id, type);
			});
		});
		loaded.forEach((id, type) -> checkVisualFallback(id, type, loaded));
		types = Map.copyOf(loaded);
		MobInvasion.LOGGER.info("{} type(s) de portail chargé(s)", types.size());
	}

	/** Les poids se lisent comme des pourcentages : on signale ce qui s'en écarte sans refuser le fichier. */
	private static void checkWaves(Identifier file, PortalType type) {
		checkList(file, "waves", type.waves(), type.difficulties().isEmpty());
		if (!type.difficulties().isEmpty()) {
			PortalType.WAVE_DIFFICULTIES.forEach(difficulty -> checkList(file, difficulty.getName(),
					type.difficulties().getOrDefault(difficulty, List.of()), true));
		}
	}

	private static void checkList(Identifier file, String name, List<WaveDefinition> waves, boolean required) {
		if (waves.isEmpty() && required) {
			MobInvasion.LOGGER.warn("Type de portail {} : la liste de vagues « {} » est vide", file, name);
		}
		for (int i = 0; i < waves.size(); i++) {
			int sum = waves.get(i).pool().stream().mapToInt(MobPoolEntry::weight).sum();
			if (sum != WEIGHT_TOTAL) {
				MobInvasion.LOGGER.warn("Type de portail {} : « {} », vague {} : la somme des poids vaut {} au lieu de {}",
						file, name, i + 1, sum, WEIGHT_TOTAL);
			}
		}
	}

	private static void checkVisualFallback(Identifier id, PortalType type, Map<Identifier, PortalType> loaded) {
		type.visualFallback().ifPresent(fallback -> {
			PortalType visual = loaded.get(fallback);
			if (visual == null || visual.ownAnimations().isEmpty()) {
				MobInvasion.LOGGER.warn("Type de portail {} : « visual_fallback » {} introuvable ou sans animations",
						id, fallback);
			}
		});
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
