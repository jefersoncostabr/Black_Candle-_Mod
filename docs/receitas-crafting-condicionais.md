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
- A lista atual inclui `black_candle:nether_star_rcp`, `black_candle:end_crystal_rcp`, `black_candle:hope_breaker_rcp` e `black_candle:coracao_obscuro_rcp`. Para deixar uma delas normal, remova seu ID e gere outra build.
- IDs inexistentes, duplicados, invalidos ou de receitas que nao sejam crafting shaped ou shapeless fazem a build falhar. Somente arquivos de receita presentes nos recursos deste mod podem ser listados.
- O processamento fica em `mcreator.gradle`, aplicado por `build.gradle`. Se o MCreator regenerar `build.gradle`, preserve `apply from: 'mcreator.gradle'`; sem essa inclusao, receitas vanilla na origem podem ser empacotadas sem restricao.
- A lista so marca quais receitas devem ser condicionais; ela nao faz a conversao sozinha. A causa de uma falha anterior foi `mcreator.gradle` estar vazio, entao `processResources` deixava `coracao_obscuro_rcp.json` no JAR com `type: minecraft:crafting_shaped`. A versao corrigida converte o tipo empacotado para `black_candle:black_candle_crafting` (ou `black_candle:black_candle_crafting_shapeless`) e valida os IDs e tipos configurados. Se uma receita condicional funcionar sem os requisitos, confira o JSON dentro de `build/libs/*.jar`: uma receita shaped deve usar `black_candle:black_candle_crafting`, e uma shapeless deve usar `black_candle:black_candle_crafting_shapeless`.
- Um datapack que substitua uma receita condicional por uma receita vanilla pode contornar a restricao.
- Para alto-forno, use a lista e o fluxo descritos em `docs/receitas-blasting-condicionais.md`.
