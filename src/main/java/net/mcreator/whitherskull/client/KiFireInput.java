package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.JumpGesture;
import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.KiFireConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class KiFireInput {
	private static final KiFireConfig.Settings SETTINGS = KiFireConfig.get();
	private static final JumpGesture GESTURE = new JumpGesture(
			SETTINGS.jumpPressesToActivate(), SETTINGS.jumpHoldTicks());
	private static LocalPlayer previousPlayer;
	private static boolean jumpDown;

	private KiFireInput() {
	}

	@SubscribeEvent
	public static void tick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player != previousPlayer) {
			GESTURE.reset();
			jumpDown = false;
			previousPlayer = player;
		}
		if (player == null || minecraft.isPaused())
			return;
		if (KiFire.isVisible(player) && SETTINGS.autoSprint())
			player.setSprinting(true);

		boolean down = minecraft.gui.screen() == null && minecraft.isWindowActive()
				&& player.isAlive() && !player.isSpectator() && minecraft.options.keyJump.isDown();
		jumpDown = down;
		JumpGesture.Action legacyAction = GESTURE.update(down);
		if (!KiFire.LEGACY_JUMP_ACTIVATION_ENABLED)
			return;
		switch (legacyAction) {
			case ACTIVATE -> ClientPacketDistributor.sendToServer(new KiFire.Input(true));
			case RELEASE -> ClientPacketDistributor.sendToServer(new KiFire.Input(false));
			case NONE -> { }
		}
	}

	public static boolean isJumpDown() {
		return jumpDown;
	}

	public static JumpGesture gesture() {
		return GESTURE;
	}
}
