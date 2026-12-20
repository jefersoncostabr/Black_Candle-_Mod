package net.mcreator.whitherskull.client;

import java.util.ArrayDeque;
import java.util.Deque;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class KiFireDebugOverlay {
	private static final int PANEL_WIDTH = 230;
	private static final int MAX_CONSOLE_LINES = 8;
	private static final int MAX_ERROR_LINES = 5;
	private static final Deque<String> CONSOLE_LINES = new ArrayDeque<>();
	private static final Deque<String> ERROR_LINES = new ArrayDeque<>();
	private static boolean panelEnabled;
	private static boolean consoleEnabled;

	private KiFireDebugOverlay() {
	}

	public static void setEnabled(boolean value) {
		panelEnabled = value;
	}

	public static void setConsoleEnabled(boolean value) {
		consoleEnabled = value;
		if (!value) {
			CONSOLE_LINES.clear();
			ERROR_LINES.clear();
		} else {
			addConsoleLine("Console Blackfire pronta");
		}
	}

	public static void addConsoleLine(String message) {
		if (!consoleEnabled)
			return;
		while (CONSOLE_LINES.size() >= MAX_CONSOLE_LINES)
			CONSOLE_LINES.removeFirst();
		CONSOLE_LINES.addLast(message);
	}

	public static void addErrorLine(String message) {
		if (!consoleEnabled)
			return;
		while (ERROR_LINES.size() >= MAX_ERROR_LINES)
			ERROR_LINES.removeFirst();
		ERROR_LINES.addLast(message);
	}

	@SubscribeEvent
	public static void render(RenderGuiEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || (!panelEnabled && !consoleEnabled))
			return;

		var graphics = event.getGuiGraphics();
		int panelWidth = Math.min(PANEL_WIDTH, Math.max(120, graphics.guiWidth() - 16));
		int x = Math.max(8, graphics.guiWidth() - panelWidth - 8);
		int right = x + panelWidth;
		int consoleY = 8;

		if (panelEnabled) {
			int panelHeight = 61;
			graphics.fill(x - 5, 4, right + 4, panelHeight + 4, 0xA0000000);
			draw(minecraft, event, "BLACKFIRE | "
					+ (KiFire.isVisible(minecraft.player) ? "ATIVO" : "INATIVO"), x, 8, 0xFFFFA040, panelWidth);
			draw(minecraft, event, "Pulo: " + (minecraft.player.input.keyPresses.jump() ? "ativo" : "inativo"),
					x, 21, 0xFFFFFFFF, panelWidth);
			draw(minecraft, event, "Agachar: " + (minecraft.player.input.keyPresses.shift() ? "ativo" : "inativo"),
					x, 33, 0xFF80D0FF, panelWidth);
			draw(minecraft, event, "Fome: " + minecraft.player.getFoodData().getFoodLevel(),
					x, 45, 0xFFFFFFFF, panelWidth);
			consoleY = panelHeight + 12;
		}

		if (consoleEnabled) {
			int consoleHeight = 21 + CONSOLE_LINES.size() * 11;
			graphics.fill(x - 5, consoleY - 4, right + 4, consoleY + consoleHeight, 0xC0000000);
			draw(minecraft, event, "CONSOLE BLACKFIRE | Ãºltimos eventos", x, consoleY,
					0xFFFFC060, panelWidth);
			int lineY = consoleY + 14;
			for (String line : CONSOLE_LINES) {
				draw(minecraft, event, line, x, lineY, 0xFFE8E8E8, panelWidth);
				lineY += 11;
			}

			int errorY = consoleY + consoleHeight + 8;
			int errorRows = Math.max(1, ERROR_LINES.size());
			int errorHeight = 21 + errorRows * 11;
			graphics.fill(x - 5, errorY - 4, right + 4, errorY + errorHeight, 0xC0000000);
			draw(minecraft, event, "CONSOLE BLACKFIRE | ERROS", x, errorY, 0xFFFF7070, panelWidth);
			int errorLineY = errorY + 14;
			if (ERROR_LINES.isEmpty()) {
				draw(minecraft, event, "Sem erros registrados", x, errorLineY, 0xFFB0B0B0, panelWidth);
			} else {
				for (String line : ERROR_LINES) {
					draw(minecraft, event, line, x, errorLineY, 0xFFFFA0A0, panelWidth);
					errorLineY += 11;
				}
			}
		}
	}

	private static void draw(Minecraft minecraft, RenderGuiEvent.Post event,
			String text, int x, int y, int color, int panelWidth) {
		var graphics = event.getGuiGraphics();
		int availableWidth = panelWidth - 8;
		String fitted = text;
		while (minecraft.font.width(fitted) > availableWidth && fitted.length() > 1)
			fitted = fitted.substring(0, fitted.length() - 1);
		if (!fitted.equals(text) && fitted.length() > 1)
			fitted = fitted.substring(0, fitted.length() - 1) + "â€¦";
		graphics.text(minecraft.font, Component.literal(fitted), x, y, color, true);
	}
}

