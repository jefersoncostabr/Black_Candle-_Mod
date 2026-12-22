# Blackfire

## Desbloqueio

Cada jogador precisa comer carne podre à noite para receber a conquista **A Taste of Darkness** e desbloquear Blackfire. A noite segue o relógio do Overworld, dos ticks `13000` (inclusive) a `23000` (exclusive), mesmo em outras dimensões. A carne deve ser comida normalmente; a carne consumida automaticamente para prolongar o fogo não conta. Comer durante o dia não desbloqueia a mecânica.

O desbloqueio é salvo no progresso de conquistas do jogador e não exige uma vela no momento de comer. Jogadores de mundos existentes também precisam obter essa conquista; conquistas antigas de Blackfire não substituem o desbloqueio. Após desbloquear, é possível usar Blackfire a qualquer horário, seguindo as exigências normais abaixo.

## Ativação atual por ações

A mecânica lê as ações de jogo recebidas pelo servidor, sem consultar diretamente os botões:

1. Acione **Pulo** enquanto estiver no ar.
2. Comece a **Agachar** e mantenha essa ação por `crouch_hold_ticks` ticks.
3. Solte **Agachar** e fique de pé. Nesse momento o fogo ativa e começa a contagem de `fire_duration_seconds`.

Mantenha uma vela preta vanilla na mão esquerda durante toda a sequência e enquanto Blackfire estiver ativo. Se soltar Agachar antes do tempo ou tirar a vela do offhand, a sequência é cancelada; se tirar a vela durante o efeito, Blackfire termina imediatamente. O efeito exibe a animação de fogo do Minecraft e reproduz o crepitar periodicamente. O fogo visual não causa dano, e o dano do tipo `ON_FIRE` é cancelado enquanto Blackfire estiver ativo; outras fontes de dano não são bloqueadas automaticamente. Água ou chuva apagam o efeito. Abrir uma tela ou perder o foco não substitui as ações de jogo dessa sequência.

O Blackfire usa as texturas de fogo carregadas pelo Minecraft em um atlas separado, com 1 tick por quadro, em primeira e terceira pessoa. As animações do fogo comum e do fogo das almas no atlas de blocos permanecem inalteradas. O mod preserva a opção de interpolação das texturas.

## Controle

O servidor detecta as ações **Pulo** e **Agachar** enviadas pelo jogo. Para usar um controle, o mod de controle precisa encaminhar esses comandos de jogo; não é necessário mapear a sequência a uma tecla específica deste mod.

## Configuração

Edite `src/main/resources/blackfire.json` e gere uma nova build do mod. Os valores são lidos ao iniciar; um JAR já construído mantém a configuração empacotada nele.

- `fire_duration_seconds`: duração do fogo depois de ficar de pé, em segundos (de 1 a 3600).
- `activation_exhaustion`: exaustão cobrada no instante em que Blackfire ativa (de `0.0` a `40.0`; padrão: `1.0`). A ativação é bloqueada se o jogador estiver com zero pontos de fome.
- `rotten_flesh_extension_seconds`: segundos adicionados ao Blackfire quando o tempo termina e uma carne podre é consumida do inventário (de `0` a `3600`; padrão: `5`). O valor `0` desativa essa extensão. A carne desaparece sem ser comida; uma unidade é usada por extensão.
- `ender_pearl_escape_enabled`: ativa a tentativa de teleporte defensivo ao receber dano de uma entidade viva enquanto Blackfire estiver ativo (padrão: `true`). Uma pérola do End do inventário é consumida quando o teleporte é realizado.
- `ender_pearl_escape_extra_distance_blocks`: espaço adicional entre o jogador e o atacante no teleporte para trás dele (de `0.0` a `10.0`; padrão: `0.5`). A distância base também considera a largura dos dois personagens.
- `crouch_hold_ticks`: tempo que deve permanecer agachado (de 1 a 1200 ticks; 20 ticks equivalem a um segundo).
- `auto_sprint`: mantém a corrida ativada enquanto o fogo estiver ativo (padrão: `true`).
- `sprint_speed_bonus`: bônus multiplicativo adicional da velocidade base de movimento durante o fogo, de `0.0` a `2.0`; `0.4` significa +40%. Enquanto Blackfire estiver ativo, cada custo normal de exaustão é multiplicado por `1 + bônus`: com `0.4`, o custo total fica em `1.4×` o normal. Isso acompanha proporcionalmente a exaustão normal de corrida, pulos e ataques; não adiciona uma quantidade fixa por ação.
- `jump_height_bonus_blocks`: altura adicional do pulo em blocos enquanto Blackfire estiver ativo (de `0.0` a `10.0`; padrão: `1.0`).
- `knockback_bonus_levels`: níveis de knockback somados aos ataques enquanto Blackfire estiver ativo, inclusive desarmado (de `0` a `10`; padrão: `1`). O valor soma ao knockback da arma.
- `fire_visual_scale`: escala visual das chamas em terceira pessoa (de `0.1` a `3.0`; padrão: `1.3`). A altura usa o valor configurado e a largura usa seu quadrado, para realçar as laterais: com `1.3`, a altura é `1.3×` e a largura `1.69×` o tamanho original. Use `1.0` para o tamanho original.
- `fire_first_person_scale`: escala visual das chamas em primeira pessoa (de `0.1` a `3.0`; padrão: `0.8`, ou 80% do tamanho original). Use `1.0` para o tamanho original.

- Durante Blackfire, o jogador recebe o equivalente a **Queda Suave I**. Esse nível é somado à proteção contra queda que ele já tiver; sem proteção, o total é nível I.
- `jump_presses_to_activate` e `jump_hold_ticks`: opções antigas mantidas enquanto o código legado aguarda remoção; não afetam a ativação atual.

Essas opções visuais não alteram os efeitos do Blackfire nem o fogo normal. Se alguma estiver ausente ou inválida, somente ela volta ao padrão e o problema é registrado no log.

Se o JSON estiver ausente, inválido ou fora dos limites, os valores padrão internos são usados e o problema é registrado no log. Esses valores podem ser diferentes dos configurados no JSON: por exemplo, a duração interna é de 60 segundos e o bônus de velocidade é `0.2`, enquanto o arquivo atual define 20 segundos e `0.4`.

Com menos de 3 pontos de fome, o bônus especial de velocidade e todas as exaustões extras do Blackfire ficam suspensos; os custos normais do Minecraft continuam. A corrida normal continua disponível enquanto o fogo estiver ativo. Ao saltar correndo durante Blackfire, o mod preserva a velocidade horizontal alcançada no chão, inclusive quando a fome está baixa e só a corrida normal está ativa.

## Impulso da Hope Breaker

Com Blackfire ativo e a Hope Breaker na mão, segure e solte o botão de uso enquanto olha pelo menos 5° acima do horizonte. Após a carga normal do tridente, o jogador recebe um impulso equivalente a Correnteza III, sem precisar de água ou do encantamento. Cada impulso consome um ponto de durabilidade e tem intervalo de um segundo.

Se o jogador olhar abaixo desse ângulo ou Blackfire não estiver ativo, a Hope Breaker é lançada normalmente, respeitando Lealdade. A espera do impulso não impede esse lançamento. Correnteza continua indisponível como encantamento para a Hope Breaker.

Após lançar a Hope Breaker, segure uma vela preta na mão esquerda para ver o projétil com um contorno como o da flecha espectral, inclusive através de blocos. O destaque é visível apenas para quem lançou a arma e não exige Blackfire ativo. Ao retirar a vela, o contorno especial desaparece. Como outras entidades, o projétil precisa estar carregado e dentro da distância de renderização.

## Quebra de plantas

Enquanto Blackfire estiver ativo, o jogador quebra automaticamente plantas no nível dos pés em uma área circular de raio 2 blocos, incluindo a posição do jogador e as diagonais próximas. São 13 posições em uma grade de 5×5; as posições fora do raio não são afetadas. O efeito atua mesmo se o jogador estiver parado e não quebra o bloco de terra ou grama sob seus pés.

São atingidas plantas em qualquer estágio, incluindo folhas caídas (`leaf_litter`) em todas as quantidades e orientações, gramas, arbusto vermelho (`red_shrub`), plantações, mudas, flores, cana-de-açúcar, cactos, bambu, abóboras e melancias. As folhas de árvores não são atingidas. As plantas elegíveis estão na tag `black_candle:blackfire_plants`; ela inclui a tag `minecraft:crops` e, quando disponível, `c:crops` para plantações de outros mods.

A quebra usa a mecânica normal do jogador: respeita o modo de jogo, proteções e eventos de quebra, usa a ferramenta da mão principal para os drops e desgaste e reproduz o som de quebra da planta. Assim, os itens dependem das regras normais da planta e da ferramenta; no criativo, por exemplo, não são gerados drops normais. Plantas com mais de um bloco também podem perder partes que dependem do bloco quebrado.

## Extensões e teleporte defensivo

Quando o cronômetro do Blackfire termina, o mod procura carne podre no inventário. Se encontrar, remove uma unidade sem reproduzir a animação de comer e acrescenta `rotten_flesh_extension_seconds` à duração. O processo pode se repetir enquanto houver carne podre.

Enquanto Blackfire estiver ativo, se uma entidade viva causar dano ao jogador e houver uma pérola do End no inventário, o mod tenta teleportá-lo para trás do atacante, seguindo a direção para a qual ele olha. Quando o teleporte é realizado, uma pérola é removida e o dano recebido é cancelado. Se o teleporte falhar, a pérola não é consumida e o dano continua. A opção `ender_pearl_escape_enabled` controla essa mecânica. Para ver os motivos e resultados no console, use `/debug fogo`; veja [Debugs.md](Debugs.md).

## Ativação antiga, atualmente inativa

A sequência antiga era pressionar Pulo várias vezes e segurar o último pressionamento. Ela está desativada no código. `jump_presses_to_activate` e `jump_hold_ticks` permanecem no JSON apenas enquanto esse código legado aguarda remoção.

**Manutenção futura:** remover a implementação antiga em `JumpGesture` e `client/KiFireInput`, o payload legado `KiFire.Input` e as duas opções antigas do JSON quando não forem mais necessários.
