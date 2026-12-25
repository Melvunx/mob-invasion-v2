package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Client → serveur : la munition choisie à la roue ({@code RibAmmoItem.Kind#ordinal()}). */
public record RibSelectPayload(int kind) implements CustomPayload {
	public static final Id<RibSelectPayload> ID = new Id<>(MobInvasion.id("rib_select"));
	public static final PacketCodec<RegistryByteBuf, RibSelectPayload> CODEC =
			PacketCodec.tuple(PacketCodecs.VAR_INT, RibSelectPayload::kind, RibSelectPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
