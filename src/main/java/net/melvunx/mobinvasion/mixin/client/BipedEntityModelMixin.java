package net.melvunx.mobinvasion.mixin.client;

import net.melvunx.mobinvasion.client.DrillFirstPerson;
import net.melvunx.mobinvasion.client.DrillTremble;
import net.melvunx.mobinvasion.client.RibStance;
import net.melvunx.mobinvasion.client.StunClient;
import net.melvunx.mobinvasion.client.StunHead;
import net.melvunx.mobinvasion.item.DrillEquip;
import net.melvunx.mobinvasion.item.TwoHandedItem;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prise à deux mains en vue à la troisième personne : le bras qui tient la foreuse reste immobile et le bras
 * libre vient sur la poignée. Vanilla n'a pas de pose à ajouter à la liste, on corrige donc les bras après
 * le calcul des angles.
 */
@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin {
	/** Pose vanilla d'un bras qui tient un objet, sans le balancement de la marche ni du minage. */
	private static final float HOLDING_ARM_PITCH = -(float) Math.PI / 10.0F;
	private static final float SHOULDER_X = 5.0F;
	/** Angles en radians du bras qui rejoint la poignée : vers l'avant, puis vers le centre du corps. */
	private static final float SUPPORT_ARM_PITCH = -1.36F;
	private static final float SUPPORT_ARM_YAW = 1.08F;
	/** Depuis l'épaule vanilla le bras est trop court : on l'avance (en pixels) vers le centre et le bas. */
	private static final float SUPPORT_SHOULDER_X = 4.0F;
	private static final float SUPPORT_SHOULDER_DROP = 1.0F;
	private static final float SUPPORT_SHOULDER_Z = -2.5F;
	/** Ce que vanilla ajoute aux bras d'un joueur accroupi. */
	private static final float SNEAKING_PITCH = 0.4F;
	/** Accroupi, le bras libre a sa propre correction : avec celle de vanilla, la main rate la poignée. */
	private static final float SNEAKING_SUPPORT_PITCH = 0.28F;
	private static final float SNEAKING_SUPPORT_YAW = 0.18F;

	/** Amplitude de la vibration des épaules, en pixels du modèle. */
	private static final float TREMBLE = 0.35F;

	/** Bras porteur quand la foreuse n'est pas encore levée : elle pend derrière la hanche. */
	private static final float LOWERED_ARM_PITCH = 0.45F;

	@Shadow
	@Final
	public ModelPart head;

	@Shadow
	@Final
	public ModelPart hat;

	@Shadow
	@Final
	public ModelPart body;

	@Shadow
	@Final
	public ModelPart rightArm;

	@Shadow
	@Final
	public ModelPart leftArm;

	/** Le modèle est partagé entre les entités : il faut remettre le roulis à zéro après une entité étourdie. */
	@Unique
	private boolean mobinvasion$rolled;

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void mobinvasion$stunnedHead(LivingEntity entity, float limbAngle, float limbDistance,
			float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		if (StunClient.isStunned(entity)) {
			head.pitch = StunHead.pitch(animationProgress);
			head.yaw = StunHead.yaw(animationProgress);
			head.roll = StunHead.roll(animationProgress);
			mobinvasion$rolled = true;
		} else if (mobinvasion$rolled) {
			head.roll = 0.0F;
			mobinvasion$rolled = false;
		} else {
			return;
		}
		hat.copyTransform(head);
	}

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void mobinvasion$holdWithBothHands(LivingEntity entity, float limbAngle, float limbDistance,
			float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		if (DrillFirstPerson.isDrawingArm() || !(entity instanceof PlayerEntity) || !TwoHandedItem.isHeldBy(entity)
				|| entity.isSleeping() || entity.isInSwimmingPose() || entity.isFallFlying()) {
			return;
		}
		boolean rightHanded = entity.getMainArm() == Arm.RIGHT;
		// +1 côté gauche du modèle, -1 côté droit
		float supportSide = rightHanded ? 1.0F : -1.0F;
		boolean sneaking = entity.isInSneakingPose();

		// Vanilla fait pivoter le torse à chaque coup « de pioche » : une foreuse ne se balance pas
		body.yaw = 0.0F;

		// Dégainage : de 0 (en position) à 1 (foreuse basse, main libre pas encore sur la poignée)
		float lowered = DrillEquip.lowering(entity, animationProgress - entity.age);
		float raised = 1.0F - lowered;

		ModelPart holding = rightHanded ? rightArm : leftArm;
		holding.pitch = MathHelper.lerp(lowered, HOLDING_ARM_PITCH, LOWERED_ARM_PITCH)
				+ (sneaking ? SNEAKING_PITCH : 0.0F);
		holding.yaw = 0.0F;
		holding.roll = 0.0F;
		holding.pivotX = -supportSide * SHOULDER_X;
		holding.pivotZ = 0.0F;

		// Vanilla recalcule les pivots à chaque image : ces décalages ne restent pas après avoir lâché la foreuse
		ModelPart support = rightHanded ? leftArm : rightArm;
		support.pitch = raised * (SUPPORT_ARM_PITCH + (sneaking ? SNEAKING_SUPPORT_PITCH : 0.0F))
				+ lowered * (sneaking ? SNEAKING_PITCH : 0.0F);
		support.yaw = raised * supportSide * (SUPPORT_ARM_YAW + (sneaking ? SNEAKING_SUPPORT_YAW : 0.0F));
		support.roll = 0.0F;
		support.pivotX = MathHelper.lerp(lowered, supportSide * SUPPORT_SHOULDER_X, supportSide * SHOULDER_X);
		support.pivotY += raised * SUPPORT_SHOULDER_DROP;
		support.pivotZ = raised * SUPPORT_SHOULDER_Z;

		if (DrillTremble.isActive(entity)) {
			// Même décalage aux deux épaules : la foreuse suit son bras et la main libre reste sur la poignée
			Vector2f offset = DrillTremble.offset(animationProgress, entity.getId());
			holding.pivotY += offset.y * TREMBLE;
			holding.pivotZ += offset.x * TREMBLE;
			support.pivotY += offset.y * TREMBLE;
			support.pivotZ += offset.x * TREMBLE;
		}
	}

	// Le geste du Lance-côtes est fini : le bras libre repart en arrière chercher le bouclier. Pendant le geste,
	// c'est l'animation qui tient les bras (voir PlayerGestures).
	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void mobinvasion$takeShieldBack(LivingEntity entity, float limbAngle, float limbDistance,
			float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		if (!(entity instanceof PlayerEntity player)) {
			return;
		}
		RibStance.Stow stow = RibStance.stow(player, animationProgress - player.age);
		if (stow == null || !stow.returning()) {
			return;
		}
		ModelPart arm = stow.freeArm() == Arm.LEFT ? leftArm : rightArm;
		arm.pitch += stow.armPitch();
		arm.roll += stow.armRoll();
	}
}
