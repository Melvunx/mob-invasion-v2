package net.melvunx.mobinvasion.boss;

import net.melvunx.mobinvasion.portal.NightCycle;
import net.melvunx.mobinvasion.portal.PortalActivationState;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.PortalOrigin;
import net.melvunx.mobinvasion.registry.ModItems;
import net.melvunx.mobinvasion.reward.RewardChest;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Ce qu'un boss garde de son portail, qui se ferme dès sa sortie. Sauvegardé avec le boss. */
public record BossBond(UUID portal, @Nullable UUID activator, long day, BlockPos home, boolean ritual,
					   @Nullable Identifier rewardTable) {
	public static final String REWARD_KEY = "message.mob-invasion.boss.reward";
	public static final String VANISH_KEY = "message.mob-invasion.boss.vanished";

	private static final String NBT_PORTAL = "Portal";
	private static final String NBT_ACTIVATOR = "Activator";
	private static final String NBT_DAY = "Day";
	private static final String NBT_HOME = "Home";
	private static final String NBT_RITUAL = "Ritual";
	private static final String NBT_REWARD = "Reward";

	public static BossBond of(PortalEntity portal, @Nullable Identifier rewardTable) {
		boolean ritual = portal.getOrigin() == PortalOrigin.RITUAL;
		return new BossBond(portal.getUuid(), portal.getActivator(), NightCycle.dayNumber(portal.getWorld()),
				portal.getBlockPos(), ritual, rewardTable);
	}

	/** Vrai quand l'aube est passée depuis la sortie du boss. */
	public boolean isDawnPassed(World world) {
		return !world.getDimension().hasFixedTime()
				&& (!NightCycle.isNight(world) || NightCycle.dayNumber(world) != day);
	}

	/** Boss vaincu : coffre pour un rituel, balise garantie pour un portail naturel. */
	public void reward(ServerWorld world, LivingEntity boss) {
		if (!ritual) {
			boss.dropStack(new ItemStack(ModItems.DIMENSIONAL_BEACON));
		} else if (rewardTable != null) {
			RewardChest.place(world, home, RegistryKey.of(RegistryKeys.LOOT_TABLE, rewardTable));
			notifyActivator(world, Text.translatable(REWARD_KEY, home.getX(), home.getY(), home.getZ()).formatted(Formatting.GOLD));
		}
	}

	public void notifyActivator(ServerWorld world, Text message) {
		if (activator == null) {
			return;
		}
		ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(activator);
		if (player != null) {
			player.sendMessage(message, false);
		}
	}

	/** L'invasion est terminée : le joueur peut lancer un autre rituel. */
	public void release(ServerWorld world) {
		if (activator != null) {
			PortalActivationState.get(world.getServer()).release(activator, portal);
		}
	}

	public NbtCompound writeNbt() {
		NbtCompound nbt = new NbtCompound();
		nbt.putUuid(NBT_PORTAL, portal);
		if (activator != null) {
			nbt.putUuid(NBT_ACTIVATOR, activator);
		}
		nbt.putLong(NBT_DAY, day);
		nbt.putLong(NBT_HOME, home.asLong());
		nbt.putBoolean(NBT_RITUAL, ritual);
		if (rewardTable != null) {
			nbt.putString(NBT_REWARD, rewardTable.toString());
		}
		return nbt;
	}

	public static BossBond fromNbt(NbtCompound nbt) {
		return new BossBond(nbt.getUuid(NBT_PORTAL),
				nbt.containsUuid(NBT_ACTIVATOR) ? nbt.getUuid(NBT_ACTIVATOR) : null,
				nbt.getLong(NBT_DAY), BlockPos.fromLong(nbt.getLong(NBT_HOME)), nbt.getBoolean(NBT_RITUAL),
				nbt.contains(NBT_REWARD) ? Identifier.tryParse(nbt.getString(NBT_REWARD)) : null);
	}
}
