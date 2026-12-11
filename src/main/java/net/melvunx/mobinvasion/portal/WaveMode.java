package net.melvunx.mobinvasion.portal;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

import java.util.Locale;

/** Quand une vague est-elle finie sur un portail naturel (un rituel est toujours en {@link #KILL_ALL}). */
public enum WaveMode implements StringIdentifiable {
	/** Dès que tous ses mobs sont sortis. */
	CONTINUOUS,
	/** Quand tous ses mobs sont morts. */
	KILL_ALL;

	public static final Codec<WaveMode> CODEC = StringIdentifiable.createCodec(WaveMode::values);

	@Override
	public String asString() {
		return name().toLowerCase(Locale.ROOT);
	}
}
