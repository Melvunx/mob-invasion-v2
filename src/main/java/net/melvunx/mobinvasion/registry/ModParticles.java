package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.HitColor;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Particules du mod. Le type est enregistré des deux côtés (le serveur l'envoie par son identifiant) ; son rendu
 * (sprites, teinte) est branché côté client dans {@code client/BonusHitParticle}.
 */
public final class ModParticles {
	/** Coup critique : images blanches, teintées par la couleur qui voyage dans la « vitesse », voir {@code item/BonusHits}. */
	public static final SimpleParticleType BONUS_HIT = Registry.register(Registries.PARTICLE_TYPE,
			MobInvasion.id("bonus_hit"), FabricParticleTypes.simple());

	/** Coups bonus : une forme et une couleur peintes par effet, pour se lire sans compter sur la couleur seule. */
	public static final SimpleParticleType BONUS_HIT_YELLOW = Registry.register(Registries.PARTICLE_TYPE,
			MobInvasion.id("bonus_hit_yellow"), FabricParticleTypes.simple());
	public static final SimpleParticleType BONUS_HIT_BLUE = Registry.register(Registries.PARTICLE_TYPE,
			MobInvasion.id("bonus_hit_blue"), FabricParticleTypes.simple());
	public static final SimpleParticleType BONUS_HIT_RED = Registry.register(Registries.PARTICLE_TYPE,
			MobInvasion.id("bonus_hit_red"), FabricParticleTypes.simple());
	/** Tornade de la Hache du déterré : volutes et poussière, voir {@code item/TornadoEffects}. */
	public static final SimpleParticleType TORNADO_WISP = Registry.register(Registries.PARTICLE_TYPE,
			MobInvasion.id("tornado_wisp"), FabricParticleTypes.simple());
	public static final SimpleParticleType TORNADO_DUST = Registry.register(Registries.PARTICLE_TYPE,
			MobInvasion.id("tornado_dust"), FabricParticleTypes.simple());

	/**
	 * Traînées de coup : des plans posés dans le monde. L'angle du coup et son auteur voyagent dans la « vitesse »,
	 * voir {@code item/SlashTrails}.
	 */
	public static final SimpleParticleType SLASH_SWORD = slash("slash_sword");
	public static final SimpleParticleType SLASH_AXE = slash("slash_axe");
	public static final SimpleParticleType SLASH_SHOVEL = slash("slash_shovel");
	public static final SimpleParticleType SLASH_WHIRL = slash("slash_whirl");
	/** Débris projetés par la pelle, en plus de son onde au sol. */
	public static final SimpleParticleType SLASH_SHOVEL_DEBRIS = slash("slash_shovel_debris");

	/** Variantes colorées des traînées, selon {@code item/HitColor} : une forme sans variante reste blanche. */
	private static final Map<SimpleParticleType, Map<HitColor, SimpleParticleType>> COLORED = Map.of(
			SLASH_SWORD, colored("slash_sword", HitColor.YELLOW, HitColor.ORANGE),
			SLASH_AXE, colored("slash_axe", HitColor.YELLOW, HitColor.ORANGE),
			SLASH_SHOVEL, colored("slash_shovel", HitColor.YELLOW, HitColor.ORANGE, HitColor.RED, HitColor.BLUE),
			SLASH_SHOVEL_DEBRIS, colored("slash_shovel_debris", HitColor.YELLOW, HitColor.ORANGE, HitColor.RED,
					HitColor.BLUE));

	/** La traînée de cette forme dans cette couleur, ou la blanche si la couleur n'a pas été dessinée. */
	public static SimpleParticleType slash(SimpleParticleType shape, HitColor color) {
		return COLORED.getOrDefault(shape, Map.of()).getOrDefault(color, shape);
	}

	/** Toutes les couleurs d'une forme, la blanche comprise : le client leur donne le même rendu. */
	public static List<SimpleParticleType> slashVariants(SimpleParticleType shape) {
		List<SimpleParticleType> variants = new ArrayList<>(COLORED.getOrDefault(shape, Map.of()).values());
		variants.add(shape);
		return variants;
	}

	private static Map<HitColor, SimpleParticleType> colored(String name, HitColor... colors) {
		Map<HitColor, SimpleParticleType> map = new EnumMap<>(HitColor.class);
		for (HitColor color : colors) {
			map.put(color, slash(name + "_" + color.name().toLowerCase(Locale.ROOT)));
		}
		return map;
	}

	private static SimpleParticleType slash(String name) {
		return Registry.register(Registries.PARTICLE_TYPE, MobInvasion.id(name), FabricParticleTypes.simple());
	}

	private ModParticles() {
	}

	public static void register() {
	}
}
