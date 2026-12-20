package net.mcreator.whitherskull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class KiFireDebug {
	private static final Set<UUID> PANEL_ENABLED = new HashSet<>();
	private static final Set<UUID> CONSOLE_ENABLED = new HashSet<>();

	private KiFireDebug() {
	}

	@SubscribeEvent
	public static void registerCommand(RegisterCommandsEvent event) {
		var blackfireCommand = Commands.literal("blackfire")
				.executes(KiFireDebug::toggleConsole)
				.then(Commands.literal("testar")
						.then(Commands.literal("carne").executes(KiFireDebug::testRottenFlesh))
						.then(Commands.literal("teleporte").executes(KiFireDebug::testEnderPearl)));
		event.getDispatcher().register(Commands.literal("debug")
				.then(Commands.literal("fogo").executes(KiFireDebug::togglePanel))
				.then(blackfireCommand));
	}

	private static int togglePanel(CommandContext<CommandSourceStack> context) {
		ServerPlayer player = getCommandPlayer(context.getSource());
		if (player == null)
			return 0;
		boolean enabled = toggle(PANEL_ENABLED, player);
		BlackCandleMod.LOGGER.info("[BlackfireDebug][{}] status panel {}",
				player.getScoreboardName(), enabled ? "enabled" : "disabled");
		PacketDistributor.sendToPlayer(player, new Display(enabled));
		context.getSource().sendSuccess(() -> Component.literal(
				"Painel Blackfire à direita " + (enabled ? "ativado" : "desativado") + "."), false);
		return 1;
	}

	private static int toggleConsole(CommandContext<CommandSourceStack> context) {
		ServerPlayer player = getCommandPlayer(context.getSource());
		if (player == null)
			return 0;
		boolean enabled = toggle(CONSOLE_ENABLED, player);
		BlackCandleMod.LOGGER.info("[BlackfireDebug][{}] on-screen console {}",
				player.getScoreboardName(), enabled ? "enabled" : "disabled");
		PacketDistributor.sendToPlayer(player, new ConsoleDisplay(enabled));
		context.getSource().sendSuccess(() -> Component.literal(
				"Console Blackfire à direita " + (enabled ? "ativado" : "desativado") + "."), false);
		return 1;
	}

	private static int testRottenFlesh(CommandContext<CommandSourceStack> context) {
		ServerPlayer player = getCommandPlayer(context.getSource());
		if (player == null)
			return 0;
		enableConsole(player);
		log(player, "Manual rotten flesh test requested");
		boolean success = KiFire.debugTestRottenFlesh(player);
		context.getSource().sendSuccess(() -> Component.literal(success
				? "Teste da carne podre concluído; 1 item foi consumido."
				: "Teste da carne podre falhou; veja o console Blackfire."), false);
		return success ? 1 : 0;
	}

	private static int testEnderPearl(CommandContext<CommandSourceStack> context) {
		ServerPlayer player = getCommandPlayer(context.getSource());
		if (player == null)
			return 0;
		enableConsole(player);
		log(player, "Manual ender pearl test requested");
		boolean attempted = KiFire.debugTestEnderPearl(player);
		context.getSource().sendSuccess(() -> Component.literal(attempted
				? "Ataque de teste enviado; consulte o console Blackfire para o resultado."
				: "Teste de teleporte não executado; veja o console Blackfire."), false);
		return attempted ? 1 : 0;
	}

	private static void enableConsole(ServerPlayer player) {
		CONSOLE_ENABLED.add(player.getUUID());
		PacketDistributor.sendToPlayer(player, new ConsoleDisplay(true));
	}

	public static void log(ServerPlayer player, String message) {
		UUID playerId = player.getUUID();
		if (!PANEL_ENABLED.contains(playerId) && !CONSOLE_ENABLED.contains(playerId))
			return;
		BlackCandleMod.LOGGER.info("[BlackfireDebug][{}] {}", player.getScoreboardName(), message);
		if (CONSOLE_ENABLED.contains(playerId))
			PacketDistributor.sendToPlayer(player, new ConsoleLine(message));
	}

	public static void error(ServerPlayer player, String message) {
		UUID playerId = player.getUUID();
		if (!PANEL_ENABLED.contains(playerId) && !CONSOLE_ENABLED.contains(playerId))
			return;
		BlackCandleMod.LOGGER.warn("[BlackfireDebug][{}][ERROR] {}", player.getScoreboardName(), message);
		if (CONSOLE_ENABLED.contains(playerId))
			PacketDistributor.sendToPlayer(player, new ConsoleErrorLine(message));
	}

	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			PANEL_ENABLED.remove(player.getUUID());
			CONSOLE_ENABLED.remove(player.getUUID());
		}
	}

	private static ServerPlayer getCommandPlayer(net.minecraft.commands.CommandSourceStack source) {
		if (source.getEntity() instanceof ServerPlayer player)
			return player;
		source.sendFailure(Component.literal("Este comando precisa ser executado por um jogador."));
		return null;
	}

	private static boolean toggle(Set<UUID> enabledPlayers, ServerPlayer player) {
		if (enabledPlayers.remove(player.getUUID()))
			return false;
		enabledPlayers.add(player.getUUID());
		return true;
	}

	public record Display(boolean enabled) implements CustomPacketPayload {
		public static final Type<Display> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "ki_fire_debug_display"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, Display> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(Display::new, Display::enabled);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record ConsoleDisplay(boolean enabled) implements CustomPacketPayload {
		public static final Type<ConsoleDisplay> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_console_display"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, ConsoleDisplay> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(ConsoleDisplay::new, ConsoleDisplay::enabled);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record ConsoleLine(String message) implements CustomPacketPayload {
		public static final Type<ConsoleLine> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_console_line"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, ConsoleLine> STREAM_CODEC =
				ByteBufCodecs.STRING_UTF8.map(ConsoleLine::new, ConsoleLine::message);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record ConsoleErrorLine(String message) implements CustomPacketPayload {
		public static final Type<ConsoleErrorLine> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_console_error"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, ConsoleErrorLine> STREAM_CODEC =
				ByteBufCodecs.STRING_UTF8.map(ConsoleErrorLine::new, ConsoleErrorLine::message);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
