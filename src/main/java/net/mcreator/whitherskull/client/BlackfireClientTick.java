package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.BlackfireTwo;
import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.KiFireConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class BlackfireClientTick {
	// Concentracao de Ki: segurar colocar bloco + ataque acumula o bonus gradualmente.
	private static final int BLACKFIRE_AURA_TOGGLE_HOLD_TICKS = 2 * 20;
	private static LocalPlayer lastPlayer;
	private static boolean useHeld;
	private static boolean blackfireTwoFlightStarted;
	private static boolean jumpHeld;
	private static boolean blackfireAuraChordHeld;
	private static int blackfireAuraHoldTicks;
	private static boolean blackfireAuraToggleSent;
	private static int levitationBoostTicks;
	private static int lastJumpTick = Integer.MIN_VALUE;

	private BlackfireClientTick() {
	}

	@SubscribeEvent
	public static void tick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player != lastPlayer) {
			if (blackfireAuraChordHeld && player != null)
				ClientPacketDistributor.sendToServer(new KiFire.BlackfireAuraHoldInput(false));
			lastPlayer = player;
			useHeld = false;
			blackfireTwoFlightStarted = false;
			jumpHeld = false;
			blackfireAuraChordHeld = false;
			blackfireAuraHoldTicks = 0;
			blackfireAuraToggleSent = false;
			levitationBoostTicks = 0;
			lastJumpTick = Integer.MIN_VALUE;
		}
		updateBlackfireAuraInput(minecraft, player);
		if (player != null) {
			boolean usingItem = !minecraft.isPaused() && minecraft.isWindowActive()
					&& minecraft.gui.screen() == null && minecraft.options.keyUse.isDown();
			boolean usePressed = usingItem && !useHeld;
			if (usePressed && KiFire.hasBlackCandleInOffhand(player))
				ClientPacketDistributor.sendToServer(new KiFire.UseClickInput(true));
			useHeld = usingItem;
			boolean jump = !minecraft.isPaused() && minecraft.isWindowActive()
					&& minecraft.gui.screen() == null && player.input.keyPresses.jump();
			boolean jumpPressed = jump && !jumpHeld;
			boolean jumpReleased = !jump && jumpHeld;
			if ((jumpPressed || jumpReleased) && KiFire.isVisible(player))
				ClientPacketDistributor.sendToServer(new KiFire.LevitationInput(jump));
			if (KiFire.isVisible(player) && !player.onGround() && player.isFallFlying()
					&& (jumpPressed
							|| (KiFire.isLevitating(player) && !BlackfireTwo.isFlightReady(player))))
				player.stopFallFlying();
			if (jumpPressed && KiFire.isVisible(player) && !player.onGround()) {
				if (KiFire.isLevitating(player)
						&& (lastJumpTick == Integer.MIN_VALUE || player.tickCount - lastJumpTick > 8)) {
					levitationBoostTicks = 4;
					var movement = player.getDeltaMovement();
					player.setDeltaMovement(movement.x, KiFire.levitationBoostSpeed(player), movement.z);
				}
				lastJumpTick = player.tickCount;
			}
			jumpHeld = jump;
		}
		if (player != null && !minecraft.isPaused()
				&& KiFire.isVisible(player) && KiFireConfig.get().autoSprint())
			player.setSprinting(true);
		boolean blackfireTwoFlightReady = player != null && BlackfireTwo.isFlightReady(player);
		if (!blackfireTwoFlightReady)
			blackfireTwoFlightStarted = false;
		if (player != null && !minecraft.isPaused() && !player.onGround()
				&& !player.isInWater() && blackfireTwoFlightReady
				&& !blackfireTwoFlightStarted && !player.isFallFlying()) {
			player.startFallFlying();
			blackfireTwoFlightStarted = true;
		}
		if (player != null && !minecraft.isPaused() && !player.onGround()) {
			var movement = player.getDeltaMovement();
			if (KiFire.isLevitating(player) && !player.isFallFlying()
					&& !KiFire.isLevitationControlSuppressed(player)) {
				if (levitationBoostTicks > 0)
					levitationBoostTicks--;
				else {
						double targetSpeed = player.input.keyPresses.shift()
							? KiFire.levitationDescendSpeed(player)
							: player.input.keyPresses.jump()
									? KiFire.levitationHeldJumpSpeed(player)
									: KiFire.levitationSpeed(player);
					player.setDeltaMovement(movement.x, targetSpeed, movement.z);
				}
			} else if (KiFire.isSlowFalling(player)
					&& movement.y < KiFire.exhaustedFallSpeed()) {
				player.setDeltaMovement(movement.x, KiFire.exhaustedFallSpeed(), movement.z);
			}
		} else if (player != null && player.onGround()) {
			levitationBoostTicks = 0;
			lastJumpTick = Integer.MIN_VALUE;
		}
	}

	@SubscribeEvent
	public static void trembleDuringKiConcentration(ViewportEvent.ComputeCameraAngles event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || !blackfireAuraChordHeld || !KiFire.canIncreaseBlackfireAuraBonus(player))
			return;

		double phase = (player.tickCount + event.getPartialTick()) * 1.7;
		event.setYaw(event.getYaw() + (float) Math.sin(phase) * 0.55F);
		event.setPitch(event.getPitch() + (float) Math.sin(phase * 1.31) * 0.35F);
		event.setRoll(event.getRoll() + (float) Math.sin(phase * 0.83) * 0.2F);
	}

	private static void updateBlackfireAuraInput(Minecraft minecraft, LocalPlayer player) {
		boolean auraActive = player != null && KiFire.isBlackfireAuraActive(player);
		boolean canUseChord = player != null
				&& (auraActive || player.getFoodData().getFoodLevel() > 0);
		boolean chordHeld = canUseChord && !minecraft.isPaused() && minecraft.isWindowActive()
				&& minecraft.gui.screen() == null
				&& minecraft.options.keyUse.isDown() && minecraft.options.keyAttack.isDown();
		if (player != null && chordHeld != blackfireAuraChordHeld)
			ClientPacketDistributor.sendToServer(new KiFire.BlackfireAuraHoldInput(chordHeld));
		blackfireAuraChordHeld = chordHeld;
		if (!chordHeld) {
			blackfireAuraHoldTicks = 0;
			blackfireAuraToggleSent = false;
			return;
		}
		if (blackfireAuraToggleSent)
			return;

		if (++blackfireAuraHoldTicks >= BLACKFIRE_AURA_TOGGLE_HOLD_TICKS) {
			ClientPacketDistributor.sendToServer(new KiFire.BlackfireAuraToggleInput(true));
			blackfireAuraToggleSent = true;
		}
	}
}
