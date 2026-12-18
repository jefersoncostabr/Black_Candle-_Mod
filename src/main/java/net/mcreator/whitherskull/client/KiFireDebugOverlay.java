package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.JumpGesture;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class KiFireDebugOverlay {
	private static boolean enabled;

	private KiFireDebugOverlay() {
	}

	public static void setEnabled(boolean value) {
		enabled = value;
	}

	@SubscribeEvent
	public static void render(RenderGuiEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!enabled || minecraft.player == null)
			return;

		JumpGesture gesture = KiFireInput.gesture();
		int presses = gesture.ticksUntilGestureExpires() > 0 || gesture.activated() ? gesture.presses() : 0;
		String state = KiFire.isVisible(minecraft.player) ? "BLACKFIRE ATIVO" : "AGUARDANDO ACOES";
		var graphics = event.getGuiGraphics();
		int x = 8;
		int y = 8;
		int color = 0xFFFFA040;
		graphics.text(minecraft.font, Component.literal("DEBUG BLACKFIRE | " + state), x, y, color, true);
		graphics.text(minecraft.font, Component.literal("Pulo antigo (INATIVO): "
				+ (KiFireInput.isJumpDown() ? "PRESSIONADA" : "solta")),
				x, y + 11, 0xFFFFFFFF, true);
		graphics.text(minecraft.font, Component.literal("SequÃªncia antiga (INATIVA): " + presses + "/"
				+ gesture.requiredPresses() + " pressionamentos"),
				x, y + 22, 0xFFFFFFFF, true);
		graphics.text(minecraft.font, Component.literal("Segurar pulo antigo (INATIVO): " + gesture.heldTicks() + "/"
				+ gesture.requiredHoldTicks() + " ticks"),
				x, y + 33, 0xFFFFFFFF, true);
		if (presses > 0 && presses < gesture.requiredPresses())
			graphics.text(minecraft.font, Component.literal("Prazo para prÃ³ximo pulo: "
					+ gesture.ticksUntilGestureExpires() + " ticks"), x, y + 44, 0xFFFFFFFF, true);
		graphics.text(minecraft.font, Component.literal("AÃ§Ã£o de pulo: "
				+ (minecraft.player.input.keyPresses.jump() ? "ativa" : "inativa")),
				x, y + 55, 0xFF80D0FF, true);
		graphics.text(minecraft.font, Component.literal("AÃ§Ã£o de agachar: "
				+ (minecraft.player.input.keyPresses.shift() ? "ativa" : "inativa")),
				x, y + 66, 0xFF80D0FF, true);
	}
}

