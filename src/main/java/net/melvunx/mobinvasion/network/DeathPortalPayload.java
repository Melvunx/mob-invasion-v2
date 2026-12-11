package net.melvunx.mobinvasion.network;

import net.melvunx.mobinvasion.MobInvasion;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Serveur → client : de quoi animer le Portail de point de mort sans rien demander à chaque image.
 *
 * @param expireTime  temps de jeu à partir duquel le délai est dépassé, ou {@link #NONE} si le joueur n'est jamais mort
 * @param urgentTicks seuil sous lequel l'objet passe en « urgent »
 */
public record DeathPortalPayload(long expireTime, int urgentTicks) implements CustomPayload {
	public static final long NONE = -1;
	public static final Id<DeathPortalPayload> ID = new Id<>(MobInvasion.id("death_portal"));
	public static final PacketCodec<RegistryByteBuf, DeathPortalPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_LONG, DeathPortalPayload::expireTime,
			PacketCodecs.VAR_INT, DeathPortalPayload::urgentTicks,
			DeathPortalPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
