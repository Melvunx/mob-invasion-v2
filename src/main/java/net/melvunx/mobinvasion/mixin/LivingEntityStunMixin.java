package net.melvunx.mobinvasion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.effect.StunHelmet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Les deux effets de l'étourdissement qu'aucun attribut ne permet d'obtenir. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityStunMixin {
	/** « Immobile » : ni déplacement, ni saut, ni IA, mais la gravité et le recul s'appliquent toujours. */
	@ModifyReturnValue(method = "isImmobile", at = @At("RETURN"))
	private boolean mobInvasion$freeze(boolean immobile) {
		return immobile || Stun.isStunned((LivingEntity) (Object) this);
	}

	/**
	 * Les chevaux, ânes, mules, dromadaires, lamas et renards redéfinissent {@code isImmobile} et ignorent la
	 * réponse ci-dessus : on la corrige aussi là où le mouvement la lit, quelle que soit la classe.
	 */
	@ModifyExpressionValue(method = "tickMovement",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isImmobile()Z"))
	private boolean mobInvasion$freezeOverrides(boolean immobile) {
		return immobile || Stun.isStunned((LivingEntity) (Object) this);
	}

	/** Dégâts finaux, après armure et résistance : tout ce qui blesse est augmenté. */
	@ModifyReturnValue(method = "modifyAppliedDamage", at = @At("RETURN"))
	private float mobInvasion$hurtMore(float amount, DamageSource source, float original) {
		LivingEntity entity = (LivingEntity) (Object) this;
		if (!Stun.hasDamageBonus(entity) || StunHelmet.removesDamageBonus(entity)) {
			return amount;
		}
		ModConfig config = ModConfig.get();
		return amount * (float) (entity instanceof PlayerEntity
				? config.stunPlayerDamageMultiplier() : config.stunMobDamageMultiplier());
	}
}
