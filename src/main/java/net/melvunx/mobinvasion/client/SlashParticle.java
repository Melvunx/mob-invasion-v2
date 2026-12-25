package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.registry.ModParticles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.SimpleParticleType;
import org.joml.Quaternionf;

/**
 * Une traînée de coup : un plan horizontal posé dans le monde, qui ne se tourne pas vers la caméra (contrairement à
 * une particule ordinaire). Le haut de l'image pointe dans la direction du coup. Les débris de la pelle font
 * exception : leur image est vue de côté, ils restent face à la caméra.
 *
 * <p>Fabric : {@link ParticleFactoryRegistry} ; NeoForge : {@code RegisterParticleProvidersEvent}.
 */
public final class SlashParticle extends SpriteBillboardParticle {
	private static final int LIFETIME_TICKS = 8;
	/** Inclinaison de la traînée d'épée, d'un côté ou de l'autre au hasard. */
	private static final float SWORD_TILT = (float) Math.toRadians(18);

	private final SpriteProvider sprites;
	/** Null : la particule reste face à la caméra. */
	private final Quaternionf orientation;

	private SlashParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites, float yaw,
						  float tilt, float size, float opacity, boolean upright) {
		super(world, x, y, z, 0, 0, 0);
		this.sprites = sprites;
		this.maxAge = LIFETIME_TICKS;
		this.scale = size;
		this.alpha = opacity;
		this.gravityStrength = 0;
		this.velocityX = 0;
		this.velocityY = 0;
		this.velocityZ = 0;
		// Face vers le ciel, haut de l'image vers l'avant, puis roulis autour de cet axe
		this.orientation = upright ? null : new Quaternionf()
				.rotationY((float) Math.PI - (float) Math.toRadians(yaw))
				.rotateX((float) -Math.PI / 2)
				.rotateY(tilt);
		this.setSpriteForAge(sprites);
	}

	@Override
	public void tick() {
		super.tick();
		this.setSpriteForAge(this.sprites);
	}

	@Override
	public void buildGeometry(VertexConsumer vertices, Camera camera, float tickDelta) {
		if (this.orientation == null) {
			super.buildGeometry(vertices, camera, tickDelta);
			return;
		}
		method_60373(vertices, camera, this.orientation, tickDelta);
		// Le dos du plan, sinon il disparaît vu de dessous
		method_60373(vertices, camera, new Quaternionf(this.orientation).rotateY((float) Math.PI), tickDelta);
	}

	@Override
	public ParticleTextureSheet getType() {
		return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	protected int getBrightness(float tickDelta) {
		return 0xF000F0;
	}

	public static void register() {
		ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
		register(registry, ModParticles.SLASH_SWORD, Balance.SLASH_SWORD_SIZE, SWORD_TILT, false);
		register(registry, ModParticles.SLASH_AXE, Balance.SLASH_AXE_SIZE, 0, false);
		register(registry, ModParticles.SLASH_SHOVEL, Balance.SLASH_SHOVEL_SIZE, 0, false);
		register(registry, ModParticles.SLASH_WHIRL, Balance.WHIRL_RADIUS, 0, false);
		register(registry, ModParticles.SLASH_SHOVEL_DEBRIS, Balance.SLASH_DEBRIS_SIZE, 0, true);
	}

	/** Le même rendu pour toutes les couleurs d'une forme. */
	private static void register(ParticleFactoryRegistry registry, SimpleParticleType shape, double size, float tilt,
								 boolean upright) {
		for (SimpleParticleType type : ModParticles.slashVariants(shape)) {
			registry.register(type, sprites -> new Factory(sprites, size, tilt, upright));
		}
	}

	/** Les « vitesses » portent l'angle du coup et l'id de l'attaquant, voir {@code item/SlashTrails}. */
	private record Factory(SpriteProvider sprites, double size, float tilt, boolean upright)
			implements ParticleFactory<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z,
									   double yaw, double attackerId, double unused) {
			MinecraftClient client = MinecraftClient.getInstance();
			Entity camera = client.getCameraEntity();
			boolean own = camera != null && camera.getId() == (int) attackerId
					&& client.options.getPerspective().isFirstPerson();
			return new SlashParticle(world, x, y, z, sprites, (float) yaw,
					world.random.nextBoolean() ? tilt : -tilt,
					(float) (own ? size * Balance.SLASH_FIRST_PERSON_SIZE : size),
					(float) (own ? Balance.SLASH_FIRST_PERSON_ALPHA : 1.0), upright);
		}
	}
}
