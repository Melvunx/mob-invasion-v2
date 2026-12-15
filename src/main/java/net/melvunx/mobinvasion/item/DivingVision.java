package net.melvunx.mobinvasion.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Vision de nuit du Scaphandre des abysses, tant que la tête est sous l'eau. L'effet est posé sans icône ni particules,
 * ce qui sert aussi à le reconnaître : une potion du joueur n'est jamais touchée.
 */
public final class DivingVision {
	/** Sous 200 ticks, vanilla fait clignoter la vision de nuit : on renouvelle avant. */
	private static final int DURATION_TICKS = 240;
	private static final int REFRESH_TICKS = 220;

	private DivingVision() {
	}

	public static void tick(ServerPlayerEntity player) {
		boolean active = player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof DivingHelmetItem helmet
				&& helmet.hasNightVision() && player.isSubmergedIn(FluidTags.WATER);
		StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
		boolean ours = current != null && !current.shouldShowIcon() && !current.shouldShowParticles()
				&& current.getDuration() <= DURATION_TICKS;
		if (active && (current == null || ours && current.getDuration() < REFRESH_TICKS)) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, DURATION_TICKS, 0,
					false, false, false));
		} else if (!active && ours) {
			player.removeStatusEffect(StatusEffects.NIGHT_VISION);
		}
	}
}
