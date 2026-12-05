package net.melvunx.mobinvasion.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.compass.CompassTarget;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

import java.util.Optional;

/** Serveur → client : les portails que désignent les boussoles du joueur. */
public record CompassTargetsPayload(Optional<CompassTarget> invasion, Optional<CompassTarget> twin) implements CustomPayload {
	public static final CompassTargetsPayload EMPTY = new CompassTargetsPayload(Optional.empty(), Optional.empty());
	public static final Id<CompassTargetsPayload> ID = new Id<>(MobInvasion.id("compass_targets"));

	private static final Codec<CompassTargetsPayload> DATA_CODEC = RecordCodecBuilder.create(instance -> instance.group(
			CompassTarget.CODEC.optionalFieldOf("invasion").forGetter(CompassTargetsPayload::invasion),
			CompassTarget.CODEC.optionalFieldOf("twin").forGetter(CompassTargetsPayload::twin)
	).apply(instance, CompassTargetsPayload::new));

	public static final PacketCodec<RegistryByteBuf, CompassTargetsPayload> CODEC = PacketCodecs.registryCodec(DATA_CODEC);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
