package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Serveur → client : ton coup de bouclier sera de nouveau prêt dans autant de ticks. */
public record ShieldCooldownPayload(int ticks) implements CustomPayload {
	public static final Id<ShieldCooldownPayload> ID = new Id<>(MobInvasion.id("shield_cooldown"));
	public static final PacketCodec<RegistryByteBuf, ShieldCooldownPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, ShieldCooldownPayload::ticks,
			ShieldCooldownPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
