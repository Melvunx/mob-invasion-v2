package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Serveur → client : cette entité est étourdie pour encore autant de ticks. */
public record StunPayload(int entityId, int ticks) implements CustomPayload {
	public static final Id<StunPayload> ID = new Id<>(MobInvasion.id("stun"));
	public static final PacketCodec<RegistryByteBuf, StunPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, StunPayload::entityId,
			PacketCodecs.VAR_INT, StunPayload::ticks,
			StunPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
