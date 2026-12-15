package net.melvunx.mobinvasion.item;

import net.minecraft.entity.LivingEntity;

/** Objet qui occupe les deux mains tant qu'il est en main principale : la main secondaire ne sert plus. */
public interface TwoHandedItem {
	static boolean isHeldBy(LivingEntity entity) {
		return entity.getMainHandStack().getItem() instanceof TwoHandedItem;
	}
}
