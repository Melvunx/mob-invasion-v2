package net.melvunx.mobinvasion.registry;

import com.mojang.serialization.Codec;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.item.compass.CompassMode;
import net.melvunx.mobinvasion.travel.BoundMark;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registry;
import net.minecraft.util.dynamic.Codecs;

import java.util.List;

/** Données stockées dans les objets (« data components », depuis la 1.20.5). */
public final class ModComponents {
	public static final ComponentType<CompassMode> COMPASS_MODE = Registry.register(Registries.DATA_COMPONENT_TYPE,
			MobInvasion.id("compass_mode"),
			ComponentType.<CompassMode>builder().codec(CompassMode.CODEC).packetCodec(CompassMode.PACKET_CODEC).build());

	/** Lieu enregistré du rappel lié. */
	public static final ComponentType<BoundMark> BOUND_MARK = Registry.register(Registries.DATA_COMPONENT_TYPE,
			MobInvasion.id("bound_mark"),
			ComponentType.<BoundMark>builder().codec(BoundMark.CODEC).packetCodec(BoundMark.PACKET_CODEC).build());

	/** Fragments de portail stockés dans le rappel lié : un par ouverture. */
	public static final ComponentType<Integer> BOUND_FUEL = Registry.register(Registries.DATA_COMPONENT_TYPE,
			MobInvasion.id("bound_fuel"),
			ComponentType.<Integer>builder().codec(Codecs.NONNEGATIVE_INT).packetCodec(PacketCodecs.VAR_INT).build());

	/** Heure du monde jusqu'à laquelle les portails du rappel lié sont ouverts : le client en tire l'animation « active ». */
	public static final ComponentType<Long> BOUND_OPEN_UNTIL = Registry.register(Registries.DATA_COMPONENT_TYPE,
			MobInvasion.id("bound_open_until"),
			ComponentType.<Long>builder().codec(Codec.LONG).packetCodec(PacketCodecs.VAR_LONG).build());

	/** Tambour du Lance-côtes : le type de chaque munition chargée, dans l'ordre de tir (voir RibAmmoItem.Kind). */
	public static final ComponentType<List<Integer>> RIB_DRUM = Registry.register(Registries.DATA_COMPONENT_TYPE,
			MobInvasion.id("rib_drum"),
			ComponentType.<List<Integer>>builder().codec(Codec.INT.listOf())
					.packetCodec(PacketCodecs.VAR_INT.collect(PacketCodecs.toList())).build());

	/** Munition choisie à la roue : le type que la prochaine recharge cherchera d'abord. */
	public static final ComponentType<Integer> RIB_CHOICE = Registry.register(Registries.DATA_COMPONENT_TYPE,
			MobInvasion.id("rib_choice"),
			ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build());

	private ModComponents() {
	}

	public static void register() {
	}
}
