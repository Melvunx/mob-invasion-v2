package net.melvunx.mobinvasion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.melvunx.mobinvasion.boss.temp.CreeperLordEntity;
import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.portal.wave.PortalMobSpawner;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Explosion des creepers de portail : pas de dégâts aux blocs (les entités sont toujours touchées).
 * Ni Minecraft ni Fabric API n'offrent d'événement pour cela.
 */
@Mixin(CreeperEntity.class)
public abstract class CreeperEntityMixin {
	@Shadow
	private int currentFuseTime;

	/** Étourdi, sa mèche redescend, même s'il a été allumé au briquet. */
	@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/entity/mob/CreeperEntity;getFuseSpeed()I"))
	private int mobInvasion$stunnedFuse(int speed) {
		return Stun.isStunned((CreeperEntity) (Object) this) ? -1 : speed;
	}

	/** Le boss creeper explose sans disparaître : l'explosion vanilla le retirerait du monde. */
	@Inject(method = "explode", at = @At("HEAD"), cancellable = true)
	private void mobInvasion$keepBossAlive(CallbackInfo info) {
		if ((Object) this instanceof CreeperLordEntity boss) {
			boss.blast();
			currentFuseTime = 0;
			info.cancel();
		}
	}

	@ModifyArg(method = "explode", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/World;createExplosion(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/world/World$ExplosionSourceType;)Lnet/minecraft/world/explosion/Explosion;"),
			index = 5)
	private World.ExplosionSourceType mobInvasion$spareBlocks(World.ExplosionSourceType type) {
		CreeperEntity creeper = (CreeperEntity) (Object) this;
		boolean fromPortal = creeper.getCommandTags().contains(PortalMobSpawner.MOB_TAG);
		return fromPortal && !ModConfig.get().portalCreeperBlockDamage() ? World.ExplosionSourceType.NONE : type;
	}
}
