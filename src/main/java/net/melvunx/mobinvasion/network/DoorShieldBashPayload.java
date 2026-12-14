package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/** Client → serveur : le joueur donne un coup de bouclier. Rien à transporter, le serveur sait qui l'envoie. */
public record DoorShieldBashPayload() implements CustomPayload {
	public static final Id<DoorShieldBashPayload> ID = new Id<>(MobInvasion.id("door_shield_bash"));
	public static final PacketCodec<RegistryByteBuf, DoorShieldBashPayload> CODEC =
			PacketCodec.unit(new DoorShieldBashPayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
