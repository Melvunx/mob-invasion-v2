package net.melvunx.mobinvasion.item.compass;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;

import java.util.Locale;

/** Famille de portails que cherche une boussole. */
public enum CompassMode implements StringIdentifiable {
	/** Portails d'invasion et rituels. */
	INVASION,
	/** Portails jumeaux : pas encore codés, la boussole reste éteinte. */
	TWIN;

	public static final Codec<CompassMode> CODEC = StringIdentifiable.createCodec(CompassMode::values);
	public static final PacketCodec<ByteBuf, CompassMode> PACKET_CODEC =
			PacketCodecs.indexed(index -> values()[Math.floorMod(index, values().length)], CompassMode::ordinal);

	public CompassMode next() {
		return values()[(ordinal() + 1) % values().length];
	}

	public String translationKey() {
		return "message.mob-invasion.compass." + asString();
	}

	@Override
	public String asString() {
		return name().toLowerCase(Locale.ROOT);
	}
}
