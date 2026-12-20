# Advancements do mod

Este documento lista os doze advancements definidos em `src/main/resources/data/black_candle/advancement/` e resume seus gatilhos e recompensas.

## Progressão da vela preta

| ID | Nome exibido | Como é concedido | Observações |
|---|---|---|---|
| `black_candle:place_black_candle` | “Light this and see what happens” | Colocar uma vela preta apagada. | É o advancement inicial da progressão do mod. |
| `black_candle:black_candle_mod` | “Black Candle Mod” | Usar um item em um bloco de vela preta acesa. | É filho de `place_black_candle` e pai dos dois advancements de bancada. O gatilho atual é `item_used_on_block` em uma vela acesa; ele não verifica especificamente qual item foi usado. |
| `black_candle:evil_furnace` | “Evil Furnace” | Retirar do alto-forno o resultado de uma receita de blasting condicional do mod enquanto é noite e há uma vela preta acesa diretamente acima. | A retirada pode ser normal ou shift-click pelo menu. O código verifica a receita, a estação, o horário e a vela antes de conceder. |
| `black_candle:evil_crafting` | “Evil Crafting” | Retirar o resultado de uma receita condicional do mod na bancada enquanto é noite e há uma vela preta acesa diretamente acima. | O código concede após a retirada válida do resultado; receitas comuns não contam. |

`evil_furnace` e `evil_crafting` são filhos de `black_candle:black_candle_mod`. Ambos aparecem como tarefas não ocultas. Seus JSONs usam `minecraft:impossible` como critério marcador; o mod concede esse critério pelo código somente depois de validar a retirada e as condições da mecânica.

## Progressão do Blackfire

| ID | Nome exibido | Como é concedido |
|---|---|---|
| `black_candle:blackfire_unlocked` | A Taste of Darkness | Comer carne podre à noite, conforme o relógio do Overworld; libera Blackfire para o jogador. |
| `black_candle:blackfire_activated` | The Flame Within | Ativar Blackfire pela sequência de ações com a vela preta na mão secundária. |
| `black_candle:blackfire_extended` | Feed the Darkness | Prolongar Blackfire com carne podre quando o tempo terminar. |
| `black_candle:blackfire_escape` | Now You See Me... | Usar uma pérola do End para escapar de um ataque enquanto Blackfire estiver ativo. |

As conquistas de extensão e escape são filhas de `blackfire_activated`, que é filha de `blackfire_unlocked`. O desbloqueio é filho de `place_black_candle` e não exige vela no momento de comer. O servidor concede cada uma quando a ação correspondente é concluída; as tentativas sem sucesso não contam. O teste de teleporte do comando de debug também pode conceder a conquista de escape se o teleporte for bem-sucedido.

## Advancements de receitas

Estes quatro arquivos não definem título, descrição ou ícone próprios; são advancements internos usados para desbloquear receitas. Cada um tem `minecraft:recipes/root` como pai e usa um único grupo de requisitos, no qual basta satisfazer um dos critérios listados: já ter a receita desbloqueada ou obter o ingrediente indicado. Ao ser concedido, o advancement também recompensa o jogador com o desbloqueio da receita correspondente.

| ID | Receita desbloqueada | Ingrediente alternativo do critério |
|---|---|---|
| `black_candle:recipes/whitherskullrcp` | Receita de crânio de Wither definida pelo mod | `minecraft:skeleton_skull` |
| `black_candle:recipes/star` | Receita de estrela do Nether definida pelo mod | `minecraft:wither_skeleton_skull` |
| `black_candle:recipes/end_crystal_rcp` | Receita de cristal do End definida pelo mod | `minecraft:ender_eye` |
| `black_candle:recipes/ender_pearl_rcp` | Receita de pérola do End definida pelo mod | `minecraft:slime_ball` |

## Traduções

Os nomes e as descrições das conquistas estão disponíveis em inglês.
