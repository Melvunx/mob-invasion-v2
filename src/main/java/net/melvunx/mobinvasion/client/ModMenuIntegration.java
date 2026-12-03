package net.melvunx.mobinvasion.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.melvunx.mobinvasion.client.screen.ModConfigScreen;

/** Point d'entrée « modmenu » : chargé uniquement si Mod Menu est installé. */
public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> new ModConfigScreen(parent, FabricLoader.getInstance().getConfigDir());
	}
}
