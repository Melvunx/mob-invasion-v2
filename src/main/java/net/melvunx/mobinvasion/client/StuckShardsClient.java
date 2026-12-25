package net.melvunx.mobinvasion.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.melvunx.mobinvasion.client.render.RibShardRenderer;
import net.melvunx.mobinvasion.item.RibAmmoItem;
import net.melvunx.mobinvasion.network.StuckShardsPayload;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Les éclats plantés dans les êtres vivants. Ils sont dessinés après l'entité, quel que soit son rendu (vanilla ou
 * GeckoLib) : ils suivent le corps, pas le mouvement des membres.
 */
public final class StuckShardsClient {
	/** Par numéro d'entité : le paquet peut arriver avant l'entité elle-même. */
	private static final Int2ObjectMap<Received> SHARDS = new Int2ObjectOpenHashMap<>();

	private record Received(List<StuckShardsPayload.Shard> shards, long time) {
	}

	private StuckShardsClient() {
	}

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(StuckShardsPayload.ID, (payload, context) -> {
			if (payload.shards().isEmpty() || context.client().world == null) {
				SHARDS.remove(payload.entityId());
			} else {
				SHARDS.put(payload.entityId(), new Received(payload.shards(), context.client().world.getTime()));
			}
		});
		ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> SHARDS.remove(entity.getId()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SHARDS.clear());
	}

	/** Appelé après le rendu de chaque entité, le repère étant à ses pieds. */
	public static void render(Entity entity, float tickDelta, MatrixStack matrices,
			VertexConsumerProvider vertexConsumers, int light) {
		if (SHARDS.isEmpty() || !(entity instanceof LivingEntity living) || living.isInvisible() || living.deathTime > 0) {
			return;
		}
		Received received = SHARDS.get(entity.getId());
		if (received == null) {
			return;
		}
		long age = entity.getWorld().getTime() - received.time();
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(
				-MathHelper.lerpAngleDegrees(tickDelta, living.prevBodyYaw, living.bodyYaw)));
		for (StuckShardsPayload.Shard shard : received.shards()) {
			if (shard.ticks() >= 0 && age >= shard.ticks()) {
				continue;
			}
			Vec3d offset = shard.offset();
			matrices.push();
			matrices.translate(offset.x, offset.y, offset.z);
			if (shard.mark()) {
				RibShardRenderer.draw(matrices, vertexConsumers, light, RibShardRenderer.MARK, shard.direction(), 0, 0);
			} else {
				RibShardRenderer.draw(matrices, vertexConsumers, light,
						RibShardRenderer.model(RibAmmoItem.Kind.byOrdinal(shard.kind())), shard.direction(), 0,
						RibShardRenderer.SUNK);
			}
			matrices.pop();
		}
		matrices.pop();
	}
}
