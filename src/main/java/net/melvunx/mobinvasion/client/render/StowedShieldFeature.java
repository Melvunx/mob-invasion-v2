package net.melvunx.mobinvasion.client.render;

import net.melvunx.mobinvasion.client.RibStance;
import net.melvunx.mobinvasion.item.DoorShieldItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Le bouclier passé dans le dos le temps d'un geste du Lance-côtes, qui occupe les deux mains. */
public class StowedShieldFeature
		extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
	/** Inclinaison dans le dos, en degrés : le haut part du côté du bras libre. */
	private static final float TILT = 30;

	public StowedShieldFeature(
			FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light,
					   AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
					   float animationProgress, float headYaw, float headPitch) {
		RibStance.Stow stow = RibStance.stow(player, tickDelta);
		if (stow == null || player.isInvisible()) {
			return;
		}
		ItemStack stack = player.getStackInHand(stow.freeArm() == player.getMainArm() ? Hand.MAIN_HAND : Hand.OFF_HAND);
		float back = stow.onBack();
		float left = 1 - back;
		// Côté du bras libre (dans le modèle, la gauche du joueur est en +X)
		float side = stow.freeArm() == Arm.LEFT ? 1 : -1;
		boolean door = stack.getItem() instanceof DoorShieldItem;
		// Il contourne le flanc : sans cette bosse vers l'arrière, il traverserait le torse
		float bulge = MathHelper.sin((float) Math.PI * back) * 4;

		matrices.push();
		getContextModel().body.rotate(matrices);
		matrices.translate(side * left * 8 / 16.0F, MathHelper.lerp(back, 10, 7) / 16,
				(MathHelper.lerp(back, -1, door ? 4 : 2.5F) + bulge) / 16);
		// Avant les retournements ci-dessous : on tourne encore dans le repère du torse
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * TILT * back));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * left * 90));
		if (door) {
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
		} else {
			// Le bouclier vanilla est dessiné par son propre modèle, déjà retourné : autre rotation, autre centre
			matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180));
			matrices.translate(0.5F, 0.5F, 0.5F);
		}
		MinecraftClient.getInstance().getItemRenderer().renderItem(player, stack, ModelTransformationMode.NONE, false,
				matrices, vertices, player.getWorld(), light, OverlayTexture.DEFAULT_UV, player.getId());
		matrices.pop();
	}
}
