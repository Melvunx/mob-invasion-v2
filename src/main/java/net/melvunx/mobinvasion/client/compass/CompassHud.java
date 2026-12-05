package net.melvunx.mobinvasion.client.compass;

import com.mojang.blaze3d.systems.RenderSystem;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.compass.CompassMode;
import net.melvunx.mobinvasion.item.compass.CompassTarget;
import net.melvunx.mobinvasion.item.compass.DimensionalCompassItem;
import net.melvunx.mobinvasion.portal.CompassIcon;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.Optional;
import java.util.UUID;

/** Cartouche affichée à droite de la barre d'objets tant que la boussole est en main. */
class CompassHud {
	private static final int WIDTH = 24;
	private static final int HEIGHT = 16;
	/** Depuis le centre de l'écran : après la barre, la main secondaire et l'indicateur d'attaque. */
	private static final int OFFSET_X = 124;
	private static final int BOTTOM = 20;
	private static final int HEAD_X = 3;
	private static final int HEAD_Y = 4;
	// Face d'une tête dans une texture de mob
	private static final int HEAD_SIZE = 8;
	private static final int HEAD_U = 8;
	private static final int HEAD_V = 8;
	private static final int SKIN_WIDTH = 64;

	void render(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		PlayerEntity player = client.player;
		if (player == null || client.options.hudHidden || player.isSpectator()) {
			return;
		}
		ItemStack stack = player.getMainHandStack().isOf(ModItems.DIMENSIONAL_COMPASS)
				? player.getMainHandStack() : player.getOffHandStack();
		if (!stack.isOf(ModItems.DIMENSIONAL_COMPASS)) {
			return;
		}
		CompassMode mode = DimensionalCompassItem.mode(stack);
		Optional<CompassTarget> target = CompassClient.target(mode);
		int x = context.getScaledWindowWidth() / 2 + OFFSET_X;
		int y = context.getScaledWindowHeight() - BOTTOM;

		RenderSystem.enableBlend();
		background(context, background(mode, target.orElse(null)), x, y);
		target.ifPresent(found -> {
			if (found.kind() == CompassTarget.Kind.INVASION) {
				mobHead(context, found.icon(), x + HEAD_X, y + HEAD_Y);
			} else if (found.kind() == CompassTarget.Kind.RITUAL) {
				found.activator().ifPresent(id -> PlayerSkinDrawer.draw(context, skin(client, id), x + HEAD_X, y + HEAD_Y, HEAD_SIZE));
			}
		});
		RenderSystem.disableBlend();
	}

	private static String background(CompassMode mode, CompassTarget target) {
		if (target == null) {
			return mode == CompassMode.TWIN ? "compass_twin_off" : "compass_invasion_off";
		}
		return switch (target.kind()) {
			case TWIN -> "compass_twin";
			case RITUAL -> "compass_ritual";
			case INVASION -> {
				if (isMixed(target.icon())) {
					yield "compass_invasion_mixed";
				}
				yield target.icon().dark() ? "compass_invasion_dark_head" : "compass_invasion";
			}
		};
	}

	private static boolean isMixed(CompassIcon icon) {
		return icon.mixed() || icon.head().isEmpty();
	}

	private static void background(DrawContext context, String name, int x, int y) {
		context.drawTexture(MobInvasion.id("textures/gui/" + name + ".png"), x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
	}

	private static void mobHead(DrawContext context, CompassIcon icon, int x, int y) {
		if (isMixed(icon)) {
			return;
		}
		icon.head().ifPresent(texture -> face(context, texture, icon.textureHeight(), x, y));
		icon.overlay().ifPresent(texture -> face(context, texture, icon.textureHeight(), x, y));
	}

	private static void face(DrawContext context, Identifier texture, int textureHeight, int x, int y) {
		context.drawTexture(texture, x, y, HEAD_U, HEAD_V, HEAD_SIZE, HEAD_SIZE, SKIN_WIDTH, textureHeight);
	}

	/** Skin du joueur invocateur s'il est connecté, sinon le skin par défaut associé à son identifiant. */
	private static SkinTextures skin(MinecraftClient client, UUID player) {
		ClientPlayNetworkHandler network = client.getNetworkHandler();
		PlayerListEntry entry = network != null ? network.getPlayerListEntry(player) : null;
		return entry != null ? entry.getSkinTextures() : DefaultSkinHelper.getSkinTextures(player);
	}
}
