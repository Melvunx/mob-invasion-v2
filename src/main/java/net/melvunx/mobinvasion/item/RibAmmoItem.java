package net.melvunx.mobinvasion.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Munition du Lance-côtes. Le tambour retient le numéro du type ({@link Kind#ordinal()}), pas l'objet : le tir
 * en déduit son effet sans avoir à relire un identifiant.
 */
public class RibAmmoItem extends Item {
	/** Os : tir de base. Ferraille : traverse toutes les cibles de la ligne. Bobine : peut étourdir. */
	public enum Kind {
		BONE, SCRAP, COIL;

		public static Kind byOrdinal(int ordinal) {
			Kind[] kinds = values();
			return kinds[Math.floorMod(ordinal, kinds.length)];
		}
	}

	private final Kind kind;

	public RibAmmoItem(Kind kind, Settings settings) {
		super(settings);
		this.kind = kind;
	}

	public Kind kind() {
		return kind;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.mob-invasion.rib_ammo." + kind.name().toLowerCase() + ".tooltip")
				.formatted(Formatting.GRAY));
	}
}
