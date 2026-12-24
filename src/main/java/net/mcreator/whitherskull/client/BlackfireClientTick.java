package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.DeepImpact;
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
public final class BlackfireClientTick {
	private static LocalPlayer lastPlayer;
	private static boolean attackHeld;

	private BlackfireClientTick() {
	}

	@SubscribeEvent
	public static void tick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player != lastPlayer) {
			lastPlayer = player;
			attackHeld = false;
		}
		if (player != null) {
			boolean held = !minecraft.isPaused() && minecraft.isWindowActive()
					&& minecraft.gui.screen() == null && minecraft.options.keyAttack.isDown();
			if (held != attackHeld) {
				ClientPacketDistributor.sendToServer(new DeepImpact.AttackInput(held));
				attackHeld = held;
			}
		}
		if (player != null && !minecraft.isPaused()
				&& KiFire.isVisible(player) && KiFireConfig.get().autoSprint())
			player.setSprinting(true);
	}
}
