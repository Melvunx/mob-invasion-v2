package net.melvunx.mobinvasion.travel;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.GlobalPos;

/**
 * Lieu enregistré dans un rappel lié : dimension, bloc et direction du regard.
 * La direction sert à faire sortir le joueur du portail d'arrivée face au même côté qu'à l'enregistrement.
 */
public record BoundMark(GlobalPos pos, float yaw) {
	public static final Codec<BoundMark> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			GlobalPos.CODEC.fieldOf("pos").forGetter(BoundMark::pos),
			Codec.FLOAT.fieldOf("yaw").forGetter(BoundMark::yaw)
	).apply(instance, BoundMark::new));

	public static final PacketCodec<RegistryByteBuf, BoundMark> PACKET_CODEC = PacketCodec.tuple(
			GlobalPos.PACKET_CODEC, BoundMark::pos,
			PacketCodecs.FLOAT, BoundMark::yaw,
			BoundMark::new);
}
