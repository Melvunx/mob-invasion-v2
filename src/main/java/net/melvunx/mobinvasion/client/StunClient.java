package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.network.StunPayload;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/** L'étourdissement vu du client : étoiles autour de la tête, tête qui roule, commandes coupées et vue qui se trouble. */
public final class StunClient {
	/** Les deux textures se suivent autour de la tête, une étoile sur deux. */
	private static final Identifier[] STAR_TEXTURES = {
			MobInvasion.id("textures/entity/stun_star.png"),
			MobInvasion.id("textures/entity/stun_star_b.png")
	};
	private static final int STARS = 4;
	/** Radians par tick : un tour en environ 1,5 s. */
	private static final float ORBIT_SPEED = 0.21F;
	private static final float STAR_SIZE = 0.22F;
	private static final float ABOVE_HEAD = 0.2F;
	private static final float MIN_RADIUS = 0.4F;
	/** Durée d'une alternance net, flou, net : deux par étourdissement de joueur. */
	private static final float BLUR_PERIOD_TICKS = 15;
	/** Derniers ticks pendant lesquels le flou retombe au lieu de disparaître d'un coup. */
	private static final float BLUR_FADE_TICKS = 4;

	/** Entités étourdies (id) et heure du monde à laquelle elles cessent de l'être. */
	private static final Map<Integer, Long> STUNNED = new HashMap<>();
	private static boolean keysReleased;
	/** Heure du monde à laquelle le joueur local a été étourdi : les alternances partent d'une vue nette. */
	private static long stunnedSince;

	private StunClient() {
	}

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(StunPayload.ID, (payload, context) ->
				STUNNED.put(payload.entityId(), context.player().getWorld().getTime() + payload.ticks()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STUNNED.clear());
		ClientTickEvents.START_CLIENT_TICK.register(StunClient::holdKeys);
		WorldRenderEvents.AFTER_ENTITIES.register(StunClient::renderStars);
	}

	public static boolean isStunned(Entity entity) {
		Long until = STUNNED.get(entity.getId());
		return until != null && until > entity.getWorld().getTime();
	}

	/** Lève toutes les touches tant que le joueur est étourdi, puis relit celles qu'il tient encore. */
	private static void holdKeys(MinecraftClient client) {
		if (client.player != null && Stun.isStunned(client.player)) {
			if (!keysReleased) {
				stunnedSince = client.player.getWorld().getTime();
			}
			KeyBinding.unpressAll();
			keysReleased = true;
		} else if (keysReleased) {
			keysReleased = false;
			if (client.currentScreen == null) {
				KeyBinding.updatePressedStates();
			}
		}
	}

	/** Rayon du flou à appliquer à cette image ; 0 si la vue doit rester nette. */
	public static float blurRadius(float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || !client.options.getPerspective().isFirstPerson()) {
			return 0;
		}
		StatusEffectInstance stun = client.player.getStatusEffect(ModEffects.STUN);
		if (stun == null) {
			return 0;
		}
		float elapsed = client.player.getWorld().getTime() - stunnedSince + tickDelta;
		float wave = (1 - MathHelper.cos(elapsed / BLUR_PERIOD_TICKS * MathHelper.TAU)) / 2;
		float fade = stun.isInfinite() ? 1 : MathHelper.clamp((stun.getDuration() - tickDelta) / BLUR_FADE_TICKS, 0, 1);
		// Au carré : les moments nets durent plus longtemps que les pics de flou
		return ModConfig.get().stunBlurRadius() * wave * wave * fade;
	}

	private static void renderStars(WorldRenderContext context) {
		if (STUNNED.isEmpty() || context.consumers() == null) {
			return;
		}
		long now = context.world().getTime();
		STUNNED.values().removeIf(until -> until <= now);
		float tickDelta = context.tickCounter().getTickDelta(false);
		Vec3d camera = context.camera().getPos();
		MatrixStack matrices = context.matrixStack();
		// Une couche par texture : demander un tampon ferme le précédent, donc une passe complète par texture
		for (int texture = 0; texture < STAR_TEXTURES.length; texture++) {
			VertexConsumer vertices = context.consumers()
					.getBuffer(RenderLayer.getEntityCutoutNoCull(STAR_TEXTURES[texture]));
			for (int id : STUNNED.keySet()) {
				// En première personne, les étoiles du joueur lui passeraient dans les yeux
				if (!(context.world().getEntityById(id) instanceof LivingEntity entity) || entity.isInvisible()
						|| entity == context.camera().getFocusedEntity() && !context.camera().isThirdPerson()) {
					continue;
				}
				Vec3d center = entity.getLerpedPos(tickDelta).add(0, entity.getHeight() + ABOVE_HEAD, 0).subtract(camera);
				float radius = Math.max(MIN_RADIUS, entity.getWidth() * 0.65F);
				for (int star = texture; star < STARS; star += STAR_TEXTURES.length) {
					float angle = (entity.age + tickDelta) * ORBIT_SPEED + star * MathHelper.TAU / STARS;
					matrices.push();
					matrices.translate(center.x + MathHelper.cos(angle) * radius,
							center.y + MathHelper.sin(angle * 2) * 0.05F, center.z + MathHelper.sin(angle) * radius);
					// Toujours face à la caméra
					matrices.multiply(context.camera().getRotation());
					matrices.scale(STAR_SIZE, STAR_SIZE, STAR_SIZE);
					quad(matrices.peek(), vertices);
					matrices.pop();
				}
			}
		}
	}

	private static void quad(MatrixStack.Entry entry, VertexConsumer vertices) {
		corner(entry, vertices, -0.5F, -0.5F, 0, 1);
		corner(entry, vertices, 0.5F, -0.5F, 1, 1);
		corner(entry, vertices, 0.5F, 0.5F, 1, 0);
		corner(entry, vertices, -0.5F, 0.5F, 0, 0);
	}

	private static void corner(MatrixStack.Entry entry, VertexConsumer vertices, float x, float y, float u, float v) {
		vertices.vertex(entry, x, y, 0).color(-1).texture(u, v).overlay(OverlayTexture.DEFAULT_UV)
				.light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(entry, 0, 1, 0);
	}
}
