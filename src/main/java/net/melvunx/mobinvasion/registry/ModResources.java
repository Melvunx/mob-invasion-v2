package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.portal.PortalTypes;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

/** Branche les lecteurs de données du mod sur le rechargement des ressources (Fabric). */
public final class ModResources {
	private ModResources() {
	}

	public static void register() {
		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new FabricPortalTypes());
	}

	/** Fabric demande un identifiant en plus du lecteur vanilla. */
	private static final class FabricPortalTypes extends PortalTypes implements IdentifiableResourceReloadListener {
		@Override
		public Identifier getFabricId() {
			return MobInvasion.id("portal_types");
		}

		@Override
		public void reload(ResourceManager manager) {
			super.reload(manager);
		}
	}
}
