# Blackfire

## Desbloqueio

Cada jogador precisa comer carne podre à noite para receber a conquista **A Taste of Darkness** e desbloquear Blackfire. A noite segue o relógio do Overworld, dos ticks `13000` (inclusive) a `23000` (exclusive), mesmo em outras dimensões. A carne deve ser comida normalmente; a carne consumida automaticamente para prolongar o fogo não conta. Comer durante o dia não desbloqueia a mecânica.

O desbloqueio é salvo no progresso de conquistas do jogador e não exige uma vela no momento de comer. Jogadores de mundos existentes também precisam obter essa conquista; conquistas antigas de Blackfire não substituem o desbloqueio. Após desbloquear, é possível usar Blackfire a qualquer horário, seguindo as exigências normais abaixo.

## Ativação e troca de forma

Com uma vela preta vanilla ou a Vela Preta Amaldiçoada na mão esquerda, pressione **Usar item** três vezes rapidamente, com no máximo meio segundo entre os cliques. A mão principal pode estar vazia ou segurando qualquer item.

- Se Blackfire estiver inativo, a sequência ativa Blackfire 1; se Blackfire 1 estiver ativo, a sequência ativa Blackfire 2.

Para desativar Blackfire, estando no chão, mantenha **Agachar** por 3 segundos (60 ticks). Se sair do chão, o contador zera; agachar no ar não desativa a forma:

1. Isso só desativa a forma quando Blackfire está ativo; agachar não ativa Blackfire.
2. Cada permanência agachado gera no máximo uma desativação. Solte Agachar antes de tentar novamente.

A sequência de três agachamentos continua reservada ao Impacto Profundo quando Blackfire está ativo (veja abaixo).

Os projéteis **Ki Blast** e **Strike** usam a forma ativa no momento do disparo para definir dano, empurrão e raio de explosão: Blackfire e Blackfire 2 aumentam esses valores. Confira todos os números em [projeteis-kiblast-strike.md](projeteis-kiblast-strike.md).

Ao ativar o Blackfire 1, o personagem é colocado de pé. Essa mudança não se aplica ao Blackfire 2.

### Ativar Blackfire 2

Com Blackfire 1 ativo, pressione **Usar item** três vezes rapidamente de novo para promover para Blackfire 2. A mão principal pode estar vazia; não é necessário segurar Atacar nem outro botão. O nível 2 permanece ativo até Blackfire terminar ou ser desativado. Se o tempo acabar sem carne podre para estendê-lo, o jogador volta ao Blackfire 1 por mais 10 segundos.

Na primeira ativação, uma vela preta é convertida em uma **Vela Preta Amaldiçoada** na mão esquerda. Se a mão esquerda continha uma pilha, apenas uma vela é convertida e as demais voltam ao inventário ou são deixadas no chão quando ele estiver cheio. A nova vela:

- continua ativando e desativando o Blackfire;
- mantém o brilho visual de encantamento;
- não empilha;
- não pode ser posicionada como bloco;
- pode ser trocada rapidamente com um item da mão esquerda, como o escudo, usando a interação de equipar.

Mantenha a vela na mão esquerda durante a sequência e enquanto Blackfire estiver ativo. Retirar a vela durante o efeito termina Blackfire imediatamente. A ativação exige que a mecânica esteja desbloqueada e que o jogador tenha pelo menos um ponto de fome.

O efeito exibe a animação de fogo do Minecraft e reproduz o crepitar periodicamente. Esse fogo é apenas visual e não causa dano. Blackfire não concede imunidade a fogo: dano de fogo, lava, fogueira e outras fontes segue as regras normais do jogo. Água ou chuva apagam o efeito. Abrir uma tela ou perder o foco não substitui as ações de jogo dessa sequência.

O Blackfire usa os mesmos desenhos do fogo do Minecraft em sprites próprios, com 1 tick por frame e um em cada quatro quadros da sequência original (8 dos 32 quadros vanilla). Em primeira pessoa, o fogo aparece mais baixo e transparente; em terceira pessoa, aparece maior. O fogo normal do jogo permanece inalterado.

## Levitação

Com o Blackfire ativo, salte normalmente e solte o botão de pular. Depois de já estar no ar, pressione **Pular** novamente para ativar a levitação. A pressão que produz o salto inicial nunca ativa a levitação; é necessário um pulo duplo distinto. Esse pulo no ar não inicia o voo planado: ele continua sendo exclusivo da Correnteza com a Hope Breaker no Blackfire 2.

Durante a levitação, o jogador permanece inicialmente parado na altura atual e pode continuar se movendo na horizontal. Segure **Pular** para subir mais rápido; solte para permanecer na altura. Uma pressão de **Pular** também dá um impulso extra para aumentar a altura. Segure **Agachar** para descer lentamente sem desativar a levitação; solte para ficar parado novamente. Pressione **Pular** duas vezes rapidamente para desativar a levitação; tocar o chão também a desativa.

Água, chuva, retirada da vela e as demais condições que encerram o Blackfire continuam desligando o efeito.

O estado de levitação é sincronizado com o cliente; a velocidade vertical é aplicada pelo lado que calcula o movimento do jogador, evitando que o salto vanilla sobrescreva a levitação.

O controle utiliza a entrada final de movimento do jogador, a mesma usada pelo Minecraft e pelo painel de debug. Assim, teclado e mods de controle compartilham o estado de pular sem depender diretamente da tecla física.

Com Blackfire 2, usar Correnteza com a Hope Breaker ativa automaticamente o voo planado estilo Elytra quando o impulso tira o jogador do chão. Pressionar **Pular** no ar interrompe esse planador e ativa a levitação. Ao pousar em um bloco ou tocar a água, o planador também é cancelado e não reativa ao pular ou cair de novo: para voar novamente, é necessário estar em Blackfire 2 e usar Correnteza outra vez. Isso não altera o voo de uma Elytra normal nem a mecânica de levitação.

Se o Blackfire terminar enquanto o jogador estiver no ar, qualquer subida para imediatamente. O personagem então cai lentamente por dois segundos; após esse período, volta à gravidade normal. Se tocar o chão antes, a queda lenta termina.

## Controle

O servidor detecta a ação **Agachar** enviada pelo jogo. Para usar um controle, o mod de controle precisa encaminhar esse comando de jogo; não é necessário mapear a sequência a uma tecla específica deste mod.

## Impacto Profundo

Com Blackfire ativo, agache e solte **três vezes**, com no máximo meio segundo entre cada pressionamento, para ativar o Impacto Profundo. Cada sequência de três ativa uma explosão; é preciso começar outra sequência para ativá-lo novamente. A mão principal deve estar vazia ou conter um item da tag `black_candle:deep_impact_weapons`; segurar outro item interrompe a sequência. A vela continua na mão secundária.

A explosão normal tem potência 4.0, igual à de uma TNT. Com Blackfire 2, a mesma sequência ativa o **Impacto Profundo II**, com potência 6.0. O alcance efetivo varia conforme distância, blocos e exposição. Mobs recebem o dobro do empurrão normal da explosão; outros jogadores recebem empurrão normal. Quem a produziu não sofre dano nem empurrão da explosão, mas continua sujeito ao dano normal de queda. O impacto normal causa 0,5 ponto de dano a mobs e jogadores; o Impacto Profundo II causa 1 ponto de dano a mobs e 0,5 a jogadores. O dano é antes de armadura e outras proteções. A explosão não cria fogo.

Ao produzir o Impacto Profundo, o fogo visual do jogador aumenta, inclusive para os lados, e retorna gradativamente à escala normal do Blackfire ao longo de dois segundos.

O Impacto Profundo normal quebra os blocos da tag JSON `src/main/resources/data/black_candle/tags/block/deep_impact_breakable.json`, mas não quebra terras. O Impacto Profundo II também quebra a família de terra (`minecraft:dirt`), grama, caminho de terra e terra arada, listados em `deep_impact_two_soils.json`. Ambos quebram todas as areias da tag `minecraft:sand`, cascalho padrão e suspeito, teias de aranha, blocos vanilla rachados de tijolos de pedra, ardósia profunda, tijolos do Nether e pedra-negra, vidro, vidro tingido e vitrais/painéis de todas as cores, além das plantas da tag `black_candle:blackfire_plants`. Teias quebradas pelo Impacto Profundo dropam o item teia, não linha. Os blocos continuam sujeitos à resistência, alcance e regras normais da explosão; blocos dependentes podem cair ou se quebrar pelas atualizações normais do jogo. As listas podem ser alteradas por datapack.

## Configuração

Edite `src/main/resources/blackfire.json` e gere uma nova build do mod. Os valores são lidos ao iniciar; um JAR já construído mantém a configuração empacotada nele.

- `fire_duration_seconds`: duração do fogo depois de ativá-lo, em segundos (de 1 a 3600).
- `activation_exhaustion`: exaustão cobrada no instante em que Blackfire ativa (de `0.0` a `40.0`; padrão: `1.0`). A ativação é bloqueada se o jogador estiver com zero pontos de fome.
- `rotten_flesh_extension_seconds`: segundos adicionados ao Blackfire quando o tempo termina e uma carne podre é consumida do inventário (de `0` a `3600`; padrão: `5`). O valor `0` desativa essa extensão. A carne desaparece sem ser comida; uma unidade é usada por extensão.
- `ender_pearl_escape_enabled`: ativa a tentativa de teleporte defensivo ao receber dano de uma entidade viva enquanto Blackfire estiver ativo (padrão: `true`). Uma pérola do End do inventário é consumida quando o teleporte é realizado.
- `ender_pearl_escape_extra_distance_blocks`: espaço adicional entre o jogador e o atacante no teleporte para trás dele (de `0.0` a `10.0`; padrão: `0.5`). A distância base também considera a largura dos dois personagens.
- `crouch_hold_ticks`: tempo que deve permanecer agachado para desativar Blackfire (de 1 a 1200 ticks; o valor atual é 60 ticks, ou 3 segundos).
- `auto_sprint`: mantém a corrida ativada enquanto o fogo estiver ativo (padrão: `true`).
- `sprint_speed_bonus`: bônus multiplicativo adicional da velocidade base de movimento durante o fogo, de `0.0` a `2.0`; `0.4` significa +40%. Enquanto Blackfire estiver ativo, cada custo normal de exaustão é multiplicado por `1 + bônus`: com `0.4`, o custo total fica em `1.4×` o normal. Isso acompanha proporcionalmente a exaustão normal de corrida, pulos e ataques; não adiciona uma quantidade fixa por ação.
- `jump_height_bonus_blocks`: altura adicional do pulo em blocos enquanto Blackfire estiver ativo (de `0.0` a `10.0`; padrão: `1.0`).
- `knockback_bonus_levels`: níveis de knockback somados aos ataques enquanto Blackfire estiver ativo, inclusive desarmado (de `0` a `10`; padrão: `1`). O valor soma ao knockback da arma.
- Blackfire 1 concede +1 ponto de dano de ataque e +1 ponto de armadura. Blackfire 2 concede +2 pontos de cada atributo. O Impacto Profundo causa 0,5 ponto de dano aos alvos atingidos, antes de armadura e outras proteções.
- Durante Blackfire, o jogador recebe o equivalente a **Queda Suave I**. Esse nível é somado à proteção contra queda que ele já tiver; sem proteção, o total é nível I.
- O jogador também recebe o equivalente a **Proteção contra Fogo I**, somado à proteção existente, e +10 pontos percentuais de resistência a empurrão, até o limite do jogo. Esses bônus terminam quando Blackfire é desativado.

Enquanto estiver levitando e avançando, o jogador recebe um bônus adicional de movimento de +20% no Blackfire e +40% no Blackfire 2. Esse bônus não se aplica ao andar para os lados ou para trás e exige pelo menos 3 pontos de fome.

Com Blackfire 2 ativo, a resistência a empurrão total passa a +20 pontos percentuais. O bônus de corrida é +80% usando a configuração atual de `sprint_speed_bonus` (`0.4`), o salto ganha +2 blocos e os ataques recebem +2 pontos de dano, além dos +2 pontos de armadura. A velocidade de levitação também dobra: subir segurando Pular passa de `0.18` para `0.36` bloco por tick, o impulso de Pular passa de `0.32` para `0.64`, e descer passa de `0.12` para `0.24` bloco por tick. A velocidade ao pairar continua em `0`.

Se o JSON estiver ausente, inválido ou fora dos limites, os valores padrão internos são usados e o problema é registrado no log. Esses valores podem ser diferentes dos configurados no JSON: por exemplo, a duração interna é de 60 segundos e o bônus de velocidade é `0.2`, enquanto o arquivo atual define 20 segundos e `0.4`.

Com menos de 3 pontos de fome, o bônus especial de velocidade e todas as exaustões extras do Blackfire ficam suspensos; os custos normais do Minecraft continuam. A corrida normal continua disponível enquanto o fogo estiver ativo. Ao saltar correndo durante Blackfire, o mod preserva a velocidade horizontal alcançada no chão, inclusive quando a fome está baixa e só a corrida normal está ativa.

## Impulso da Hope Breaker

Com Blackfire ativo e a Hope Breaker na mão, segure e solte o botão de uso. No chão, olhe pelo menos 3° acima do horizonte; no ar, qualquer ângulo funciona. Após a carga normal do tridente, o jogador recebe um impulso equivalente a Correnteza III, sem precisar de água ou do encantamento. O impulso segue a direção da mira sem o giro/barrel roll da animação de Correnteza. Cada impulso consome um ponto de durabilidade e tem intervalo de um segundo. Com Blackfire 2 ativo, o impulso também ativa o voo planado estilo Elytra quando o jogador estiver no ar.

Durante o segundo após o impulso, os controles de levitação ficam suspensos para preservar a trajetória vertical da Hope Breaker, inclusive ao apontar para baixo.

Com Blackfire 2 ativo, a Hope Breaker dá um impulso equivalente a Correnteza IV, inclusive no ar apontando para baixo. O impulso ainda exige a Hope Breaker, consome um ponto de durabilidade e tem intervalo de um segundo. O Blackfire 2 não concede mais um impulso sem arma.

Se o jogador estiver no chão e olhar abaixo desse ângulo, ou se Blackfire não estiver ativo, a Hope Breaker é lançada normalmente, respeitando Lealdade. A espera do impulso não impede esse lançamento. Correnteza continua indisponível como encantamento para a Hope Breaker.

Após lançar a Hope Breaker, segure uma vela preta na mão esquerda para ver o projétil com um contorno como o da flecha espectral, inclusive através de blocos. O destaque é visível apenas para quem lançou a arma e não exige Blackfire ativo. Ao retirar a vela, o contorno especial desaparece. Como outras entidades, o projétil precisa estar carregado e dentro da distância de renderização.

## Quebra de plantas

Enquanto Blackfire estiver ativo, o jogador quebra automaticamente plantas no nível dos pés em uma área circular de raio 2 blocos, incluindo a posição do jogador e as diagonais próximas. São 13 posições em uma grade de 5×5; as posições fora do raio não são afetadas. O efeito atua mesmo se o jogador estiver parado e não quebra o bloco de terra ou grama sob seus pés.

São atingidas plantas em qualquer estágio, incluindo folhas caídas (`leaf_litter`) em todas as quantidades e orientações, gramas, arbusto vermelho (`red_shrub`), plantações, mudas, flores, cana-de-açúcar, cactos, bambu, abóboras e melancias. As folhas de árvores não são atingidas. As plantas elegíveis estão na tag `black_candle:blackfire_plants`; ela inclui a tag `minecraft:crops` e, quando disponível, `c:crops` para plantações de outros mods.

A quebra usa a mecânica normal do jogador: respeita o modo de jogo, proteções e eventos de quebra, usa a ferramenta da mão principal para os drops e desgaste e reproduz o som de quebra da planta. Assim, os itens dependem das regras normais da planta e da ferramenta; no criativo, por exemplo, não são gerados drops normais. Plantas com mais de um bloco também podem perder partes que dependem do bloco quebrado.

## Extensões e teleporte defensivo

Quando o cronômetro do Blackfire termina, o mod procura carne podre no inventário. Se encontrar, remove uma unidade sem reproduzir a animação de comer e acrescenta `rotten_flesh_extension_seconds` à duração. O processo pode se repetir enquanto houver carne podre.

Enquanto Blackfire estiver ativo, se uma entidade viva causar dano ao jogador e houver uma pérola do End no inventário, o mod tenta teleportá-lo para trás do atacante, seguindo a direção para a qual ele olha. Quando o teleporte é realizado, uma pérola é removida e o dano recebido é cancelado. Se o teleporte falhar, a pérola não é consumida e o dano continua. A opção `ender_pearl_escape_enabled` controla essa mecânica. Para ver os motivos e resultados no console, use `/debug fogo`; veja [Debugs.md](Debugs.md).
