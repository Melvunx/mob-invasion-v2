package net.melvunx.mobinvasion.mixin;

import net.melvunx.mobinvasion.effect.MilkInstability;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.MilkBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Seul point de contact avec le lait : Fabric API n'a pas d'événement « effets effacés ».
 * On cible l'appel dans le seau de lait, pas {@code LivingEntity#clearStatusEffects}, pour que le totem
 * d'immortalité et {@code /effect clear} gardent leur comportement.
 */
@Mixin(MilkBucketItem.class)
public class MilkBucketItemMixin {
	@Redirect(method = "finishUsing", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;clearStatusEffects()Z"))
	private boolean mobinvasion$clearKeepingInstability(LivingEntity entity) {
		return MilkInstability.clearKeepingInstability(entity);
	}
}
