package net.melvunx.mobinvasion.mixin.client;

import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Accès aux champs privés des recharges. Les valeurs sont d'une classe interne invisible, d'où {@code Object}. */
@Mixin(ItemCooldownManager.class)
public interface ItemCooldownManagerAccessor {
	@Accessor("entries")
	Map<Item, Object> mobinvasion$getEntries();

	@Accessor("tick")
	int mobinvasion$getTick();

	@Accessor("tick")
	void mobinvasion$setTick(int tick);
}
