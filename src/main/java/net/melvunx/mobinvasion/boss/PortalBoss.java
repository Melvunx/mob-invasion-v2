package net.melvunx.mobinvasion.boss;

import net.melvunx.mobinvasion.portal.PortalEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/** Un mob qui sait terminer l'invasion d'un portail : récompense, libération du joueur, disparition à l'aube. */
public interface PortalBoss {
	/** @param rewardTable table du coffre de récompense d'un rituel, ou nul */
	void bind(PortalEntity portal, @Nullable Identifier rewardTable);
}
