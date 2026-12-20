# Receitas condicionais de alto-forno

## Criar uma receita

1. No MCreator, crie e salve uma receita do tipo **Blasting**. Configure ingrediente, resultado, tempo, experiencia e nome.
2. Descubra o ID da receita a partir do namespace e do nome do arquivo gerado em `src/main/resources/data/<namespace>/recipe/`. Por exemplo, `whitherskullrcp.json` no namespace `black_candle` tem ID `black_candle:whitherskullrcp`.
3. Adicione esse ID ao array `recipes` em `src/main/resources/conditional_blasting_recipes.json`:

   ```json
   {
     "recipes": [
       "black_candle:whitherskullrcp",
       "black_candle:outra_receita"
     ]
   }
   ```

   `outra_receita` e apenas um exemplo: nao o adicione sem criar a receita primeiro.
4. Gere uma nova build no MCreator ou execute `.\gradlew.bat build`. O JAR gerado fica em `build/libs/`.

Nao e necessario editar o JSON da receita gerado pelo MCreator nem alterar Java para cada nova receita. A configuracao e aplicada durante `processResources`; uma alteracao na lista exige nova build e substituicao do JAR.

## Regras

A receita selecionada funciona no alto-forno vanilla somente entre os ticks 13000 e 22999 do ciclo do Overworld, com uma vela preta acesa diretamente acima do alto-forno. A mesma regra e verificada ao retirar o resultado pelo menu ou automacao.

O bloqueio de retirada identifica itens pelo tipo do resultado das receitas condicionais carregadas. Assim, se outra receita produzir o mesmo item em um alto-forno, esse resultado tambem fica sujeito a condicao ao ser retirado.

A lista seleciona receitas, nao todas as maneiras de obter seus resultados. Uma outra receita com ingredientes ou resultados equivalentes, inclusive de outro mod ou datapack, nao e automaticamente condicional.

O ID do mod mudou de `whither_skull` para `black_candle`. Faca backup dos mundos e atualize referencias antigas em datapacks e configuracoes externas.

## Detalhes da build

- O JSON de origem gerado pelo MCreator continua com tipo `minecraft:blasting`. A build altera apenas a copia empacotada para `black_candle:conditional_blasting`.
- As receitas `black_candle:whitherskullrcp` e `black_candle:ender_pearl_rcp` estao na lista atual.
- O processamento fica em `mcreator.gradle`, aplicado por `build.gradle`. Se o MCreator regenerar `build.gradle`, preserve `apply from: 'mcreator.gradle'`.
- IDs devem corresponder a arquivos de receita presentes nos recursos deste mod. IDs inexistentes, duplicados, invalidos ou de receitas que nao sejam blasting fazem a build falhar.
- O tipo personalizado preserva a verificacao de posicao e condicoes. Substituir no JAR a receita condicional por `minecraft:blasting`, inclusive com um datapack, pode contornar a restricao.
- A lista nao configura receitas da mesa de crafting; para elas, consulte `docs/receitas-crafting-condicionais.md`.
