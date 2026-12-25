package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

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

	private ModParticles() {
	}

	public static void register() {
	}
}
