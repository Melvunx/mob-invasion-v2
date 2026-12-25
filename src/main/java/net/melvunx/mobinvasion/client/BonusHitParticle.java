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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * La particule « coup bonus » : un éclat qui joue ses 8 images puis s'efface, sans bouger. Chaque couleur a son type
 * de particule et ses images déjà colorées ({@code textures/particle/bonus_hit_<couleur>_N.png}) : aucune teinte
 * n'est appliquée en code. Le type orange (coup critique) garde l'id {@code bonus_hit}.
 *
 * <p>Fabric : {@link ParticleFactoryRegistry} ; NeoForge : l'événement {@code RegisterParticleProvidersEvent}.
 */
public final class BonusHitParticle extends SpriteBillboardParticle {
	private static final int LIFETIME_TICKS = 12;
	private static final float SIZE = 0.35F;
	/** Plus petite taille (part de {@link #SIZE}) d'une particule collée à la caméra. */
	private static final double MIN_SHRINK = 0.35;
	private final SpriteProvider sprites;

	private BonusHitParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites) {
		super(world, x, y, z, 0, 0, 0);
		this.sprites = sprites;
		this.maxAge = LIFETIME_TICKS;
		this.scale = SIZE;
		this.gravityStrength = 0;
		this.velocityX = 0;
		this.velocityY = 0;
		this.velocityZ = 0;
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
		ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
		registry.register(ModParticles.BONUS_HIT, Factory::new);
		registry.register(ModParticles.BONUS_HIT_YELLOW, Factory::new);
		registry.register(ModParticles.BONUS_HIT_BLUE, Factory::new);
		registry.register(ModParticles.BONUS_HIT_RED, Factory::new);
	}

	private record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z,
									   double velocityX, double velocityY, double velocityZ) {
			BonusHitParticle particle = new BonusHitParticle(world, x, y, z, sprites);
			// Près de la caméra elle rétrécit, pour ne pas masquer la vue. Elle n'est jamais supprimée : au corps à
			// corps, le point touché est souvent à moins d'un bloc et demi
			double minDistance = ModConfig.get().bonusHitMinCameraDistance();
			if (minDistance > 0) {
				double distance = MinecraftClient.getInstance().gameRenderer.getCamera().getPos().distanceTo(new Vec3d(x, y, z));
				particle.scale *= (float) MathHelper.clamp(distance / minDistance, MIN_SHRINK, 1.0);
			}
			return particle;
		}
	}
}
