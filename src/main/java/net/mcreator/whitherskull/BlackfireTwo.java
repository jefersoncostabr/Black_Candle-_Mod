package net.mcreator.whitherskull;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Estado do Blackfire 2, efeitos visuais e habilidades próprias. */
@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class BlackfireTwo {
	private static final int HOLD_TICKS = 40;
	private static final int VISUAL_DELAY_TICKS = 10;
	private static final int VISUAL_ANIMATION_TICKS = 16;
	private static final int VISUAL_PAUSE_TICKS = 9;
	private static final int VISUAL_CYCLE_TICKS = VISUAL_DELAY_TICKS + VISUAL_ANIMATION_TICKS + VISUAL_PAUSE_TICKS;
	private static final Identifier ATTACHMENT_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_two_started_at");
	private static final Identifier FLIGHT_READY_ATTACHMENT_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_two_flight_ready");
	private static final AttachmentType<Long> ACTIVE_SINCE = AttachmentType.builder(() -> 0L)
			.sync(ByteBufCodecs.VAR_LONG).build();
	private static final AttachmentType<Boolean> FLIGHT_READY = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final Map<ServerPlayer, Gesture> GESTURES = new IdentityHashMap<>();

	private BlackfireTwo() {
	}

	@SubscribeEvent
	public static void registerAttachment(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ATTACHMENT_ID, () -> ACTIVE_SINCE);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FLIGHT_READY_ATTACHMENT_ID, () -> FLIGHT_READY);
	}

	@SubscribeEvent
	public static void registerPayload(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(AttackInput.TYPE, AttackInput.STREAM_CODEC, (payload, context) -> {
			if (context.player() instanceof ServerPlayer player) {
				if (!payload.held())
					GESTURES.remove(player);
				else
					GESTURES.computeIfAbsent(player, ignored -> new Gesture());
			}
		});
	}

	public static void tick(ServerPlayer player) {
		if (!KiFire.isVisible(player)) {
			player.removeData(ACTIVE_SINCE);
			player.removeData(FLIGHT_READY);
			return;
		}
		Gesture gesture = GESTURES.get(player);
		if (gesture == null || gesture.triggered)
			return;
		if (!player.isAlive() || player.isSpectator() || !KiFire.isVisible(player)
				|| player.getMainHandItem().isEmpty()) {
			gesture.holdTicks = 0;
			return;
		}
		if (++gesture.holdTicks >= HOLD_TICKS) {
			gesture.triggered = true;
			player.setData(ACTIVE_SINCE, player.level().getGameTime());
		}
	}

	public static boolean reservesAttack(Player player) {
		return player instanceof ServerPlayer serverPlayer && GESTURES.containsKey(serverPlayer)
				&& !player.getMainHandItem().isEmpty();
	}

	public static boolean isActive(Player player) {
		Long startedAt = player.getExistingDataOrNull(ACTIVE_SINCE);
		return KiFire.isVisible(player) && startedAt != null;
	}

	public static void downgradeToBlackfireOne(ServerPlayer player) {
		player.removeData(ACTIVE_SINCE);
		player.removeData(FLIGHT_READY);
		GESTURES.remove(player);
	}

	public static void markFlightReadyAfterRiptide(Player player) {
		if (isActive(player))
			player.setData(FLIGHT_READY, true);
	}

	public static boolean isFlightReady(Player player) {
		return isActive(player) && Boolean.TRUE.equals(player.getExistingDataOrNull(FLIGHT_READY));
	}

	public static boolean consumeFlightReady(Player player) {
		if (!isFlightReady(player))
			return false;
		player.removeData(FLIGHT_READY);
		return true;
	}

	public static int visualFrame(Player player, float partialTick, float frameDurationMs) {
		Long startedAt = player.getExistingDataOrNull(ACTIVE_SINCE);
		if (!isActive(player) || startedAt == null)
			return 0;
		float cycleTick = (player.level().getGameTime() - startedAt + partialTick) % VISUAL_CYCLE_TICKS;
		float animationTick = cycleTick - VISUAL_DELAY_TICKS;
		return (int) (animationTick * 50.0F / frameDurationMs % 2.0F);
	}

	public static float visualProgress(Player player, float partialTick, int animationDurationTicks) {
		Long startedAt = player.getExistingDataOrNull(ACTIVE_SINCE);
		if (!isActive(player) || startedAt == null)
			return -1.0F;
		float cycleTick = (player.level().getGameTime() - startedAt + partialTick) % VISUAL_CYCLE_TICKS;
		float animationTick = cycleTick - VISUAL_DELAY_TICKS;
		if (animationTick < 0.0F || animationTick >= animationDurationTicks)
			return -1.0F;
		return animationTick / animationDurationTicks;
	}

	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player)
			GESTURES.remove(player);
	}

	public record AttackInput(boolean held) implements CustomPacketPayload {
		public static final Type<AttackInput> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_two_attack_input"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, AttackInput> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(AttackInput::new, AttackInput::held);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private static final class Gesture {
		private int holdTicks;
		private boolean triggered;
	}
}
