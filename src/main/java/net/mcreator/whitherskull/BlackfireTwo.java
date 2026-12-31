package net.mcreator.whitherskull;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Estado do Blackfire 2, efeitos visuais e habilidades próprias. */
@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class BlackfireTwo {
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

	private BlackfireTwo() {
	}

	@SubscribeEvent
	public static void registerAttachment(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ATTACHMENT_ID, () -> ACTIVE_SINCE);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FLIGHT_READY_ATTACHMENT_ID, () -> FLIGHT_READY);
	}

	public static void tick(ServerPlayer player) {
		if (!KiFire.isVisible(player)) {
			player.removeData(ACTIVE_SINCE);
			player.removeData(FLIGHT_READY);
		}
	}

	public static boolean isActive(Player player) {
		Long startedAt = player.getExistingDataOrNull(ACTIVE_SINCE);
		return KiFire.isVisible(player) && startedAt != null;
	}

	public static void downgradeToBlackfireOne(ServerPlayer player) {
		player.removeData(ACTIVE_SINCE);
		player.removeData(FLIGHT_READY);
	}

	public static void activate(ServerPlayer player) {
		if (!KiFire.isVisible(player) || isActive(player))
			return;
		player.setData(ACTIVE_SINCE, player.level().getGameTime());
		player.removeData(FLIGHT_READY);
		player.level().playSound(null, player, BlackCandleModSounds.POWERUP_2_SFX, SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	public static void markFlightReadyAfterRiptide(Player player) {
		if (isActive(player) && !player.isFallFlying())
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

	public static void clearFlightReady(Player player) {
		player.removeData(FLIGHT_READY);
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

}
