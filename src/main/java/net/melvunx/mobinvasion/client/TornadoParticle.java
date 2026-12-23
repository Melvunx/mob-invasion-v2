package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.SimpleParticleType;

/**
 * Les volutes et la poussière de la Tornade : chaque particule tourne autour du porteur de la hache, sur un étage
 * de l'entonnoir. Elle le suit côté client, image par image : envoyée comme un point fixe par le serveur, elle
 * traînerait derrière un joueur qui marche.
 *
 * <p>Un type de particule simple n'a pas de paramètre : le serveur glisse dans la « vitesse » l'identifiant de
 * l'entité, l'angle de départ et l'étage (voir {@code item/TornadoEffects}).
 *
 * <p>Fabric : {@link ParticleFactoryRegistry} ; NeoForge : l'événement {@code RegisterParticleProvidersEvent}.
 */
public final class TornadoParticle extends SpriteBillboardParticle {
	private static final int LIFETIME_TICKS = 10;
	/** Un tour en 0,44 s (8,8 ticks), comme la boucle de la hache. */
	private static final double RADIANS_PER_TICK = 2 * Math.PI / 8.8;
	/** Entonnoir : rayon et hauteur de chaque étage, plus large en haut. */
	private static final double[] RADIUS = {0.7, 1.2, 1.7, 2.3};
	private static final double[] HEIGHT = {0.15, 0.7, 1.3, 1.9};

	private final SpriteProvider sprites;
	private final Entity anchor;
	private final int level;
	private double angle;

	private TornadoParticle(ClientWorld world, Entity anchor, double angle, int level, float size, SpriteProvider sprites) {
		super(world, anchor.getX(), anchor.getY(), anchor.getZ());
		this.sprites = sprites;
		this.anchor = anchor;
		this.angle = angle;
		this.level = level;
		this.maxAge = LIFETIME_TICKS;
		this.scale = size;
		this.gravityStrength = 0;
		this.collidesWithWorld = false;
		follow();
		this.prevPosX = this.x;
		this.prevPosY = this.y;
		this.prevPosZ = this.z;
		this.setSpriteForAge(sprites);
	}

	private void follow() {
		this.setPos(this.anchor.getX() + Math.cos(this.angle) * RADIUS[this.level],
				this.anchor.getY() + HEIGHT[this.level],
				this.anchor.getZ() + Math.sin(this.angle) * RADIUS[this.level]);
	}

	@Override
	public void tick() {
		this.prevPosX = this.x;
		this.prevPosY = this.y;
		this.prevPosZ = this.z;
		if (this.age++ >= this.maxAge || this.anchor.isRemoved()) {
			this.markDead();
			return;
		}
		// Angle décroissant : sens inverse des aiguilles d'une montre vu de dessus (z pointe vers le sud), comme la hache
		this.angle -= RADIANS_PER_TICK;
		follow();
		this.setSpriteForAge(this.sprites);
	}

	@Override
	public ParticleTextureSheet getType() {
		// Les sprites ont des transparences intermédiaires
		return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
	}

	public static void register() {
		ParticleFactoryRegistry.getInstance().register(ModParticles.TORNADO_WISP, sprites -> new Factory(sprites, 0.55F));
		ParticleFactoryRegistry.getInstance().register(ModParticles.TORNADO_DUST, sprites -> new Factory(sprites, 0.25F));
	}

	private record Factory(SpriteProvider sprites, float size) implements ParticleFactory<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z,
									   double entityId, double angle, double level) {
			Entity anchor = world.getEntityById((int) entityId);
			if (anchor == null) {
				return null;
			}
			int floor = Math.clamp((int) level, 0, RADIUS.length - 1);
			return new TornadoParticle(world, anchor, angle, floor, size, sprites);
		}
	}
}
