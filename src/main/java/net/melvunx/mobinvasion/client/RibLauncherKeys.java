package net.melvunx.mobinvasion.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.melvunx.mobinvasion.item.RibLauncherItem;
import net.melvunx.mobinvasion.network.RibReloadPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Touches du Lance-côtes : recharge (R) et roue de munitions (V), réglables dans les contrôles. Le client ne fait que
 * transmettre l'appui : le serveur décide si la recharge est possible.
 *
 * <p>Fabric : {@code KeyBindingHelper} enregistre la touche dans l'écran des contrôles ; sur NeoForge, ce serait
 * l'événement {@code RegisterKeyMappingsEvent}.
 */
public final class RibLauncherKeys {
	private static final String CATEGORY = "key.categories.mob-invasion";
	private static KeyBinding reload;
	private static KeyBinding wheel;

	private RibLauncherKeys() {
	}

	public static void register() {
		reload = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.mob-invasion.rib_reload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
		wheel = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.mob-invasion.rib_wheel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));
		ClientTickEvents.END_CLIENT_TICK.register(RibLauncherKeys::tick);
	}

	private static void tick(MinecraftClient client) {
		RibWheelClient.tick(client, wheel.isPressed());
		// wasPressed() consomme les appuis : on le lit toujours, même si on ne peut pas envoyer
		while (reload.wasPressed()) {
			if (client.player != null && client.currentScreen == null
					&& (client.player.getMainHandStack().getItem() instanceof RibLauncherItem
					|| client.player.getOffHandStack().getItem() instanceof RibLauncherItem)) {
				ClientPlayNetworking.send(new RibReloadPayload());
			}
		}
	}
}
