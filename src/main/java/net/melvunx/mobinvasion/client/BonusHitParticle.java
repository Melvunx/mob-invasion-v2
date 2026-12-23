package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.Vec3d;

/**
 * La particule « coup bonus » : un éclat qui s'anime (les 8 images de {@code textures/particle/bonus_hit_N.png},
 * listées dans {@code particles/bonus_hit.json}) puis s'efface. Une seule image de base, teintée : le serveur
 * envoie la couleur dans la vitesse (r, g, b entre 0 et 1), parce qu'un type de particule simple n'a pas de
 * paramètre. Elle ne bouge pas.
 *
 * <p>Fabric : {@link ParticleFactoryRegistry} ; NeoForge : l'événement {@code RegisterParticleProvidersEvent}.
 */
public final class BonusHitParticle extends SpriteBillboardParticle {
	private static final int LIFETIME_TICKS = 12;
	private static final float SIZE = 0.35F;
	private final SpriteProvider sprites;

	private BonusHitParticle(ClientWorld world, double x, double y, double z, double red, double green, double blue,
							 SpriteProvider sprites) {
		super(world, x, y, z, 0, 0, 0);
		this.sprites = sprites;
		this.maxAge = LIFETIME_TICKS;
		this.scale = SIZE;
		this.gravityStrength = 0;
		this.velocityX = 0;
		this.velocityY = 0;
		this.velocityZ = 0;
		this.red = (float) red;
		this.green = (float) green;
		this.blue = (float) blue;
		this.setSpriteForAge(sprites);
	}

	@Override
	public void tick() {
		super.tick();
		this.setSpriteForAge(this.sprites);
		// Fondu sur le dernier tiers de la vie
		float remaining = (float) (this.maxAge - this.age) / this.maxAge;
		this.alpha = Math.min(1.0F, remaining * 3.0F);
	}

	@Override
	public ParticleTextureSheet getType() {
		return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	protected int getBrightness(float tickDelta) {
		// Pleine lumière : l'effet doit se lire aussi dans le noir
		return 0xF000F0;
	}

	public static void register() {
		ParticleFactoryRegistry.getInstance().register(ModParticles.BONUS_HIT, Factory::new);
	}

	private record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z,
									   double red, double green, double blue) {
			// Pas de particule collée à la caméra : elle masquerait la vue
			MinecraftClient client = MinecraftClient.getInstance();
			double minDistance = ModConfig.get().bonusHitMinCameraDistance();
			if (client.gameRenderer.getCamera().getPos().squaredDistanceTo(new Vec3d(x, y, z)) < minDistance * minDistance) {
				return null;
			}
			return new BonusHitParticle(world, x, y, z, red, green, blue, sprites);
		}
	}
}
