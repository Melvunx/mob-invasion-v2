package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.effect.Stun;
import net.melvunx.mobinvasion.item.BonusHits;
import net.melvunx.mobinvasion.item.SlashTrails;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.melvunx.mobinvasion.item.DivingVision;
import net.melvunx.mobinvasion.item.DrillEquip;
import net.melvunx.mobinvasion.item.DrillExcavation;
import net.melvunx.mobinvasion.item.DrillWork;
import net.melvunx.mobinvasion.item.TwoHandedItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.melvunx.mobinvasion.loot.ChestLoot;
import net.melvunx.mobinvasion.loot.PortalShardDrops;
import net.melvunx.mobinvasion.portal.spawn.NaturalPortalSpawner;
import net.melvunx.mobinvasion.portal.wave.PortalMobUpkeep;
import net.minecraft.world.World;

/** Branche la logique du mod sur les événements Fabric. */
public final class ModEvents {
	/** Recharge d'attaque à partir de laquelle un coup compte comme chargé (seuil vanilla du balayage). */
	private static final float CHARGED_ATTACK = 0.9F;

	private ModEvents() {
	}

	public static void register() {
		refuseWhileStunned();
		trailChargedAttacks();
		PortalMobUpkeep mobUpkeep = new PortalMobUpkeep();
		ServerTickEvents.END_WORLD_TICK.register(mobUpkeep::tick);
		// La particule d'abord : elle lit l'état de la cible avant qu'un étourdissement ne soit tiré
		ServerLivingEntityEvents.AFTER_DAMAGE.register(net.melvunx.mobinvasion.item.BonusHits::onDamage);
		ServerLivingEntityEvents.AFTER_DAMAGE.register(net.melvunx.mobinvasion.item.ShovelHits::onDamage);
		ServerLivingEntityEvents.AFTER_DEATH.register(net.melvunx.mobinvasion.item.BonusHits::onDeath);
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> PortalShardDrops.onDeath(entity));
		LootTableEvents.MODIFY.register((key, table, source, registries) -> {
			// On ne touche pas aux tables remplacées par un datapack
			if (source.isBuiltin()) {
				ChestLoot.poolsFor(key).forEach(table::pool);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server ->
				server.getPlayerManager().getPlayerList().forEach(DivingVision::tick));

		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world.getRegistryKey() == World.OVERWORLD) {
				NaturalPortalSpawner.tick(world, ModEntities.PORTAL);
			}
		});

		blockOffHandWithTwoHandedItems();

		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
				DrillExcavation.afterBreak(serverWorld, serverPlayer, pos, state);
			}
		});

		// Foreuse pas encore dégainée : le minage ne commence pas (client et serveur)
		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> DrillEquip.isDrawing(player)
				? ActionResult.FAIL
				: ActionResult.PASS);

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> DrillWork.replacesAttack(player, entity)
				? ActionResult.FAIL
				: ActionResult.PASS);
	}

	/**
	 * Objets à deux mains : la main secondaire ne peut plus rien utiliser (bloc, entité, objet). Le totem reste
	 * actif, puisqu'il n'est pas « utilisé » : le jeu le cherche dans les deux mains à la mort.
	 */
	private static void blockOffHandWithTwoHandedItems() {
		UseItemCallback.EVENT.register((player, world, hand) -> isOffHandBusy(player, hand)
				? TypedActionResult.fail(player.getStackInHand(hand))
				: TypedActionResult.pass(ItemStack.EMPTY));
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> isOffHandBusy(player, hand)
				? ActionResult.FAIL
				: ActionResult.PASS);
		UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> isOffHandBusy(player, hand)
				? ActionResult.FAIL
				: ActionResult.PASS);
	}

	private static boolean isOffHandBusy(PlayerEntity player, Hand hand) {
		return hand == Hand.OFF_HAND && TwoHandedItem.isHeldBy(player);
	}

	/** Traînée de coup d'un joueur : seulement pour une attaque chargée à fond. */
	private static void trailChargedAttacks() {
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (!world.isClient && !player.isSpectator()) {
				// D'abord : la traînée et la particule de coup bonus lisent ce critique
				BonusHits.beginAttack(player, entity);
				if (player.getAttackCooldownProgress(0.5F) > CHARGED_ATTACK) {
					SlashTrails.hit(player, entity);
				}
			}
			return ActionResult.PASS;
		});
	}

	/** Le client étourdi relâche déjà ses touches ; le serveur refuse aussi, pour ne pas lui faire confiance. */
	private static void refuseWhileStunned() {
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
				Stun.isStunned(player) ? ActionResult.FAIL : ActionResult.PASS);
		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) ->
				Stun.isStunned(player) ? ActionResult.FAIL : ActionResult.PASS);
		UseBlockCallback.EVENT.register((player, world, hand, hit) ->
				Stun.isStunned(player) ? ActionResult.FAIL : ActionResult.PASS);
		UseEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
				Stun.isStunned(player) ? ActionResult.FAIL : ActionResult.PASS);
		UseItemCallback.EVENT.register((player, world, hand) -> Stun.isStunned(player)
				? TypedActionResult.fail(player.getStackInHand(hand))
				: TypedActionResult.pass(player.getStackInHand(hand)));
	}
}
