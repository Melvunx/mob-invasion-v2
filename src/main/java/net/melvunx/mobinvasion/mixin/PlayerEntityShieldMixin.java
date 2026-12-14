package net.melvunx.mobinvasion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.melvunx.mobinvasion.item.DoorShieldItem;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla ne reconnaît que {@code Items.SHIELD} pour user un bouclier et pour le mettre en recharge après un
 * coup de hache : sans ça, le Bouclier-porte serait indestructible et insensible aux haches.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityShieldMixin {
	/** Durée de la désactivation par la hache, comme vanilla. */
	private static final int DISABLE_TICKS = 100;

	@ModifyExpressionValue(method = "damageShield", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
	private boolean mobInvasion$wearDoorShield(boolean isShield) {
		return isShield || ((PlayerEntity) (Object) this).getActiveItem().getItem() instanceof DoorShieldItem;
	}

	@Inject(method = "disableShield", at = @At("TAIL"))
	private void mobInvasion$disableDoorShield(CallbackInfo info) {
		((PlayerEntity) (Object) this).getItemCooldownManager().set(ModItems.DOOR_SHIELD, DISABLE_TICKS);
	}
}
