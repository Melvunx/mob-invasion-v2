package net.melvunx.mobinvasion.client.render;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.RibAmmoItem;
import net.melvunx.mobinvasion.item.RibShardEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/**
 * L'éclat en vol : un modèle en 3D, pointe en avant, orienté d'après sa vitesse pour suivre la courbe de chute.
 * La ferraille tourne sur son axe.
 */
public class RibShardRenderer extends EntityRenderer<RibShardEntity> {
	/** Rotation de la ferraille, en degrés par tick. */
	private static final float SCRAP_SPIN = 40;
	/** Recul d'un projectile planté par rapport au point touché : la pointe reste enfoncée d'environ 3 pixels. */
	public static final float SUNK = 0.2F;
	public static final Identifier MARK = MobInvasion.id("item/rib_scrap_mark");

	public RibShardRenderer(EntityRendererFactory.Context context) {
		super(context);
	}

	/** Ces modèles ne sont ceux d'aucun objet : il faut demander au jeu de les charger. */
	public static void registerModels() {
		ModelLoadingPlugin.register(plugin -> {
			plugin.addModels(MARK);
			for (RibAmmoItem.Kind kind : RibAmmoItem.Kind.values()) {
				plugin.addModels(model(kind));
			}
		});
	}

	public static Identifier model(RibAmmoItem.Kind kind) {
		return MobInvasion.id("item/rib_projectile_" + kind.name().toLowerCase(Locale.ROOT));
	}

	@Override
	public void render(RibShardEntity shard, float yaw, float tickDelta, MatrixStack matrices,
			VertexConsumerProvider vertexConsumers, int light) {
		// Comme vanilla : pas de projectile plein écran à la sortie de l'arme
		if (shard.age < 2 && dispatcher.camera.getFocusedEntity().squaredDistanceTo(shard) < 12.25) {
			return;
		}
		RibAmmoItem.Kind kind = shard.getStack().getItem() instanceof RibAmmoItem ammo ? ammo.kind() : RibAmmoItem.Kind.BONE;
		boolean stuck = shard.isStuck();
		Vec3d direction = stuck ? shard.stuckDirection() : shard.getVelocity();
		float spin = !stuck && kind == RibAmmoItem.Kind.SCRAP ? (shard.age + tickDelta) * SCRAP_SPIN : 0;

		matrices.push();
		matrices.translate(0, shard.getHeight() / 2, 0);
		draw(matrices, vertexConsumers, light, model(kind), direction, spin,
				stuck ? SUNK - (float) RibShardEntity.STUCK_BACK : 0);
		matrices.pop();
		super.render(shard, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	/**
	 * @param direction où pointe le +z du modèle
	 * @param back      recul le long de cette direction, en blocs
	 */
	public static void draw(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, Identifier id,
			Vec3d direction, float spin, float back) {
		BakedModel model = MinecraftClient.getInstance().getBakedModelManager().getModel(id);
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float) MathHelper.atan2(direction.x, direction.z)));
		matrices.multiply(RotationAxis.POSITIVE_X.rotation((float) -MathHelper.atan2(direction.y, direction.horizontalLength())));
		if (spin != 0) {
			matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(spin));
		}
		// Le modèle va de 0 à 1 : on le recentre
		matrices.translate(-0.5, -0.5, -0.5 - back);
		MinecraftClient.getInstance().getBlockRenderManager().getModelRenderer().render(matrices.peek(),
				vertexConsumers.getBuffer(TexturedRenderLayers.getEntityCutout()), null, model, 1, 1, 1, light,
				OverlayTexture.DEFAULT_UV);
		matrices.pop();
	}

	@Override
	public Identifier getTexture(RibShardEntity shard) {
		return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
	}
}
