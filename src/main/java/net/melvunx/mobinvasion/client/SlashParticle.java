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
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

/**
 * Une traînée de coup : un plan horizontal posé dans le monde, qui ne se tourne pas vers la caméra (contrairement à
 * une particule ordinaire). Le haut de l'image pointe dans la direction du coup. Les débris de la pelle font
 * exception : leur image est vue de côté, ils restent face à la caméra.
 *
 * <p>Ses propres traînées d'épée et de hache, en première personne, seraient vues presque par la tranche : elles
 * suivent alors le regard, inclinées vers le joueur, et l'accompagnent quand il saute ou avance.
 *
 * <p>Fabric : {@link ParticleFactoryRegistry} ; NeoForge : {@code RegisterParticleProvidersEvent}.
 */
public final class SlashParticle extends SpriteBillboardParticle {
	private static final int LIFETIME_TICKS = 8;
	/** Les traînées de lame en première personne restent un peu plus longtemps, pour avoir le temps de les lire. */
	private static final int OWN_BLADE_LIFETIME_TICKS = 10;
	/** Place d'une traînée de lame par rapport aux yeux : devant, et un peu sous le regard (en blocs). */
	private static final double OWN_BLADE_DISTANCE = 1.3;
	private static final double OWN_BLADE_DROP = 0.25;
	/** Inclinaison de la traînée d'épée, d'un côté ou de l'autre au hasard. */
	private static final float SWORD_TILT = (float) Math.toRadians(18);

	private final SpriteProvider sprites;
	/** Null : la particule reste face à la caméra. */
	private final Quaternionf orientation;
	/** Décalage par rapport à la caméra d'une traînée qui l'accompagne ; null pour une traînée posée dans le monde. */
	private Vec3d fromCamera;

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

	/** Attache la traînée aux yeux du joueur : devant son regard, le bord lointain relevé. */
	private void followCamera(Camera camera, float roll, double lean) {
		float yaw = (float) Math.toRadians(camera.getYaw());
		float pitch = (float) Math.toRadians(camera.getPitch());
		this.fromCamera = Vec3d.fromPolar(camera.getPitch(), camera.getYaw()).multiply(OWN_BLADE_DISTANCE)
				.add(0, -OWN_BLADE_DROP, 0);
		this.orientation.rotationY((float) Math.PI - yaw)
				.rotateX(-pitch)
				.rotateX((float) (-Math.PI / 2 + Math.toRadians(lean)))
				.rotateY(roll);
		this.maxAge = OWN_BLADE_LIFETIME_TICKS;
		stick(camera);
	}

	private void stick(Camera camera) {
		Vec3d pos = camera.getPos().add(this.fromCamera);
		this.setPos(pos.x, pos.y, pos.z);
		this.prevPosX = pos.x;
		this.prevPosY = pos.y;
		this.prevPosZ = pos.z;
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
		if (this.fromCamera != null) {
			stick(camera);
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
		register(registry, ModParticles.SLASH_SWORD, Balance.SLASH_SWORD_SIZE, SWORD_TILT, Shape.BLADE);
		register(registry, ModParticles.SLASH_AXE, Balance.SLASH_AXE_SIZE, 0, Shape.AXE);
		register(registry, ModParticles.SLASH_SHOVEL, Balance.SLASH_SHOVEL_SIZE, 0, Shape.GROUND);
		register(registry, ModParticles.SLASH_WHIRL, Balance.WHIRL_RADIUS, 0, Shape.RING);
		register(registry, ModParticles.SLASH_SHOVEL_DEBRIS, Balance.SLASH_DEBRIS_SIZE, 0, Shape.UPRIGHT);
	}

	/** Le même rendu pour toutes les couleurs d'une forme. */
	private static void register(ParticleFactoryRegistry registry, SimpleParticleType type, double size, float tilt,
								 Shape shape) {
		for (SimpleParticleType variant : ModParticles.slashVariants(type)) {
			registry.register(variant, sprites -> new Factory(sprites, size, tilt, shape));
		}
	}

	/** Lame : épée. Hache : une lame plus petite et moins inclinée. Sol : onde de la pelle. Anneau : Tourbillon. Debout : débris face à la caméra. */
	private enum Shape {
		BLADE, AXE, GROUND, RING, UPRIGHT;

		double firstPersonSize() {
			return switch (this) {
				case BLADE -> Balance.SLASH_FIRST_PERSON_BLADE_SIZE;
				case AXE -> Balance.SLASH_FIRST_PERSON_AXE_SIZE;
				case GROUND, RING, UPRIGHT -> Balance.SLASH_FIRST_PERSON_SIZE;
			};
		}

		double firstPersonAlpha() {
			return switch (this) {
				case BLADE, AXE, RING -> Balance.SLASH_FIRST_PERSON_BLADE_ALPHA;
				case GROUND, UPRIGHT -> Balance.SLASH_FIRST_PERSON_ALPHA;
			};
		}
	}

	/** Les « vitesses » portent l'angle du coup et l'id de l'attaquant, voir {@code item/SlashTrails}. */
	private record Factory(SpriteProvider sprites, double size, float tilt, Shape shape)
			implements ParticleFactory<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z,
									   double yaw, double attackerId, double unused) {
			MinecraftClient client = MinecraftClient.getInstance();
			Entity camera = client.getCameraEntity();
			boolean own = camera != null && camera.getId() == (int) attackerId
					&& client.options.getPerspective().isFirstPerson();
			float roll = world.random.nextBoolean() ? tilt : -tilt;
			SlashParticle particle = new SlashParticle(world, x, y, z, sprites, (float) yaw, roll,
					(float) (own ? size * shape.firstPersonSize() : size),
					(float) (own ? shape.firstPersonAlpha() : 1.0), shape == Shape.UPRIGHT);
			if (own && (shape == Shape.BLADE || shape == Shape.AXE)) {
				particle.followCamera(client.gameRenderer.getCamera(), roll,
						shape == Shape.AXE ? Balance.SLASH_FIRST_PERSON_AXE_TILT : Balance.SLASH_FIRST_PERSON_TILT);
			}
			return particle;
		}
	}
}
