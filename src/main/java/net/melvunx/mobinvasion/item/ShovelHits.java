package net.melvunx.mobinvasion.item;

import net.melvunx.mobinvasion.config.Balance;
import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.effect.Stun;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Étourdissement des <b>pelles vanilla</b> au corps à corps, côté serveur : la chance dépend du matériau (bois très
 * rare, or plus fréquent que son rang car lourd) ; la Pelle du déterré garde sa Sape. La particule « coup bonus »
 * est gérée par {@link BonusHits}, pour toutes les sources de dégâts.
 *
 * <p>On écoute {@code ServerLivingEntityEvents.AFTER_DAMAGE} (API Fabric) : il tombe après le calcul des
 * dégâts, donc l'état de la cible est encore celui d'avant le coup. Sur NeoForge, l'équivalent est
 * {@code LivingDamageEvent.Post}.
 */
public final class ShovelHits {
	private ShovelHits() {
	}

	public static void onDamage(LivingEntity target, DamageSource source, float baseDamage, float damage, boolean blocked) {
		// Seulement un joueur qui frappe lui-même : ni flèche, ni coup de zone d'une autre arme
		if (blocked || damage <= 0 || !(source.getAttacker() instanceof ServerPlayerEntity player)
				|| source.getSource() != player) {
			return;
		}
		ItemStack stack = player.getMainHandStack();
		if (!(stack.getItem() instanceof ShovelItem shovel)) {
			return;
		}
		// La Pelle du déterré n'étourdit pas : sa Sape ralentit déjà
		if (!(stack.getItem() instanceof RisenShovelItem)) {
			stun(player, target, shovel);
		}
	}

	private static void stun(ServerPlayerEntity player, LivingEntity target, ShovelItem shovel) {
		ModConfig config = ModConfig.get();
		ToolMaterial material = shovel.getMaterial();
		double chance = chance(config, material);
		double seconds = seconds(config, material);
		if (target instanceof PlayerEntity) {
			seconds *= Balance.SHOVEL_STUN_PLAYER_FACTOR;
		}
		Stun.tryApplySeconds(target, chance, seconds, player);
	}

	/** Chance d'étourdir selon le matériau ; un matériau d'un autre mod compte comme du fer. */
	static double chance(ModConfig config, ToolMaterial material) {
		if (material == ToolMaterials.WOOD) {
			return Balance.SHOVEL_STUN_CHANCE_WOOD;
		} else if (material == ToolMaterials.STONE) {
			return Balance.SHOVEL_STUN_CHANCE_STONE;
		} else if (material == ToolMaterials.GOLD) {
			return Balance.SHOVEL_STUN_CHANCE_GOLD;
		} else if (material == ToolMaterials.DIAMOND) {
			return Balance.SHOVEL_STUN_CHANCE_DIAMOND;
		} else if (material == ToolMaterials.NETHERITE) {
			return Balance.SHOVEL_STUN_CHANCE_NETHERITE;
		}
		return Balance.SHOVEL_STUN_CHANCE_IRON;
	}

	static double seconds(ModConfig config, ToolMaterial material) {
		if (material == ToolMaterials.WOOD) {
			return Balance.SHOVEL_STUN_SECONDS_WOOD;
		} else if (material == ToolMaterials.STONE) {
			return Balance.SHOVEL_STUN_SECONDS_STONE;
		} else if (material == ToolMaterials.GOLD) {
			return Balance.SHOVEL_STUN_SECONDS_GOLD;
		} else if (material == ToolMaterials.DIAMOND) {
			return Balance.SHOVEL_STUN_SECONDS_DIAMOND;
		} else if (material == ToolMaterials.NETHERITE) {
			return Balance.SHOVEL_STUN_SECONDS_NETHERITE;
		}
		return Balance.SHOVEL_STUN_SECONDS_IRON;
	}
}
