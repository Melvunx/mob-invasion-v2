package net.melvunx.mobinvasion.mixin;

import net.melvunx.mobinvasion.item.SlashTrails;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Traînée de coup des mobs : quand leur attaque au corps à corps a porté. */
@Mixin(MobEntity.class)
public abstract class MobSlashMixin {
	@Inject(method = "tryAttack", at = @At("RETURN"))
	private void mobinvasion$trail(Entity target, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) {
			SlashTrails.hit((MobEntity) (Object) this, target);
		}
	}
}
