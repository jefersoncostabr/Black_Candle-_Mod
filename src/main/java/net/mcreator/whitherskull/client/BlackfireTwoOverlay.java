package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.BlackfireTwo;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Draws the Blackfire 2 shock sprite over the activating player's view. */
@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class BlackfireTwoOverlay {
	private BlackfireTwoOverlay() {
	}

	@SubscribeEvent
	public static void render(RenderGuiEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || !KiFire.isVisible(minecraft.player))
			return;

		float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		boolean firstPerson = minecraft.options.getCameraType().isFirstPerson();
		float progress = BlackfireTwo.visualProgress(minecraft.player, partialTick,
				firstPerson ? XoqueEffect.DURACAO_PRIMEIRA_PESSOA_TICKS : 16);
		if (progress < 0.0F)
			return;
		var graphics = event.getGuiGraphics();
		int frame = BlackfireTwo.visualFrame(minecraft.player, partialTick,
				firstPerson ? XoqueEffect.TROCA_SPRITE_PRIMEIRA_PESSOA_MS : XoqueEffect.TROCA_SPRITE_MS);
		float scaleX = firstPerson ? graphics.guiWidth() / 32.0F : 1.0F;
		float scaleY = firstPerson ? XoqueEffect.ALTURA_PRIMEIRA_PESSOA / 32.0F : 1.0F;
		int x = firstPerson ? 0 : (graphics.guiWidth() - 32) / 2;
		int y = firstPerson
				? (int) (graphics.guiHeight() - XoqueEffect.ALTURA_PRIMEIRA_PESSOA / 2.0F - 8.0F
						- progress * XoqueEffect.SUBIDA_PRIMEIRA_PESSOA)
				: (int) (graphics.guiHeight() * XoqueEffect.ALTURA_TELA_TERCEIRA_PESSOA
						- progress * XoqueEffect.SUBIDA_TELA_TERCEIRA_PESSOA);

		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scaleX, scaleY);
		graphics.blit(RenderPipelines.GUI_TEXTURED, XoqueEffect.TEXTURA,
				0, 0, frame * 32, 0, 32, 32, 64, 32);
		graphics.pose().popMatrix();
	}
}
