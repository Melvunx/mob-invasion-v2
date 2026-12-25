package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Serveur → client : tout ce qui est planté dans cette entité (la liste remplace la précédente). */
public record StuckShardsPayload(int entityId, List<Shard> shards) implements CustomPayload {
	/**
	 * @param kind      ordinal de la munition
	 * @param mark      marque laissée par la ferraille qui traverse, et non un projectile planté
	 * @param offset    position par rapport aux pieds, dans le repère du corps (+z = devant)
	 * @param direction sens du modèle, dans le même repère
	 * @param ticks     durée restante, ou -1 pour toute la vie de l'entité
	 */
	public record Shard(int kind, boolean mark, Vec3d offset, Vec3d direction, int ticks) {
	}

	public static final Id<StuckShardsPayload> ID = new Id<>(MobInvasion.id("stuck_shards"));
	public static final PacketCodec<RegistryByteBuf, StuckShardsPayload> CODEC =
			PacketCodec.of(StuckShardsPayload::write, StuckShardsPayload::read);

	private void write(RegistryByteBuf buf) {
		buf.writeVarInt(entityId);
		buf.writeVarInt(shards.size());
		for (Shard shard : shards) {
			buf.writeVarInt(shard.kind());
			buf.writeBoolean(shard.mark());
			buf.writeVec3d(shard.offset());
			buf.writeVec3d(shard.direction());
			buf.writeVarInt(shard.ticks());
		}
	}

	private static StuckShardsPayload read(RegistryByteBuf buf) {
		int entityId = buf.readVarInt();
		int size = buf.readVarInt();
		List<Shard> shards = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			shards.add(new Shard(buf.readVarInt(), buf.readBoolean(), buf.readVec3d(), buf.readVec3d(), buf.readVarInt()));
		}
		return new StuckShardsPayload(entityId, shards);
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
