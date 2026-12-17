# Surgimento de zumbis pela vela preta

A vela preta vanilla acesa pode gerar zumbis perto dela. A mecânica e seus valores sao carregados de `src/main/resources/zombie_spawn.json`, um recurso incluido no JAR do mod. Nao ha tela, comando ou arquivo de configuracao editavel dentro do jogo.

## Configuracao empacotada

O arquivo inicial e:

```json
{
  "scan_interval_seconds": 60,
  "spawn_interval_seconds": 60,
  "player_activation_radius": 32,
  "spawn_search_radius": 10,
  "zombies_per_attempt": 6,
  "max_light_level": 3
}
```

- `scan_interval_seconds`: intervalo entre verificacoes perto dos jogadores, de 1 a 60 segundos. Com `60`, uma vela colocada ou acesa pode levar ate um minuto para ser detectada.
- `spawn_interval_seconds`: intervalo minimo entre tentativas da mesma vela, de 1 a 86400 segundos.
- `player_activation_radius`: distancia maxima entre jogador e vela acesa, de 1 a 32 blocos.
- `spawn_search_radius`: distancia maxima entre vela e posicao candidata, de 1 a 16 blocos. O valor atual `10` amplia a area de procura por uma posicao valida.
- `zombies_per_attempt`: quantidade maxima gerada por tentativa, de 1 a 6.
- `max_light_level`: nivel maximo de luz local permitido na posicao de spawn, de 0 a 15. O valor atual `3` permite luz de 0 a 3.

As distancias sao verificadas em tres dimensoes. O intervalo da vela comeca quando a tentativa e feita, mesmo que nenhuma posicao seja valida.

## Regras de surgimento

- Somente o servidor verifica e gera entidades.
- A vela precisa ser a vela preta vanilla e estar acesa.
- E necessario haver um jogador vivo e nao espectador dentro do raio de ativacao.
- A posicao candidata exige luz local igual ou inferior a `max_light_level`, suporte e espaco livre. Jogadores podem ficar perto do spawn; a gamerule de surgimento de mobs continua sendo respeitada.
- Cada posicao da vela tem seu proprio intervalo. Jogadores proximos nao duplicam a tentativa.
- Quando o zumbi e criado, jogadores vivos e nao espectadores dentro do raio de ativacao veem `Apareceu o zumbi: Black Candle` no action bar, acima da barra de itens.

## Alteracoes

Edite o JSON no codigo-fonte e gere uma nova build para incluir os valores no JAR. O mod nao recarrega esse arquivo em jogo; um JAR ja construido continua usando os valores que estavam empacotados nele. Valores ausentes, invalidos ou fora dos limites desabilitam essa mecanica e sao registrados no log; o mod usa o restante dos recursos normalmente.

Durante o diagnostico, jogadores vivos e nao espectadores dentro do raio de ativacao recebem no chat `[Teste Black Candle] Vela preta acesa detectada em ...`. A deteccao tambem aparece se a gamerule de spawn estiver desativada, mas nenhum zumbi sera gerado nesse caso. A verificacao usa o intervalo `scan_interval_seconds`.

Quando comeca o intervalo entre tentativas, o chat informa a posicao da vela e o tempo minimo ate a proxima tentativa. Essa mensagem nao garante o surgimento de um zumbi: a proxima tentativa tambem depende da verificacao periodica e de uma posicao valida.

Em cada tentativa, o chat mostra a quantidade de posicoes validas e rejeitadas por luz, posicionamento, regras, colisao ou chunk descarregado. Se a entidade nao for adicionada ao mundo, uma mensagem informa a posicao da falha.

Quando um zumbi criado pelo mod entra no mundo, os mesmos jogadores tambem recebem `[Teste Black Candle] Zumbi criado pelo mod em ...`, com as coordenadas do spawn.

O mod tambem escreve linhas com o prefixo `[ZombieSpawnDebug]` no console e em `latest.log`, mostrando verificacoes, velas detectadas, motivos de posicoes rejeitadas e spawns concluidos. Essas mensagens sao temporarias e podem ser removidas depois do teste.

Valide a alteracao com `.\gradlew.bat build`.
