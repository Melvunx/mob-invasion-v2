package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/** Client → serveur : le joueur appuie sur la touche de recharge du Lance-côtes. Rien à transporter. */
public record RibReloadPayload() implements CustomPayload {
	public static final Id<RibReloadPayload> ID = new Id<>(MobInvasion.id("rib_reload"));
	public static final PacketCodec<RegistryByteBuf, RibReloadPayload> CODEC = PacketCodec.unit(new RibReloadPayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
