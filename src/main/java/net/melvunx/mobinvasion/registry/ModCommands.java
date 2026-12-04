package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.melvunx.mobinvasion.command.InvasionCommand;

/** Branche les commandes du mod sur l'événement Fabric. */
public final class ModCommands {
	private ModCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				InvasionCommand.register(dispatcher));
	}
}
