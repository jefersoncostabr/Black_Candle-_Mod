package net.mcreator.whitherskull.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.mcreator.whitherskull.world.inventory.BancadaCanddleGuiMenu;
import net.mcreator.whitherskull.procedures.BancadaCanddleFlameIndexProcedure;
import net.mcreator.whitherskull.procedures.BancadaCanddleFlameConditionProcedure;
import net.mcreator.whitherskull.init.BlackCandleModScreens;

import com.mojang.blaze3d.platform.InputConstants;

public class BancadaCanddleGuiScreen extends AbstractContainerScreen<BancadaCanddleGuiMenu> implements BlackCandleModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	// Efeito de choque (teste): configuração em XoqueEffect (LOOP, duração, subida...).
	private final XoqueEffect xoque = new XoqueEffect();
	private static final Identifier BACKGROUND = Identifier.parse("black_candle:textures/screens/bancada_canddle_gui.png");
	private static final Identifier SPRITE_0 = Identifier.parse("black_candle:textures/screens/foguinho_sprite.png");

	public BancadaCanddleGuiScreen(BancadaCanddleGuiMenu container, Inventory inventory, Component title) {
		super(container, inventory, title, 176, 166);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		menuStateUpdateActive = false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
		if (BancadaCanddleFlameConditionProcedure.execute(world, x, y, z)) {
			guiGraphics.blit(RenderPipelines.GUI_TEXTURED, SPRITE_0, this.leftPos + 60, this.topPos + 40, 0, Mth.clamp((int) BancadaCanddleFlameIndexProcedure.execute(world, x, y, z) * 14, 0, 770), 14, 14, 14, 784);
		}
		// Teste do efeito de choque: sobe do meio da GUI e some (loop configurável em XoqueEffect).
		if (!XoqueEffect.SOMENTE_QUANDO_FUNCIONANDO || BancadaCanddleFlameConditionProcedure.execute(world, x, y, z)) {
			xoque.desenhar(guiGraphics, this.leftPos + 88, this.topPos + 56);
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = InputConstants.getKey(event).getValue();
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
	}

	@Override
	public void init() {
		super.init();
		xoque.reiniciar();
	}
}
