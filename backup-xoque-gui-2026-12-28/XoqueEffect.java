package net.mcreator.whitherskull.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Efeito de choque reutilizável (sprite_xoque.png).
 *
 * O arquivo tem 64x32 e guarda 2 sprites de 32x32 lado a lado:
 * o da esquerda (x 0-31) e o da direita (x 32-63). O efeito
 * alterna entre os dois enquanto sobe, depois some.
 *
 * Teste atual: aplicado na GUI da BancadaCanddle
 * (BancadaCanddleGuiScreen). Para aplicar em outra tela depois,
 * crie um XoqueEffect, chame reiniciar() ao abrir a tela e
 * desenhar(...) a cada frame com o centro/base desejados.
 */
public final class XoqueEffect {

	// ===== Configuração do efeito (mexa aqui) =====

	/** true = repete em looping; false = aparece uma vez e some. */
	public static boolean LOOP = true;

	/** Tempo que o choque fica visível subindo, em milissegundos. */
	public static final long DURACAO_MS = 1400L;

	/** Tempo sumido entre uma repetição e outra (só vale com LOOP). */
	public static final long PAUSA_MS = 700L;

	/** Tempo de cada um dos 2 sprites antes de trocar, em milissegundos. */
	public static final long TROCA_SPRITE_MS = 90L;

	/** Quantos pixels o choque sobe do começo até sumir. */
	public static final int SUBIDA_PX = 36;

	/** Tamanho desenhado na tela (o sprite original de cada frame é 32x32). */
	public static final int LARGURA = 64;
	public static final int ALTURA = 32;

	/**
	 * false (teste) = o choque aparece sempre que a GUI abre.
	 * true = só aparece enquanto a bancada está funcionando (queimando).
	 */
	public static boolean SOMENTE_QUANDO_FUNCIONANDO = false;

	// ===== Textura: 2 frames de 32x32 em um arquivo de 64x32 =====

	private static final Identifier TEXTURA = Identifier.parse("black_candle:textures/screens/sprite_xoque.png");
	private static final int FRAME_LARGURA = 32;
	private static final int FRAME_ALTURA = 32;
	private static final int TEXTURA_LARGURA = 64;
	private static final int TEXTURA_ALTURA = 32;

	private long inicioMs = -1L;

	/** Recomeça o efeito do zero (chamar ao abrir a tela). */
	public void reiniciar() {
		inicioMs = System.currentTimeMillis();
	}

	/**
	 * Desenha o choque neste frame.
	 *
	 * @param guiGraphics contexto de desenho da tela
	 * @param centroX     x do centro do choque
	 * @param yBase       y do centro do choque no começo (ele sobe a partir daqui)
	 */
	public void desenhar(GuiGraphicsExtractor guiGraphics, int centroX, int yBase) {
		long agora = System.currentTimeMillis();
		if (inicioMs < 0L)
			inicioMs = agora;

		long decorrido = agora - inicioMs;
		long tempoNoCiclo = LOOP ? decorrido % (DURACAO_MS + PAUSA_MS) : decorrido;

		// Sumido: ou está na pausa do looping, ou já acabou (sem looping).
		if (tempoNoCiclo >= DURACAO_MS)
			return;

		float progresso = tempoNoCiclo / (float) DURACAO_MS;
		int frame = (int) ((tempoNoCiclo / TROCA_SPRITE_MS) % 2L);

		int x = centroX - LARGURA / 2;
		int y = yBase - ALTURA / 2 - Math.round(progresso * SUBIDA_PX);

		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURA, x, y, frame * FRAME_LARGURA, 0, LARGURA, ALTURA, FRAME_LARGURA, FRAME_ALTURA, TEXTURA_LARGURA, TEXTURA_ALTURA);
	}
}
