# Surgimento de zumbis pela vela preta

Veja [Debugs](Debugs.md) para ativar as mensagens de diagnóstico no jogo e no log do servidor.

A vela preta vanilla acesa pode gerar zumbis perto dela. A mecânica e seus valores são carregados de `src/main/resources/zombie_spawn.json`, incluído no JAR do mod. Não há tela nem arquivo de configuração editável dentro do jogo.

## Configuração empacotada

O arquivo inicial é:

```json
{
  "scan_interval_seconds": 60,
  "spawn_interval_seconds": 60,
  "player_activation_radius": 48,
  "spawn_search_radius": 14,
  "zombies_per_attempt": 5,
  "max_light_level": 7
}
```

- `scan_interval_seconds`: intervalo entre verificações perto dos jogadores, de 1 a 60 segundos. Com `60`, uma vela colocada ou acesa pode levar até um minuto para ser detectada.
- `spawn_interval_seconds`: intervalo mínimo entre tentativas da mesma vela, de 1 a 86400 segundos.
- `player_activation_radius`: distância máxima entre jogador e vela acesa, de 1 a 64 blocos.
- `spawn_search_radius`: distância máxima entre vela e posição candidata, de 1 a 16 blocos. A busca amostra posições dentro da esfera e para ao encontrar locais suficientes para `zombies_per_attempt`; o orçamento máximo é de 128 tentativas por zumbi.
- `zombies_per_attempt`: quantidade máxima gerada por tentativa, de 1 a 6.
- `max_light_level`: nível máximo de luz local permitido na posição de spawn, de 0 a 15.

As distâncias são verificadas em três dimensões. O intervalo da vela começa quando a tentativa é feita, mesmo que nenhuma posição seja válida. Depois do intervalo mínimo, a próxima tentativa ocorre em uma verificação posterior, conforme `scan_interval_seconds`.

## Regras de surgimento

- Somente o servidor verifica e gera entidades.
- A vela precisa ser a vela preta vanilla e estar acesa.
- É necessário haver um jogador vivo e não espectador dentro do raio de ativação.
- A posição candidata exige luz local igual ou inferior a `max_light_level`, suporte e espaço livre. A gamerule de surgimento de mobs continua sendo respeitada.
- A busca é limitada e não percorre mais todo o volume do raio configurado. Quando o ambiente tem poucos locais válidos, a tentativa pode gerar menos zumbis que o máximo, mesmo que exista uma posição válida fora da amostra.
- Cada posição de vela tem seu próprio intervalo. Jogadores próximos não duplicam a tentativa.
- As mensagens de diagnóstico, incluindo a mensagem no action bar quando um zumbi surge, só aparecem quando `/debug zumbis` está ativado.

Edite o JSON no código-fonte e gere uma nova build para incluir os valores no JAR. O mod não recarrega esse arquivo em jogo. Valores ausentes, inválidos ou fora dos limites desabilitam essa mecânica e são registrados no log como erro.
