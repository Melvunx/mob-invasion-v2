package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.melvunx.mobinvasion.item.RibAmmoItem;
import net.melvunx.mobinvasion.item.RibLauncher;
import net.melvunx.mobinvasion.item.RibLauncherItem;
import net.melvunx.mobinvasion.network.RibSelectPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Locale;

/**
 * La roue de munitions : tant que la touche est tenue, la souris ne tourne plus la caméra mais pointe une des trois
 * munitions ; relâcher la choisit. Ce n'est pas un écran : le joueur continue de marcher et de sauter.
 *
 * <p>Fabric : {@code HudRenderCallback} ; sur NeoForge, ce serait {@code RegisterGuiLayersEvent}.
 */
public final class RibWheelClient {
	/** Distance du centre à chaque case, en pixels d'interface. */
	private static final int RADIUS = 46;
	private static final int HALF_SLOT = 14;
	/** Course de la souris : au-delà le curseur s'arrête, en deçà de la zone morte rien n'est pointé. */
	private static final double CURSOR_MAX = 90;
	private static final double DEAD_ZONE = 25;

	private static boolean open;
	private static double cursorX;
	private static double cursorY;

	private RibWheelClient() {
	}

	static void register() {
		HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
	}

	static void tick(MinecraftClient client, boolean held) {
		ClientPlayerEntity player = client.player;
		boolean usable = player != null && client.currentScreen == null && !player.isSpectator()
				&& !player.isUsingItem() && launcher(player) != null;
		if (!usable) {
			// Un écran ouvert ou l'arme rangée ferment la roue sans rien choisir
			open = false;
		} else if (held && !open) {
			open = true;
			cursorX = 0;
			cursorY = 0;
		} else if (!held && open) {
			open = false;
			RibAmmoItem.Kind kind = pointed();
			if (kind != null && RibLauncher.hasAmmo(player, kind)) {
				ClientPlayNetworking.send(new RibSelectPayload(kind.ordinal()));
			}
		}
	}

	public static boolean isOpen() {
		return open;
	}

	/** Le mouvement de la souris, détourné de la caméra par {@code MouseMixin}. */
	public static void move(double dx, double dy) {
		cursorX += dx;
		cursorY += dy;
		double length = Math.hypot(cursorX, cursorY);
		if (length > CURSOR_MAX) {
			cursorX *= CURSOR_MAX / length;
			cursorY *= CURSOR_MAX / length;
		}
	}

	/** La munition pointée : trois secteurs égaux, l'os en haut, puis dans le sens horaire ; null au centre. */
	private static RibAmmoItem.Kind pointed() {
		if (Math.hypot(cursorX, cursorY) < DEAD_ZONE) {
			return null;
		}
		double fromTop = Math.toDegrees(Math.atan2(cursorX, -cursorY));
		return RibAmmoItem.Kind.byOrdinal((int) Math.floor((fromTop + 60) / 120));
	}

	private static ItemStack launcher(ClientPlayerEntity player) {
		if (player.getMainHandStack().getItem() instanceof RibLauncherItem) {
			return player.getMainHandStack();
		}
		return player.getOffHandStack().getItem() instanceof RibLauncherItem ? player.getOffHandStack() : null;
	}

	private static void render(DrawContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!open || client.player == null || launcher(client.player) == null) {
			return;
		}
		List<Integer> drum = RibLauncherItem.drum(launcher(client.player));
		RibAmmoItem.Kind pointed = pointed();
		int centerX = context.getScaledWindowWidth() / 2;
		int centerY = context.getScaledWindowHeight() / 2;
		for (RibAmmoItem.Kind kind : RibAmmoItem.Kind.values()) {
			double angle = Math.toRadians(kind.ordinal() * 120);
			int x = centerX + (int) Math.round(Math.sin(angle) * RADIUS);
			int y = centerY - (int) Math.round(Math.cos(angle) * RADIUS);
			boolean available = RibLauncher.hasAmmo(client.player, kind);
			context.fill(x - HALF_SLOT, y - HALF_SLOT, x + HALF_SLOT, y + HALF_SLOT,
					kind == pointed && available ? 0xC0606060 : 0x90000000);
			// Liseré : blanc sur la case pointée, cyan sur la munition du tambour
			if (kind == pointed) {
				context.drawBorder(x - HALF_SLOT, y - HALF_SLOT, 2 * HALF_SLOT, 2 * HALF_SLOT, 0xFFFFFFFF);
			} else if (!drum.isEmpty() && drum.getFirst() == kind.ordinal()) {
				context.drawBorder(x - HALF_SLOT, y - HALF_SLOT, 2 * HALF_SLOT, 2 * HALF_SLOT, 0xFF40E0E0);
			}
			ItemStack icon = new ItemStack(RibLauncher.ammoItem(kind));
			context.drawItem(icon, x - 8, y - 8);
			String count = client.player.isCreative() ? "∞" : Integer.toString(count(client.player, kind));
			context.getMatrices().push();
			// Les objets sont dessinés en avant : le texte et le voile doivent passer devant eux
			context.getMatrices().translate(0, 0, 200);
			if (!available) {
				context.fill(x - HALF_SLOT, y - HALF_SLOT, x + HALF_SLOT, y + HALF_SLOT, 0xA0000000);
			}
			context.drawTextWithShadow(client.textRenderer, count,
					x + HALF_SLOT - 1 - client.textRenderer.getWidth(count), y + HALF_SLOT - 9,
					available ? 0xFFFFFFFF : 0xFFFF5555);
			context.getMatrices().pop();
		}
		if (pointed != null) {
			context.drawCenteredTextWithShadow(client.textRenderer,
					Text.translatable("item.mob-invasion.rib_launcher.ammo." + pointed.name().toLowerCase(Locale.ROOT)),
					centerX, centerY + RADIUS + HALF_SLOT + 6, 0xFFFFFFFF);
		}
		// Le curseur, ramené à l'échelle de la roue
		int x = centerX + (int) Math.round(cursorX * RADIUS / CURSOR_MAX);
		int y = centerY + (int) Math.round(cursorY * RADIUS / CURSOR_MAX);
		context.fill(x - 2, y - 2, x + 2, y + 2, 0xFFFFFFFF);
	}

	private static int count(ClientPlayerEntity player, RibAmmoItem.Kind kind) {
		PlayerInventory inventory = player.getInventory();
		int total = 0;
		for (int slot = 0; slot < inventory.size(); slot++) {
			if (inventory.getStack(slot).isOf(RibLauncher.ammoItem(kind))) {
				total += inventory.getStack(slot).getCount();
			}
		}
		return total;
	}
}
