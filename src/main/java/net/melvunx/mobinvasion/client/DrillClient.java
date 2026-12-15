package net.melvunx.mobinvasion.client;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.melvunx.mobinvasion.client.render.PortableDrillRenderer;
import net.melvunx.mobinvasion.item.DrillEquip;
import net.melvunx.mobinvasion.item.DrillWork;
import net.melvunx.mobinvasion.item.PortableDrillItem;
import net.melvunx.mobinvasion.network.DrillInputPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

/**
 * Prévient le serveur quand la foreuse du joueur local se met en marche, et sait quelles foreuses tournent pour
 * les animer.
 */
final class DrillClient {
	/** Vanilla fait une courte pause entre deux blocs : sans ce délai, l'animation hoqueterait. */
	private static final int GRACE_TICKS = 7;

	/** Identifiant de la foreuse → ticks d'animation restants. */
	private static final Long2IntMap MINING = new Long2IntOpenHashMap();

	/** Dernier état de la touche envoyé au serveur : on n'envoie que les changements. */
	private static boolean sentPressing;

	private DrillClient() {
	}

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(DrillClient::tick);
		DrillBlockShake.register();
		PortableDrillItem.setClientHooks(MINING::containsKey, (item, consumer) -> consumer.accept(new GeoRenderProvider() {
			private PortableDrillRenderer renderer;

			@Override
			public BuiltinModelItemRenderer getGeoItemRenderer() {
				if (renderer == null) {
					renderer = new PortableDrillRenderer();
				}
				return renderer;
			}
		}));
	}

	static boolean isAnimating(ItemStack drill) {
		return MINING.containsKey(GeoItem.getId(drill));
	}

	private static void tick(MinecraftClient client) {
		if (client.world == null) {
			MINING.clear();
			sentPressing = false;
			DrillEquip.clearClient();
			return;
		}
		var entries = MINING.long2IntEntrySet().iterator();
		while (entries.hasNext()) {
			var entry = entries.next();
			if (entry.getIntValue() <= 1) {
				entries.remove();
			} else {
				entry.setValue(entry.getIntValue() - 1);
			}
		}
		client.world.getPlayers().forEach(DrillEquip::tick);
		boolean pressing = isPressing(client);
		if (pressing != sentPressing && ClientPlayNetworking.canSend(DrillInputPayload.ID)) {
			ClientPlayNetworking.send(new DrillInputPayload(pressing));
			sentPressing = pressing;
		}
		for (PlayerEntity player : client.world.getPlayers()) {
			ItemStack stack = player.getMainHandStack();
			if (stack.getItem() instanceof PortableDrillItem && (player == client.player && pressing || isWorking(player))) {
				MINING.put(GeoItem.getId(stack), GRACE_TICKS);
			}
		}
	}

	private static boolean isPressing(MinecraftClient client) {
		return client.player != null && client.currentScreen == null && client.options.attackKey.isPressed()
				&& !client.player.isSpectator() && !client.player.isUsingItem()
				&& client.player.getMainHandStack().getItem() instanceof PortableDrillItem
				&& !DrillEquip.isDrawing(client.player);
	}

	/** Pour les autres joueurs : le serveur a posé le malus de vitesse de la foreuse, et le jeu nous le transmet. */
	private static boolean isWorking(PlayerEntity player) {
		EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		return speed != null && speed.hasModifier(DrillWork.SLOWDOWN_ID);
	}
}
