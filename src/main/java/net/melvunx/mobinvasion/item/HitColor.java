package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.Nullable;

/**
 * La couleur d'un coup, commune à la traînée et à la particule de coup bonus. Par priorité décroissante : rouge
 * (Coup de grâce sur une cible étourdie et ralentie), orange (critique), jaune (cible étourdie), bleu (Coup de grâce
 * sur une cible ralentie), sinon blanc.
 */
public enum HitColor {
	WHITE, YELLOW, ORANGE, RED, BLUE;

	/**
	 * À lire avant que le coup n'applique ses propres effets (Sape, étourdissement).
	 *
	 * @param striker le joueur qui frappe lui-même avec son arme, ou null (flèche, feu, mob…) : Coup de grâce ne
	 *                joue que dans ce cas
	 */
	public static HitColor of(LivingEntity target, @Nullable PlayerEntity striker, boolean critical) {
		boolean stunned = Stun.hasDamageBonus(target);
		boolean slowed = target.hasStatusEffect(StatusEffects.SLOWNESS);
		boolean finisher = striker != null && ModEnchantments.level(striker.getWorld(), ModEnchantments.FINISHER,
				striker.getMainHandStack()) > 0;
		if (finisher && stunned && slowed) {
			return RED;
		}
		if (critical) {
			return ORANGE;
		}
		if (stunned) {
			return YELLOW;
		}
		return finisher && slowed ? BLUE : WHITE;
	}
}
