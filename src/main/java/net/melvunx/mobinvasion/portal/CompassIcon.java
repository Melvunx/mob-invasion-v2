package net.melvunx.mobinvasion.portal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

import java.util.Optional;

/**
 * Comment la boussole dimensionnelle représente un type de portail (champ « compass » du JSON).
 * Le client dessine la tête depuis la texture désignée : rien n'est copié dans le mod.
 *
 * @param head          texture du mob dont on dessine la tête ; absente, la boussole affiche « ? »
 * @param overlay       surcouche de la tête (yeux de l'enderman, couche externe du noyé)
 * @param textureHeight hauteur de ces textures (leur largeur est toujours 64)
 * @param dark          tête sombre : fond plus clair
 * @param mixed         portail mixte : « ? », sans révéler les mobs
 */
public record CompassIcon(Optional<Identifier> head, Optional<Identifier> overlay, int textureHeight,
						  boolean dark, boolean mixed) {
	private static final int DEFAULT_TEXTURE_HEIGHT = 64;

	public static final CompassIcon UNKNOWN = new CompassIcon(Optional.empty(), Optional.empty(), DEFAULT_TEXTURE_HEIGHT, false, true);

	public static final Codec<CompassIcon> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Identifier.CODEC.optionalFieldOf("head").forGetter(CompassIcon::head),
			Identifier.CODEC.optionalFieldOf("overlay").forGetter(CompassIcon::overlay),
			Codecs.POSITIVE_INT.optionalFieldOf("texture_height", DEFAULT_TEXTURE_HEIGHT).forGetter(CompassIcon::textureHeight),
			Codec.BOOL.optionalFieldOf("dark", false).forGetter(CompassIcon::dark),
			Codec.BOOL.optionalFieldOf("mixed", false).forGetter(CompassIcon::mixed)
	).apply(instance, CompassIcon::new));
}
