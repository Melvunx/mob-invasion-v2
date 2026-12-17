package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.List;

/**
 * Pelle du déterré : une vraie pelle (elle aplatit l'herbe, creuse) dont le coup ralentit la cible (la Sape),
 * et qui creuse plus vite la terre, le sable et le gravier.
 */
public class RisenShovelItem extends ShovelItem {
	public static final String TOOLTIP_KEY = "item.mob-invasion.risen_shovel.tooltip";
	/** Animation PAL (player_animations/risen_shovel.json) : le coup de pelle lourd, joué à chaque swing. */
	public static final Identifier SWING_ANIMATION = MobInvasion.id("risen_shovel_swing");
	/** Animation PAL : le geste de creuser, joué quand le joueur casse un bloc (la pelle à plat, qui jette la terre). */
	public static final Identifier DIG_ANIMATION = MobInvasion.id("risen_shovel_dig");
	private static final int TICKS_PER_SECOND = 20;

	public RisenShovelItem(ToolMaterial material, Settings settings) {
		super(material, settings);
	}

	/**
	 * Un coup qui porte ralentit la cible. Appelé par {@code PlayerEntity#attack}, donc côté serveur
	 * seulement : pas de test de côté à faire, et le client voit l'effet par la synchro habituelle.
	 */
	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		boolean result = super.postHit(stack, target, attacker);
		int level = ModEnchantments.level(attacker.getWorld(), ModEnchantments.DEEP_SAP, stack);
		target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, slowTicks(level), slowAmplifier(level)),
				attacker);
		return result;
	}

	/** Durée de la lenteur : la base, plus un palier par niveau de Sape profonde. */
	public static int slowTicks(int deepSapLevel) {
		ModConfig config = ModConfig.get();
		return (int) Math.round((config.sapSlowSeconds() + deepSapLevel * config.deepSapSecondsStep()) * TICKS_PER_SECOND);
	}

	/** Force de la lenteur : la base, plus un cran à partir du niveau II de Sape profonde. */
	public static int slowAmplifier(int deepSapLevel) {
		return ModConfig.get().sapSlowAmplifier() + Math.max(0, deepSapLevel - 1);
	}

	/** Méthode d'{@code Item} : la vitesse de minage vanilla, augmentée sur les blocs meubles. */
	@Override
	public float getMiningSpeed(ItemStack stack, BlockState state) {
		float speed = super.getMiningSpeed(stack, state);
		if (state.isIn(BlockTags.DIRT) || state.isIn(BlockTags.SAND) || state.isOf(Blocks.GRAVEL)) {
			speed *= 1.0F + (float) ModConfig.get().sapDigSpeedBonus();
		}
		return speed;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(TOOLTIP_KEY).formatted(Formatting.GRAY));
	}
}
