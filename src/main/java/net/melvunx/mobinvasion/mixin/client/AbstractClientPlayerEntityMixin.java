package net.melvunx.mobinvasion.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.melvunx.mobinvasion.client.RibLauncherClient;
import net.minecraft.client.MinecraftClient;
import net.melvunx.mobinvasion.item.DrillWork;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Le champ de vision suit la vitesse du joueur : sans cela, l'image zoomerait à chaque coup de foreuse. On rend
 * à ce calcul la vitesse sans le malus de la foreuse ; les autres effets (lenteur, vitesse) zooment toujours.
 */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
	/** Part du champ de vision retirée à pleine charge (l'arc vanilla : 0,15). */
	private static final double RIB_ZOOM = 0.12;

	@ModifyExpressionValue(method = "getFovMultiplier", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;getAttributeValue(Lnet/minecraft/registry/entry/RegistryEntry;)D"))
	private double mobinvasion$ignoreDrillWeight(double speed) {
		EntityAttributeInstance instance = ((AbstractClientPlayerEntity) (Object) this)
				.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		EntityAttributeModifier weight = instance == null ? null : instance.getModifier(DrillWork.SLOWDOWN_ID);
		// Malus multiplicatif : il suffit de diviser. À -100 % la vitesse est nulle, il n'y a rien à retrouver.
		return weight == null || weight.value() <= -1 ? speed : speed / (1 + weight.value());
	}

	/** Léger zoom pendant qu'on arme le Lance-côtes, réglé par « Effets de champ de vision » comme pour l'arc. */
	@ModifyReturnValue(method = "getFovMultiplier", at = @At("RETURN"))
	private float mobinvasion$zoomWhileDrawing(float multiplier) {
		float draw = RibLauncherClient.draw((AbstractClientPlayerEntity) (Object) this, 0);
		if (draw < 0) {
			return multiplier;
		}
		double scale = MinecraftClient.getInstance().options.getFovEffectScale().getValue();
		return multiplier * (float) (1 - RIB_ZOOM * draw * draw * scale);
	}
}
