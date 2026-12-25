package net.melvunx.mobinvasion.effect;

import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.ItemStack;

/**
 * Protection du casque contre l'étourdissement, pour les joueurs comme pour les mobs.
 * Cuir, maille, tortue et casques d'autres mods : aucun effet (comme sans casque).
 */
public final class StunHelmet {
	private StunHelmet() {
	}

	/** Catégorie du casque porté ({@code NONE} sans casque ou pour un matériau sans effet). */
	private static Kind kind(LivingEntity entity) {
		ItemStack stack = entity.getEquippedStack(EquipmentSlot.HEAD);
		if (!(stack.getItem() instanceof ArmorItem armor)) {
			return Kind.NONE;
		}
		if (armor.getMaterial().equals(ArmorMaterials.IRON)) {
			return Kind.IRON;
		}
		if (armor.getMaterial().equals(ArmorMaterials.GOLD)) {
			return Kind.GOLD;
		}
		if (armor.getMaterial().equals(ArmorMaterials.DIAMOND)) {
			return Kind.DIAMOND;
		}
		if (armor.getMaterial().equals(ArmorMaterials.NETHERITE)) {
			return Kind.NETHERITE;
		}
		return Kind.NONE;
	}

	/** Secondes retirées de la durée de l'étourdissement. */
	public static double secondsRemoved(LivingEntity entity) {
		ModConfig config = ModConfig.get();
		return switch (kind(entity)) {
			case IRON -> config.stunHelmetSecondsIron();
			case GOLD -> config.stunHelmetSecondsGold();
			case DIAMOND -> config.stunHelmetSecondsDiamond();
			case NETHERITE -> config.stunHelmetSecondsNetherite();
			case NONE -> 0;
		};
	}

	/** Facteur multiplié à la chance d'être étourdi (1 = inchangée ; l'or ne la réduit pas). */
	public static double chanceFactor(LivingEntity entity) {
		ModConfig config = ModConfig.get();
		return switch (kind(entity)) {
			case IRON -> config.stunHelmetChanceIron();
			case DIAMOND -> config.stunHelmetChanceDiamond();
			case NETHERITE -> config.stunHelmetChanceNetherite();
			case GOLD, NONE -> 1;
		};
	}

	/** Vrai si le porteur étourdi ne subit plus le multiplicateur de dégâts (netherite). */
	public static boolean removesDamageBonus(LivingEntity entity) {
		return ModConfig.get().stunHelmetNetheriteNoBonus() && kind(entity) == Kind.NETHERITE;
	}

	private enum Kind {
		NONE, IRON, GOLD, DIAMOND, NETHERITE
	}
}
