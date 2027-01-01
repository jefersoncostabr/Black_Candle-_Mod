package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class BlackfireAuraBonusOverlay {
	private BlackfireAuraBonusOverlay() {
	}

	@SubscribeEvent
	public static void render(RenderGuiEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || !KiFire.isBlackfireAuraActive(minecraft.player))
			return;

		int halfSteps = KiFire.blackfireAuraBonusSteps(minecraft.player);
		String bonus = halfSteps % 2 == 0
				? "+" + halfSteps / 2
				: "+" + halfSteps / 2 + ",5";
		var graphics = event.getGuiGraphics();
		int width = minecraft.font.width(bonus);
		int x;
		int y;
		if (minecraft.options.getCameraType().isFirstPerson()) {
			x = (graphics.guiWidth() - width) / 2;
			y = 8;
		} else {
			float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			Vec3 headPosition = minecraft.player.getEyePosition(partialTick).add(0.0, 0.3, 0.0);
			var camera = minecraft.gameRenderer.mainCamera();
			Vec3 fromCamera = headPosition.subtract(camera.position());
			var forward = camera.forwardVector();
			double depth = fromCamera.x * forward.x()
					+ fromCamera.y * forward.y()
					+ fromCamera.z * forward.z();
			if (depth <= 0.0)
				return;

			Vec3 projected = minecraft.gameRenderer.projectPointToScreen(headPosition);
			if (projected.x < -1.0 || projected.x > 1.0 || projected.y < -1.0 || projected.y > 1.0)
				return;
			x = (int) Math.round((projected.x + 1.0) * graphics.guiWidth() * 0.5 - width * 0.5);
			y = (int) Math.round((1.0 - projected.y) * graphics.guiHeight() * 0.5)
					- minecraft.font.lineHeight - 4;
		}
		graphics.text(minecraft.font, Component.literal(bonus), x, y, 0xA0FFFF40, true);
	}
}
