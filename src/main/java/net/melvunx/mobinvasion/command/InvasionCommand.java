package net.melvunx.mobinvasion.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.melvunx.mobinvasion.portal.CloseReason;
import net.melvunx.mobinvasion.portal.NightCycle;
import net.melvunx.mobinvasion.portal.PortalAction;
import net.melvunx.mobinvasion.portal.PortalEntity;
import net.melvunx.mobinvasion.portal.PortalOrigin;
import net.melvunx.mobinvasion.portal.PortalType;
import net.melvunx.mobinvasion.portal.PortalTypes;
import net.melvunx.mobinvasion.portal.spawn.NaturalPortalSpawner;
import net.melvunx.mobinvasion.portal.spawn.PortalPlacement;
import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Difficulty;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** {@code /invasion start <type> [easy|normal|hard] | natural | anim <action> | stop | list} (opérateurs uniquement). */
public final class InvasionCommand {
	private static final int PERMISSION_LEVEL = 2;
	private static final int[] SPAWN_DISTANCES = {6, 5, 7, 8};
	private static final int[] HEIGHT_OFFSETS = {0, -1, 1, -2, 2, -3, 3};
	private static final String PREFIX = "message.mob-invasion.invasion.";

	private static final DynamicCommandExceptionType UNKNOWN_TYPE =
			new DynamicCommandExceptionType(type -> Text.translatable(PREFIX + "unknown_type", type));
	private static final SimpleCommandExceptionType NOT_NIGHT =
			new SimpleCommandExceptionType(Text.translatable(PREFIX + "not_night"));
	private static final SimpleCommandExceptionType NO_SPACE =
			new SimpleCommandExceptionType(Text.translatable(PREFIX + "no_space"));

	private static final SimpleCommandExceptionType PEACEFUL =
			new SimpleCommandExceptionType(Text.translatable(PREFIX + "peaceful"));

	private InvasionCommand() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		LiteralArgumentBuilder<ServerCommandSource> anim = literal("anim");
		for (PortalAction action : PortalAction.values()) {
			if (action.isTriggered()) {
				anim.then(literal(action.asString()).executes(context -> playAction(context, action)));
			}
		}

		var type = argument("type", IdentifierArgumentType.identifier())
				.suggests((context, builder) -> CommandSource.suggestIdentifiers(PortalTypes.ids(), builder))
				.executes(context -> start(context, context.getSource().getWorld().getDifficulty()));
		for (Difficulty difficulty : PortalType.WAVE_DIFFICULTIES) {
			type.then(literal(difficulty.getName()).executes(context -> start(context, difficulty)));
		}

		dispatcher.register(literal("invasion")
				.requires(source -> source.hasPermissionLevel(PERMISSION_LEVEL))
				.then(literal("start").then(type))
				.then(literal("natural").executes(InvasionCommand::natural))
				.then(anim)
				.then(literal("boss").executes(InvasionCommand::boss))
				.then(literal("stop").executes(InvasionCommand::stop))
				.then(literal("list").executes(InvasionCommand::list)));
	}

	private static int start(CommandContext<ServerCommandSource> context, Difficulty difficulty)
			throws CommandSyntaxException {
		ServerCommandSource source = context.getSource();
		ServerWorld world = source.getWorld();
		Identifier type = IdentifierArgumentType.getIdentifier(context, "type");
		PortalType portalType = PortalTypes.get(type).orElseThrow(() -> UNKNOWN_TYPE.create(type.toString()));
		requireNight(world);
		if (world.getDifficulty() == Difficulty.PEACEFUL) {
			throw PEACEFUL.create();
		}

		PortalPlacement.Spot spot = findSpotAhead(source, portalType).orElseThrow(NO_SPACE::create);
		BlockPos pos = spot.pos();
		PortalEntity.spawn(world, ModEntities.PORTAL, type, PortalOrigin.NATURAL,
				pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, spot.yaw(), difficulty);
		sendOpened(source, type, pos);
		return 1;
	}

	/** Cherche un sol plat quelques blocs devant celui qui lance la commande ; le portail lui fera face. */
	private static Optional<PortalPlacement.Spot> findSpotAhead(ServerCommandSource source, PortalType type) {
		Direction look = Direction.fromRotation(source.getRotation().y);
		Direction facing = look.getOpposite();
		BlockPos origin = BlockPos.ofFloored(source.getPosition());
		for (int distance : SPAWN_DISTANCES) {
			for (int dy : HEIGHT_OFFSETS) {
				BlockPos pos = origin.offset(look, distance).up(dy);
				if (PortalPlacement.canPlace(source.getWorld(), ModEntities.PORTAL, type, pos, facing)) {
					return Optional.of(new PortalPlacement.Spot(pos, facing));
				}
			}
		}
		return Optional.empty();
	}

	/** Ouvre tout de suite un portail comme le ferait la nuit (emplacement aléatoire autour du joueur). */
	private static int natural(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		ServerCommandSource source = context.getSource();
		requireNight(source.getWorld());
		PortalEntity portal = NaturalPortalSpawner
				.openNear(source.getWorld(), ModEntities.PORTAL, source.getPlayerOrThrow())
				.orElseThrow(NO_SPACE::create);
		sendOpened(source, portal.getPortalType(), portal.getBlockPos());
		return 1;
	}

	private static int playAction(CommandContext<ServerCommandSource> context, PortalAction action) {
		int count = 0;
		for (PortalEntity portal : loadedPortals(context.getSource())) {
			if (portal.playAction(action).isPresent()) {
				count++;
			}
		}
		int played = count;
		context.getSource().sendFeedback(() -> Text.translatable(PREFIX + "animated", action.asString(), played), true);
		return played;
	}

	/** Passe les portails chargés à leur phase de boss, pour tester sans enchaîner les vagues. */
	private static int boss(CommandContext<ServerCommandSource> context) {
		int count = 0;
		for (PortalEntity portal : loadedPortals(context.getSource())) {
			if (PortalTypes.get(portal.getPortalType()).map(portal.getWaveController()::forceBoss).orElse(false)) {
				count++;
			}
		}
		int forced = count;
		context.getSource().sendFeedback(() -> Text.translatable(PREFIX + "boss", forced), true);
		return forced;
	}

	private static int stop(CommandContext<ServerCommandSource> context) {
		List<PortalEntity> portals = loadedPortals(context.getSource()).stream()
				.filter(portal -> !portal.isClosing())
				.toList();
		portals.forEach(portal -> portal.beginClosing(CloseReason.COMMAND));
		context.getSource().sendFeedback(() -> Text.translatable(PREFIX + "stopped", portals.size()), true);
		return portals.size();
	}

	private static int list(CommandContext<ServerCommandSource> context) {
		ServerCommandSource source = context.getSource();
		List<PortalEntity> portals = loadedPortals(source);
		source.sendFeedback(() -> Text.translatable(PREFIX + "list", portals.size()), false);
		for (PortalEntity portal : portals) {
			BlockPos pos = portal.getBlockPos();
			source.sendFeedback(() -> Text.translatable(PREFIX + "list_entry",
					typeName(portal.getPortalType()), pos.getX(), pos.getY(), pos.getZ(),
					portal.getWorld().getRegistryKey().getValue().toString(),
					Text.translatable(portal.getPhase().translationKey())), false);
		}
		return portals.size();
	}

	private static void requireNight(ServerWorld world) throws CommandSyntaxException {
		if (!NightCycle.isNight(world)) {
			throw NOT_NIGHT.create();
		}
	}

	private static void sendOpened(ServerCommandSource source, Identifier type, BlockPos pos) {
		source.sendFeedback(() -> Text.translatable(PREFIX + "started", typeName(type), pos.getX(), pos.getY(), pos.getZ()), true);
	}

	/** Portails présents dans les chunks chargés, toutes dimensions confondues. */
	private static List<PortalEntity> loadedPortals(ServerCommandSource source) {
		List<PortalEntity> portals = new ArrayList<>();
		for (ServerWorld world : source.getServer().getWorlds()) {
			portals.addAll(world.getEntitiesByType(TypeFilter.instanceOf(PortalEntity.class), portal -> true));
		}
		return portals;
	}

	private static Text typeName(Identifier type) {
		return Text.translatable(type.toTranslationKey("portal_type"));
	}
}
