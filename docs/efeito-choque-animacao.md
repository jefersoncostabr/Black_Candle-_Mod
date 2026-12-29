# Efeito de choque (animação) — como lidar e como colocar nas coisas

Guia do efeito de choque do Black_Candle_Mod: o raio que aparece na
frente do bloco em relação à visão de quem olha, sobe, some e repete
em looping (ou aparece uma vez só, se configurar).

Teste atual: **BancadaCanddle**, aprovado no jogo em 2026-12-28.
No mesmo dia a animação foi acelerada: sobe em **0,8s** e some,
pausa de **0,45s** e repete.

---

## 1. As peças (onde cada coisa mora)

| Arquivo | Para que serve |
|---|---|
| `src/main/java/net/mcreator/whitherskull/client/XoqueEffect.java` | **Configuração** do efeito (tempos, tamanho, distância, loop). É aqui que você mexe no dia a dia. |
| `src/main/java/net/mcreator/whitherskull/client/renderer/BancadaCanddleXoqueRenderer.java` | Desenha o choque no mundo, na frente da BancadaCanddle. É o modelo para copiar para outros blocos. |
| `src/main/java/net/mcreator/whitherskull/client/XoqueClientEvents.java` | Registra o renderizador no cliente. Cada bloco novo ganha uma linha aqui. |
| `src/main/resources/assets/black_candle/textures/screens/sprite_xoque.png` | A textura do raio (64×32, 2 sprites de 32×32 lado a lado). |
| `docs/efeito-choque-animacao.md` | Este guia. |

Nenhum desses arquivos é elemento do MCreator, então regenerar o mod
**não apaga** o efeito. Não precisa travar código nenhum por causa dele.

### A textura

- O arquivo tem **64×32** e guarda **2 frames de 32×32 lado a lado**:
  esquerda = frame 0 (x 0–31), direita = frame 1 (x 32–63).
- O efeito alterna entre os dois frames enquanto sobe — é isso que
  faz o raio "tremer".
- O raio desenhado ocupa só o meio vertical de cada frame
  (aprox. y 12–20 de 32), e o renderizador recorta essa faixa
  (`v0 = 12/32`, `v1 = 20/32` no renderer). Se desenhar um sprite
  novo com o desenho em outra altura, ajuste esse recorte.
- **Nome de textura sempre em minúsculas com underline**
  (`sprite_xoque.png`). Maiúscula quebra o resource location — foi
  por isso que o `spriteXoque1.png` original foi copiado com nome
  novo (o original continua na pasta de itens, intacto).
- Para trocar o desenho: edite o PNG mantendo 64×32 e os 2 frames,
  ou aponte `XoqueEffect.TEXTURA` para outro arquivo.

---

## 2. Configuração (topo de `XoqueEffect.java`)

Valores atuais (depois da aceleração de 2026-12-28):

| Constante | Valor | O que faz |
|---|---|---|
| `LOOP` | `true` | `true` repete para sempre; `false` aparece uma vez, sobe, some e não volta (ver §5). |
| `DURACAO_MS` | `800` | Tempo visível subindo, em milissegundos. **Menor = sobe mais rápido e some mais cedo.** Era 1400. |
| `PAUSA_MS` | `450` | Tempo sumido entre repetições (só com `LOOP=true`). Era 700. |
| `TROCA_SPRITE_MS` | `55` | Tempo de cada frame antes de trocar. Menor = raio treme mais rápido. Era 90. |
| `DISTANCIA_DA_FRENTE` | `0.65` | Distância do centro do bloco até o choque, na direção de quem olha (em blocos). 0,5 = colado na face; maior = mais para fora, em direção à câmera. |
| `ALTURA_INICIAL` | `0.55` | Altura do centro do choque no começo, a partir da base do bloco. |
| `SUBIDA` | `0.6` | Quantos blocos ele sobe até sumir. |
| `LARGURA` / `ALTURA` | `1.2` / `0.3` | Tamanho do desenho no mundo, em blocos. |
| `SOMENTE_QUANDO_FUNCIONANDO` | `false` | `false` = aparece sempre (modo teste). `true` = só enquanto a bancada queima (`burnTime > 0`). |
| `TEXTURA` | `black_candle:textures/screens/sprite_xoque.png` | Qual PNG usar. |

Receitas rápidas:

- **Mais rápido ainda:** `DURACAO_MS` 500–600 e `TROCA_SPRITE_MS` 40.
- **Mais lento / majestoso:** `DURACAO_MS` 1600–2000, `PAUSA_MS` 900.
- **Subir mais alto:** aumentar `SUBIDA` (ex.: 1.0) — sem mexer no
  tempo, ele também sobe mais rápido.
- **Começar mais embaixo / em cima:** `ALTURA_INICIAL` (0.2 / 0.9).
- **Maior / menor:** `LARGURA` e `ALTURA` juntos, mantendo a
  proporção 4:1 (ex.: 1.6 × 0.4, ou 0.8 × 0.2).
- **Mais colado / mais afastado do bloco:** `DISTANCIA_DA_FRENTE`
  (0.55 colado; 0.9 bem na frente).

Depois de mexer: rode `.\script-zero.bat` no terminal do VS Code
(build + instala o JAR na instância + abre o SKLauncher) e olhe no
jogo. Só compilar (`gradlew.bat build`) **não** atualiza o jogo —
o JAR precisa ir para a instância, e o script-zero faz isso.

---

## 3. Como funciona (para entender antes de copiar)

Não é partícula. É um **BlockEntityRenderer (BER)**: um desenhista
que roda todo frame para cada bancada colocada no mundo.

A cada frame ele:

1. Calcula a direção do centro do bloco até a câmera (só horizontal).
2. Coloca o desenho a `DISTANCIA_DA_FRENTE` nessa direção — ou seja,
   **entre o bloco e quem olha**, seja de que lado a pessoa esteja.
3. Gira o desenho para encarar a câmera
   (`poseStack.rotateDegrees(Axis.YP, yaw)`).
4. Sobe conforme o tempo do ciclo, alterna os 2 frames, faz fade
   no começo e no fim, some, espera a pausa e repete.

Por ser recalculado todo frame, andando em volta do bloco o choque
continua na frente em relação à sua visão. Uma partícula comum
ficaria parada onde nasceu e não faria isso.

Detalhes da API do 26.3 que já custaram um erro aqui:

- `poseStack.mulPose(Quaternionf)` **não existe mais** no 26.3.
  Use `poseStack.rotateDegrees(Axis.YP, graus)`.
- O desenho é enviado com
  `collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(TEXTURA), ...)`
  — translúcido (aceita o fade) e emissivo (brilha mesmo no escuro).

---

## 4. Colocar em outro bloco (com block entity)

Serve para qualquer bloco que tenha block entity (inventário, tick,
etc.). São 3 passos:

### Passo 1 — copiar o renderizador e trocar os nomes

Copie `BancadaCanddleXoqueRenderer.java` para
`client/renderer/<SeuBloco>XoqueRenderer.java` e troque:

- o nome da classe;
- o tipo da block entity (`BancadaCanddleBlockEntity` → a do seu bloco);
- a condição de "funcionando", se o seu bloco tiver outra
  (hoje é `getPersistentData().getDoubleOr("burnTime", 0) > 0`;
  se não tiver condição, apague esse trecho e o efeito aparece sempre).

A configuração (tempos, tamanho, distância) continua vindo do
`XoqueEffect` — todos os blocos compartilham os mesmos valores.
Se um bloco precisar de valores próprios, crie constantes locais
no renderizador dele em vez de mexer no `XoqueEffect`.

### Passo 2 — registrar em `XoqueClientEvents`

Adicione uma linha no método `registerRenderers`, trocando o campo
pelo da block entity do seu bloco (o nome fica em
`init/BlackCandleModBlockEntities.java`):

```java
event.registerBlockEntityRenderer(BlackCandleModBlockEntities.SEU_BLOCO.get(),
        SeuBlocoXoqueRenderer::new);
```

### Passo 3 — build, instalar e testar no mundo

`.\script-zero.bat`, abrir a instância Flower_ina_Hurricane, entrar
no mundo e olhar o bloco de frente **e andando em volta**.
Confira: está na frente em relação à visão? Sobe e some? Repete?
Tamanho e altura bons? Só chame de pronto depois de ver no jogo —
build verde sozinho já enganou antes (JAR fora da instância).

---

## 5. Loop ligado/desligado e "só quando funcionando"

- `LOOP = true` + `SOMENTE_QUANDO_FUNCIONANDO = false`:
  repete para sempre (modo teste atual).
- `LOOP = true` + `SOMENTE_QUANDO_FUNCIONANDO = true`:
  repete enquanto a bancada queima; parou de queimar, some.
- `LOOP = false` + `SOMENTE_QUANDO_FUNCIONANDO = true`:
  aparece **uma vez** cada vez que a bancada começa a queimar.
- `LOOP = false` + `SOMENTE_QUANDO_FUNCIONANDO = false`:
  aparece uma vez quando o bloco entra em cena e não volta —
  útil só para teste rápido.

Essas duas chaves são globais (valem para todos os blocos que usam
o efeito). Para um bloco se comportar diferente dos outros, a
condição precisa ser tratada no renderizador dele.

---

## 6. Colocar em outras coisas (ideias e limites)

- **Entidade / mob / jogador:** o princípio é o mesmo (quad virado
  para a câmera, subindo), mas o desenhista é outro
  (render layer de entidade, não BER). Não é só copiar o arquivo —
  peça para fazer essa versão quando precisar.
- **Item na mão / no inventário:** não usa este renderizador.
  Item usa modelo/textura própria; animação nele é outro caminho.
- **GUI (tela do bloco):** já foi testado em 2026-12-28 e você
  preferiu no mundo, na frente do bloco. A versão da GUI ficou de
  backup em `backup-xoque-gui-2026-12-28` se um dia quiser rever.
- **Vários blocos ao mesmo tempo:** cada um anima no seu ciclo,
  contado a partir de quando entrou em cena. Não ficam
  sincronizados entre si — isso é normal e até bonito.

---

## 7. Problemas comuns

| Sintoma | Causa provável |
|---|---|
| Choque invisível | Renderizador não registrado (passo 2), ou JAR novo não instalado na instância (rode o `script-zero.bat`), ou `SOMENTE_QUANDO_FUNCIONANDO=true` com a bancada parada. |
| Textura roxa/preta (unknown) | Nome do PNG com maiúscula/espaço, ou caminho em `TEXTURA` diferente da pasta real. Confira minúsculas e underline. |
| Raio cortado ou esticado | Recorte vertical `v0/v1` não bate com o desenho novo, ou `LARGURA`/`ALTURA` fora da proporção. |
| Choque dentro do bloco / atrás | `DISTANCIA_DA_FRENTE` pequeno demais (use ≥ 0.55) ou sinal do `yawDegrees` invertido no renderizador copiado. |
| Erro `mulPose(Matrix4fc) ... (Quaternionf)` | API antiga. No 26.3 é `poseStack.rotateDegrees(Axis.YP, graus)`. |
| Mudou a configuração e nada mudou no jogo | Compilou mas não instalou. `gradlew.bat build` sozinho não copia o JAR para a instância — use `.\script-zero.bat`. |
| Minecraft antigo segurando o JAR | Feche com `.\fmine` no terminal do VS Code (fecha Minecraft + SKLauncher, não toca no VS Code) e rode o script-zero de novo. |

---

## 8. Resumo de bolso

- Mexer no efeito = editar o topo de `client/XoqueEffect.java`.
- Novo bloco = copiar o renderizador, trocar nomes, registrar 1
  linha em `XoqueClientEvents`, `.\script-zero.bat`, ver no jogo.
- Textura: 64×32, 2 frames lado a lado, nome em minúsculas.
- Fechar o jogo travado: `.\fmine`.
