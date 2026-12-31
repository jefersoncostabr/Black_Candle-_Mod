# Receitas da bancada Canddle

As receitas da bancada Canddle ficam em `src/main/resources/bancada_canddle_recipes.json`. Cada entrada usa:

```json
{
  "input": "minecraft:skeleton_skull",
  "result": "minecraft:wither_skeleton_skull",
  "time": 200
}
```

Use IDs de itens válidos. `count` é opcional e vale `1` quando omitido; `time` é o tempo de processamento em ticks. Para incluir uma receita, copie uma entrada e troque o ingrediente e o resultado. O slot 0 continua usando carne podre como combustível; ingrediente fica no slot 2 e resultado no slot 1. Gere uma nova build para aplicar o JSON.

Na bancada, carvão (`minecraft:coal`) ou carvão vegetal (`minecraft:charcoal`) processa 1 Kiblast; pólvora (`minecraft:gunpowder`) processa 2 Kiblast. A carne podre continua no slot de combustível; cada receita de Kiblast leva 100 ticks.

As receitas vanilla e as listas `conditional_crafting_recipes.json` e `conditional_blasting_recipes.json` não controlam esta bancada.
