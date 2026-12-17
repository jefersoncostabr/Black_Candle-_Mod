# Receitas condicionais da bancada

## Criar uma receita

1. No MCreator, crie e salve uma receita de crafting com formato (shaped) ou sem formato (shapeless).
2. Identifique o namespace e o nome do arquivo gerado em `src/main/resources/data/<namespace>/recipe/`. Por exemplo, `nether_star_rcp.json` no namespace `black_candle` tem ID `black_candle:nether_star_rcp`. Esse ID identifica a receita, nao o item produzido.
3. Adicione o ID ao array `recipes` em `src/main/resources/conditional_crafting_recipes.json`:

   ```json
   {
     "recipes": [
       "black_candle:nether_star_rcp",
       "black_candle:outra_receita"
     ]
   }
   ```

   `outra_receita` e apenas um exemplo: crie a receita antes de adiciona-la. Separe os IDs por virgulas, sem virgula depois do ultimo.
4. Gere uma nova build no MCreator ou execute `.\gradlew.bat build` e substitua o JAR pelo arquivo gerado em `build/libs/`.

Nao e necessario editar o JSON da receita nem alterar Java para cada nova receita. A lista contem somente IDs, nao pares de item e receita. Uma alteracao na lista exige uma nova build.

## Regras

As receitas listadas funcionam na bancada de crafting vanilla somente entre os ticks 13000 e 22999 do ciclo do Overworld, com uma vela preta acesa diretamente acima da bancada. A condicao tambem e verificada ao retirar o resultado, inclusive com shift-click. Receitas nao listadas continuam normais.

Receitas condicionais nao funcionam na grade do inventario nem no crafter automatico, pois essas estacoes nao fornecem a posicao da bancada ao verificador. Se varias receitas condicionais corresponderem aos mesmos ingredientes, a bancada seleciona a primeira por ordem alfabetica de ID. Uma receita condicional correspondente tem prioridade sobre uma receita normal enquanto a condicao estiver satisfeita.

A lista seleciona receitas, nao todas as maneiras de obter seus resultados. Uma outra receita com ingredientes ou resultados equivalentes, inclusive de outro mod ou datapack, nao e automaticamente condicional.

O ID do mod mudou de `whither_skull` para `black_candle`. Referencias externas e receitas desbloqueadas com o ID antigo nao sao migradas automaticamente; faca backup dos mundos e atualize datapacks e configuracoes que usem os IDs antigos.

## Detalhes da build

- O MCreator gera receitas normais `minecraft:crafting_shaped` ou `minecraft:crafting_shapeless`. `processResources` altera somente a copia empacotada das receitas listadas para o serializador condicional correspondente.
- A receita existente `black_candle:nether_star_rcp` ja esta na lista. Para deixa-la normal, remova seu ID e gere outra build.
- IDs inexistentes, duplicados, invalidos ou de receitas que nao sejam crafting shaped ou shapeless fazem a build falhar. Somente arquivos de receita presentes nos recursos deste mod podem ser listados.
- Se o MCreator regenerar `build.gradle`, confira se a configuracao de `processResources` para `conditional_crafting_recipes.json` foi preservada antes de gerar o mod. Sem ela, receitas vanilla na origem podem ser empacotadas sem restricao.
- Um datapack que substitua uma receita condicional por uma receita vanilla pode contornar a restricao.
- Para alto-forno, use a lista e o fluxo descritos em `docs/receitas-blasting-condicionais.md`.
