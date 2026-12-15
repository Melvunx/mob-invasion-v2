package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Client → serveur : la touche d'attaque vient d'être enfoncée ou relâchée avec la foreuse en main. */
public record DrillInputPayload(boolean pressing) implements CustomPayload {
	public static final Id<DrillInputPayload> ID = new Id<>(MobInvasion.id("drill_input"));

	public static final PacketCodec<RegistryByteBuf, DrillInputPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.BOOL, DrillInputPayload::pressing, DrillInputPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
