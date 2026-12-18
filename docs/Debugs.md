# Debugs

Este documento reúne os debugs disponíveis no mod, como ativá-los e o que cada um exibe. Os debugs observam as mecânicas; ativá-los não é necessário para que funcionem.

## Debug do fogo Ki

Ative ou desative o painel na sua tela com:

```text
/debug fogo
```

O comando alterna o painel apenas para o jogador que o executou. Precisa ser usado dentro do jogo por um jogador, não pelo console dedicado do servidor. O painel começa desligado e volta a desligar quando o jogador sai.

O painel mostra o estado do efeito, as ações de **Pulo** e **Agachar** recebidas pelo jogo e, em linhas identificadas como **INATIVA**, os valores da sequência antiga de teclado que foi desativada. O comando controla somente a visualização; a ativação atual por ações continua disponível com o painel desligado. Consulte [efeito-ki.md](efeito-ki.md) para a sequência atual e [o JSON da mecânica](../src/main/resources/ki_fire.json) para configurar duração e tempo agachado.

## Debug do surgimento de zumbis

Ative ou desative com:

```text
/debug zumbis
```

Esse comando alterna o debug global no servidor. Jogadores vivos e não espectadores dentro do raio de ativação da vela recebem mensagens no chat. O estado começa desligado e volta a desligar quando o servidor reinicia.

Com o debug ativo, são exibidas mensagens sobre detecção de vela preta acesa, início do intervalo entre tentativas, posições de surgimento válidas ou rejeitadas e falha ao adicionar o zumbi ao mundo. Quando um zumbi surge, aparece `Apareceu o zumbi: Black Candle` no action bar e uma mensagem no chat com as coordenadas.

O console do servidor e `latest.log` também recebem linhas com o prefixo `[ZombieSpawnDebug]`, incluindo verificações, velas detectadas, estado da gamerule, contagens da busca e resultado do spawn. Com o debug desligado, essas mensagens ficam ocultas, mas a mecânica continua funcionando. Erros ao carregar a configuração continuam registrados como erros.

Os raios e intervalos são definidos em `src/main/resources/zombie_spawn.json`. Consulte [spawn-zumbi-vela-preta.md](spawn-zumbi-vela-preta.md) para todos os campos e regras de surgimento.
