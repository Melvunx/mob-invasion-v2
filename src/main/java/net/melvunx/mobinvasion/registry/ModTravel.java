package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.melvunx.mobinvasion.item.DeathPortalItem;
import net.melvunx.mobinvasion.travel.DeathPoints;
import net.melvunx.mobinvasion.travel.Delayed;
import net.melvunx.mobinvasion.travel.NetherIgniterLaunch;
import net.melvunx.mobinvasion.travel.RecentDamage;
import net.melvunx.mobinvasion.travel.TeleportCheck;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.TypedActionResult;

/** Événements Fabric liés aux téléportations : mémoire des coups reçus et blocage sous instabilité. */
public final class ModTravel {
	private ModTravel() {
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (entity instanceof ServerPlayerEntity player && damageTaken > 0) {
				RecentDamage.record(player);
			}
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			if (!alive) {
				RecentDamage.forget(newPlayer);
			}
			DeathPoints.sync(newPlayer);
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayerEntity player) {
				DeathPoints.record(player);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			RecentDamage.clear();
			NetherIgniterLaunch.clear();
			Delayed.clear();
			DeathPortalItem.clear();
		});
		ServerTickEvents.END_SERVER_TICK.register(NetherIgniterLaunch::tick);
		ServerTickEvents.END_SERVER_TICK.register(Delayed::tick);

		// Téléportations vanilla : on refuse l'usage de l'objet, ce qui évite un mixin
		UseItemCallback.EVENT.register((player, world, hand) -> {
			ItemStack stack = player.getStackInHand(hand);
			boolean teleports = stack.isOf(Items.ENDER_PEARL) || stack.isOf(Items.CHORUS_FRUIT);
			if (!teleports || player.isSpectator() || !TeleportCheck.isUnstable(player)) {
				return TypedActionResult.pass(stack);
			}
			if (!world.isClient) {
				player.sendMessage(Text.translatable(TeleportCheck.Result.UNSTABLE.translationKey())
						.formatted(Formatting.RED), true);
			}
			return TypedActionResult.fail(stack);
		});
	}
}
