# Advancements do mod

Este documento lista os oito advancements definidos em `src/main/resources/data/black_candle/advancement/` e resume seus gatilhos e recompensas.

## Progressão da vela preta

| ID | Nome exibido | Como é concedido | Observações |
|---|---|---|---|
| `black_candle:place_black_candle` | “Light this and see what happens” | Colocar uma vela preta apagada. | É o advancement inicial da progressão do mod. |
| `black_candle:black_candle_mod` | “Black Candle Mod” | Usar um item em um bloco de vela preta acesa. | É filho de `place_black_candle` e pai dos dois advancements de bancada. O gatilho atual é `item_used_on_block` em uma vela acesa; ele não verifica especificamente qual item foi usado. |
| `black_candle:evil_furnace` | “Evil Furnace” | Retirar do alto-forno o resultado de uma receita de blasting condicional do mod enquanto é noite e há uma vela preta acesa diretamente acima. | A retirada pode ser normal ou shift-click pelo menu. O código verifica a receita, a estação, o horário e a vela antes de conceder. |
| `black_candle:evil_crafting` | “Evil Crafting” | Retirar o resultado de uma receita condicional do mod na bancada enquanto é noite e há uma vela preta acesa diretamente acima. | O código concede após a retirada válida do resultado; receitas comuns não contam. |

`evil_furnace` e `evil_crafting` são filhos de `black_candle:black_candle_mod`. Ambos aparecem como tarefas não ocultas. Seus JSONs usam `minecraft:impossible` como critério marcador; o mod concede esse critério pelo código somente depois de validar a retirada e as condições da mecânica.

## Advancements de receitas

Estes quatro arquivos não definem título, descrição ou ícone próprios; são advancements internos usados para desbloquear receitas. Cada um tem `minecraft:recipes/root` como pai e usa um único grupo de requisitos, no qual basta satisfazer um dos critérios listados: já ter a receita desbloqueada ou obter o ingrediente indicado. Ao ser concedido, o advancement também recompensa o jogador com o desbloqueio da receita correspondente.

| ID | Receita desbloqueada | Ingrediente alternativo do critério |
|---|---|---|
| `black_candle:recipes/whitherskullrcp` | Receita de crânio de Wither definida pelo mod | `minecraft:skeleton_skull` |
| `black_candle:recipes/star` | Receita de estrela do Nether definida pelo mod | `minecraft:wither_skeleton_skull` |
| `black_candle:recipes/end_crystal_rcp` | Receita de cristal do End definida pelo mod | `minecraft:ender_eye` |
| `black_candle:recipes/ender_pearl_rcp` | Receita de pérola do End definida pelo mod | `minecraft:slime_ball` |

## Traduções

Os nomes e descrições exibidos estão atualmente definidos apenas em `src/main/resources/assets/black_candle/lang/en_us.json`. Os nomes entre aspas nesta documentação são os textos em inglês desse arquivo.
