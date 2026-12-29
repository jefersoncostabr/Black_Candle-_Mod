package net.mcreator.whitherskull.client;

import net.minecraft.resources.Identifier;

/**
 * Efeito de choque reutilizável (sprite_xoque.png), no mundo.
 *
 * O arquivo tem 64x32 e guarda 2 sprites de 32x32 lado a lado:
 * o da esquerda (x 0-31) e o da direita (x 32-63). O efeito
 * alterna entre os dois enquanto sobe, depois some.
 *
 * Teste atual: na frente da BancadaCanddle, em relação à visão de
 * quem olha (BancadaCanddleXoqueRenderer). O choque fica entre o
 * bloco e a câmera, virado para a câmera, mesmo andando em volta.
 */
public final class XoqueEffect {

	// ===== Configuração do efeito (mexa aqui) =====

	/** true = repete em looping; false = aparece uma vez e some. */
	public static boolean LOOP = true;

	/** Tempo que o choque fica visível subindo, em milissegundos. */
	public static final long DURACAO_MS = 800L;

	/** Tempo sumido entre uma repetição e outra (só vale com LOOP). */
	public static final long PAUSA_MS = 450L;

	/** Atraso antes de aparecer no inÃ­cio de cada ciclo, em milissegundos. */
	public static final long ATRASO_APARECER_MS = 500L;

	/** Tempo de cada um dos 2 sprites antes de trocar, em milissegundos. */
	public static final long TROCA_SPRITE_MS = 55L;

	/** Troca mais lenta e menos chamativa para a animação em primeira pessoa. */
	public static final long TROCA_SPRITE_PRIMEIRA_PESSOA_MS = 85L;

	/** Altura inicial do efeito na tela em terceira pessoa. */
	public static final float ALTURA_TELA_TERCEIRA_PESSOA = 0.56F;
	public static final int SUBIDA_TELA_TERCEIRA_PESSOA = 40;

	/** Dimensões, margem inferior e subida da animação independente em primeira pessoa. */
	public static final int ALTURA_PRIMEIRA_PESSOA = 144;
	public static final int DURACAO_PRIMEIRA_PESSOA_TICKS = 10;
	public static final int SUBIDA_PRIMEIRA_PESSOA = 56;

	/** Distância do centro do bloco até o choque, na direção de quem olha. */
	public static final double DISTANCIA_DA_FRENTE = 0.65D;

	/** Altura inicial do centro do choque, a partir da base do bloco. */
	public static final double ALTURA_INICIAL = 0.55D;

	/** Quantos blocos o choque sobe do começo até sumir. */
	public static final double SUBIDA = 1.2D;

	/** Tamanho do choque no mundo, em blocos. */
	public static final float LARGURA = 1.2F;
	public static final float ALTURA = 0.3F;

	/**
	 * false (teste) = o choque aparece sempre.
	 * true = só aparece enquanto a bancada está funcionando (queimando);
	 * com LOOP=false, aparece uma vez a cada vez que ela começa a queimar.
	 */
	public static boolean SOMENTE_QUANDO_FUNCIONANDO = false;

	/** Textura com os 2 frames (cópia do spriteXoque1.png, nome em minúsculas). */
	public static final Identifier TEXTURA = Identifier.parse("black_candle:textures/screens/sprite_xoque.png");

	private XoqueEffect() {
	}
}
