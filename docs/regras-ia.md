# Regras do workspace para desenvolvimento com IA

## Condicao da vela preta

Receitas condicionais deste mod so podem ser processadas quando:

- e noite no ciclo do Overworld: `Math.floorMod(level.getOverworldClockTime(), 24000L)` entre `13000` (inclusive) e `23000` (exclusive);
- existe uma vela preta diretamente acima da bancada/estacao;
- a vela esta acesa, verificada por `BlockStateProperties.LIT`.

A regra compartilhada esta em `src/main/java/net/mcreator/whitherskull/BlackCandleConditions.java`. Use-a em vez de duplicar a verificacao de horario e vela. O horario e o relogio do Overworld mesmo quando a estacao esta em outra dimensao.

## Implementacoes atuais

- A mesa de crafting usa `BlackCandleCrafting.java` para receitas condicionais shaped e shapeless.
- A conversao de cranio de esqueleto para cranio de Wither e uma receita blasting com o serializador personalizado `black_candle:conditional_blasting`, processada no alto-forno vanilla.
- `ConditionalBlastingRecipe.java` recebe o contexto da estacao durante o processamento. Os mixins em `src/main/java/net/mcreator/whitherskull/mixin/` fornecem esse contexto ao alto-forno vanilla e protegem a retirada no menu e na automacao.
- `BlastFurnaceConditions.java` valida a estacao e a retirada do resultado, reutilizando a condicao compartilhada de horario e vela.
- A condicao tambem precisa ser aplicada ao retirar o resultado, inclusive por menus e automacao; nao proteja apenas o inicio do processamento.

## Ao adicionar ou alterar receitas

- A existencia do helper nao aplica a regra automaticamente: conecte cada nova receita ao menu/estacao condicional correspondente.
- A configuracao de build do mod fica em `mcreator.gradle`, que e aplicado por `build.gradle`. Ela valida `zombie_spawn.json` e converte as receitas condicionais; nao mova esse codigo para `build.gradle`.
- Receitas de crafting sao criadas normalmente no MCreator e selecionadas por ID em `src/main/resources/conditional_crafting_recipes.json`. A tarefa `processResources` converte as receitas selecionadas para os serializadores condicionais na build, sem alterar o arquivo gerado pelo MCreator.
- Consulte `docs/receitas-crafting-condicionais.md` ao alterar esse fluxo. Preserve a validacao na retirada e a selecao deterministica quando varias receitas condicionais corresponderem.
- Receitas de blasting sao criadas normalmente no MCreator e selecionadas por ID em `src/main/resources/conditional_blasting_recipes.json`. A tarefa `processResources` converte as receitas selecionadas para `black_candle:conditional_blasting` na build, sem alterar o arquivo gerado pelo MCreator.
- Nao troque o tipo das receitas selecionadas no JAR por `minecraft:blasting`, nem contorne a validacao da lista: isso permitiria processamento sem verificar a estacao.
- Consulte `docs/receitas-blasting-condicionais.md` ao alterar esse fluxo.
- Valide alteracoes Java com `.\gradlew.bat build`.
- Se a build falhar ao validar `zombie_spawn.json` ou uma receita condicional, corrija a configuracao antes de instalar o JAR.
