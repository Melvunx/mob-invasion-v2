package net.melvunx.mobinvasion.registry;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.compass.CompassMode;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Données stockées dans les objets (« data components », depuis la 1.20.5). */
public final class ModComponents {
	public static final ComponentType<CompassMode> COMPASS_MODE = Registry.register(Registries.DATA_COMPONENT_TYPE,
			MobInvasion.id("compass_mode"),
			ComponentType.<CompassMode>builder().codec(CompassMode.CODEC).packetCodec(CompassMode.PACKET_CODEC).build());

	private ModComponents() {
	}

	public static void register() {
	}
}
