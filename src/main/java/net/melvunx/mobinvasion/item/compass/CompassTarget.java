package net.melvunx.mobinvasion.item.compass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.melvunx.mobinvasion.portal.CompassIcon;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/** Un portail désigné par la boussole, avec ce qu'il faut au client pour le représenter. */
public record CompassTarget(Kind kind, BlockPos pos, CompassIcon icon, Optional<UUID> activator) {
	public enum Kind implements StringIdentifiable {
		INVASION, RITUAL, TWIN;

		@Override
		public String asString() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	public static final Codec<CompassTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			StringIdentifiable.createCodec(Kind::values).fieldOf("kind").forGetter(CompassTarget::kind),
			BlockPos.CODEC.fieldOf("pos").forGetter(CompassTarget::pos),
			CompassIcon.CODEC.fieldOf("icon").forGetter(CompassTarget::icon),
			Uuids.INT_STREAM_CODEC.optionalFieldOf("activator").forGetter(CompassTarget::activator)
	).apply(instance, CompassTarget::new));
}
