package net.melvunx.mobinvasion.mob;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lit la liste {@code portal_mob_breakable_blocks} de la config : des ids de blocs ({@code minecraft:gravel}) et des
 * étiquettes précédées de « # » ({@code #minecraft:planks}), blocs d'autres mods compris.
 */
final class BreakableBlocks {
	private record Parsed(List<String> source, Set<Identifier> blocks, List<TagKey<Block>> tags) {
	}

	/** Relue seulement quand la config change (chargement ou écran de réglages). */
	private static Parsed cache = new Parsed(List.of(), Set.of(), List.of());

	private BreakableBlocks() {
	}

	static boolean contains(BlockState state) {
		List<String> source = ModConfig.get().portalMobBreakableBlocks();
		if (cache.source() != source) {
			cache = parse(source);
		}
		return cache.blocks().contains(Registries.BLOCK.getId(state.getBlock()))
				|| cache.tags().stream().anyMatch(state::isIn);
	}

	private static Parsed parse(List<String> source) {
		Set<Identifier> blocks = new HashSet<>();
		List<TagKey<Block>> tags = new ArrayList<>();
		for (String entry : source) {
			boolean tag = entry.startsWith("#");
			Identifier id = Identifier.tryParse(tag ? entry.substring(1) : entry);
			if (id == null) {
				MobInvasion.LOGGER.warn("Config : entrée \"{}\" de portal_mob_breakable_blocks invalide, ignorée", entry);
			} else if (tag) {
				tags.add(TagKey.of(RegistryKeys.BLOCK, id));
			} else {
				if (!Registries.BLOCK.containsId(id)) {
					MobInvasion.LOGGER.warn("Config : bloc \"{}\" de portal_mob_breakable_blocks inconnu (mod absent ?)", entry);
				}
				blocks.add(id);
			}
		}
		return new Parsed(source, blocks, tags);
	}
}
