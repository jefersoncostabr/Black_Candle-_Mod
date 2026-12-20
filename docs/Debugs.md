# Debugs

Este documento reúne os debugs disponíveis no mod, como ativá-los e o que cada um exibe. Os debugs observam as mecânicas; ativá-los não é necessário para que funcionem.

## Debug Blackfire

Ative ou desative o painel de estado no canto superior direito com:

```text
/debug fogo
```

O comando alterna o painel e os diagnósticos no console do servidor para o jogador que o executou. Precisa ser usado dentro do jogo por um jogador, não pelo console dedicado do servidor. O painel e os diagnósticos começam desligados e voltam a desligar quando o jogador sai.

O painel mostra o estado do efeito, as ações de **Pulo** e **Agachar** recebidas pelo jogo e o nível de fome. O comando não ativa nem desativa o Blackfire.

### Console de diagnóstico na tela

Ative ou desative o console separado no lado direito com:

```text
/debug blackfire
```

Ele mostra os oito eventos mais recentes das mecânicas. Logo abaixo há um segundo painel vermelho, **CONSOLE BLACKFIRE | ERROS**, que mantém os cinco erros mais recentes; sem falhas, mostra “Sem erros registrados”. O console do servidor e `latest.log` também recebem as linhas com o prefixo `[BlackfireDebug]`.

### Testes manuais das mecânicas

Os comandos abaixo abrem o console na tela automaticamente e podem ser usados mesmo sem Blackfire ativo, mas exigem que o jogador tenha desbloqueado Blackfire comendo carne podre à noite.

```text
/debug blackfire testar carne
```

Consome uma carne podre e acrescenta ao tempo restante os segundos configurados em `rotten_flesh_extension_seconds`. Se Blackfire não estiver ativo, o teste inicia um efeito temporário com essa duração. Assim é possível verificar o item e a extensão sem esperar o cronômetro acabar.

```text
/debug blackfire testar teleporte
```

Procura uma entidade viva em até 8 blocos e simula um ataque de 1 ponto pelo evento real de dano. Se Blackfire não estiver ativo, o teste cria um estado temporário durante o ataque. Com uma pérola no inventário, um teleporte bem-sucedido consome a pérola e cancela o dano. Se faltar alvo ou pérola, o comando não aplica o ataque. Se o teleporte falhar, o ataque simulado pode causar 1 ponto de dano.

Com ambos os debugs desligados, a mecânica continua funcionando normalmente e as mensagens de diagnóstico ficam ocultas.

O painel e os consoles não ativam nem desativam as mecânicas automáticas. Carne podre e pérola são processadas pelo estado real do Blackfire; somente os comandos com `testar` simulam ações e consomem itens como descrito acima.

Consulte [Efeito Black Fire.md](Efeito%20Black%20Fire.md) para a sequência atual e [o JSON da mecânica](../src/main/resources/blackfire.json) para configurar duração e tempo agachado.

## Debug do surgimento de zumbis

Ative ou desative com:

```text
/debug zumbis
```

Esse comando alterna o debug global no servidor. Jogadores vivos e não espectadores dentro do raio de ativação da vela recebem mensagens no chat. O estado começa desligado e volta a desligar quando o servidor reinicia.

Com o debug ativo, são exibidas mensagens sobre detecção de vela preta acesa, início do intervalo entre tentativas, posições de surgimento válidas ou rejeitadas e falha ao adicionar o zumbi ao mundo. Quando um zumbi surge, aparece `Apareceu o zumbi: Black Candle` no action bar e uma mensagem no chat com as coordenadas.

O console do servidor e `latest.log` também recebem linhas com o prefixo `[ZombieSpawnDebug]`, incluindo verificações, velas detectadas, estado da gamerule, contagens da busca e resultado do spawn. Com o debug desligado, essas mensagens ficam ocultas, mas a mecânica continua funcionando. Erros ao carregar a configuração continuam registrados como erros.

Os raios e intervalos são definidos em `src/main/resources/zombie_spawn.json`. Consulte [spawn-zumbi-vela-preta.md](spawn-zumbi-vela-preta.md) para todos os campos e regras de surgimento.
