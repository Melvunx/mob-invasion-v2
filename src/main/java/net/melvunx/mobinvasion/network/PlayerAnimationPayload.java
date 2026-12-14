package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Serveur → client : un joueur fait un geste.
 *
 * @param entityId  joueur concerné, qui n'est pas forcément celui qui reçoit
 * @param animation nom de l'animation, sans le suffixe de côté
 * @param leftArm   vrai si le geste part du bras gauche
 */
public record PlayerAnimationPayload(int entityId, Identifier animation, boolean leftArm) implements CustomPayload {
	public static final Id<PlayerAnimationPayload> ID = new Id<>(MobInvasion.id("player_animation"));
	public static final PacketCodec<RegistryByteBuf, PlayerAnimationPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, PlayerAnimationPayload::entityId,
			Identifier.PACKET_CODEC, PlayerAnimationPayload::animation,
			PacketCodecs.BOOL, PlayerAnimationPayload::leftArm,
			PlayerAnimationPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
