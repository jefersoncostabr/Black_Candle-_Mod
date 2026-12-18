package net.mcreator.whitherskull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.commands.Commands;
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
	private static final Set<UUID> ENABLED = new HashSet<>();

	private KiFireDebug() {
	}

	@SubscribeEvent
	public static void registerCommand(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("debug")
				.then(Commands.literal("fogo").executes(context -> {
					if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
						context.getSource().sendFailure(Component.literal(
								"Este comando precisa ser executado por um jogador."));
						return 0;
					}
					boolean enabled = !ENABLED.contains(player.getUUID());
					if (enabled)
						ENABLED.add(player.getUUID());
					else
						ENABLED.remove(player.getUUID());
					PacketDistributor.sendToPlayer(player, new Display(enabled));
					context.getSource().sendSuccess(() -> Component.literal(
							"Debug do fogo " + (enabled ? "ativado" : "desativado") + " na sua tela."), false);
					return 1;
				})));
	}

	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player)
			ENABLED.remove(player.getUUID());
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
}
