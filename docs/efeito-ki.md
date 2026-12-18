# Blackfire

## Ativação atual por ações

A mecânica lê as ações de jogo recebidas pelo servidor, sem consultar diretamente os botões:

1. Acione **Pulo** enquanto estiver no ar.
2. Comece a **Agachar** e mantenha essa ação por `crouch_hold_ticks` ticks.
3. Solte **Agachar** e fique de pé. Nesse momento o fogo ativa e começa a contagem de `fire_duration_seconds`.

Mantenha uma vela preta vanilla na mão esquerda durante toda a sequência. Se soltar Agachar antes do tempo ou tirar a vela do offhand, a sequência é cancelada. Depois que o fogo ativa, a vela pode ser movida; o fogo não causa dano ao jogador e água ou chuva podem apagá-lo como acontece com fogo normal. Abrir uma tela ou perder o foco não substitui as ações de jogo dessa sequência.

## Controle

O servidor detecta as ações **Pulo** e **Agachar** enviadas pelo jogo. Para usar um controle, o mod de controle precisa encaminhar esses comandos de jogo; não é necessário mapear a sequência a uma tecla específica deste mod.

## Configuração

Edite `src/main/resources/ki_fire.json` e gere uma nova build do mod. Os valores são lidos ao iniciar; um JAR já construído mantém a configuração empacotada nele.

- `fire_duration_seconds`: duração do fogo depois de ficar de pé, em segundos (de 1 a 3600).
- `crouch_hold_ticks`: tempo que deve permanecer agachado (de 1 a 1200 ticks; 20 ticks equivalem a um segundo).
- `auto_sprint`: mantém a corrida ativada enquanto o fogo estiver ativo (padrão: `true`).
- `sprint_speed_bonus`: bônus multiplicativo adicional da velocidade base de movimento durante o fogo, de `0.0` a `2.0`; `0.4` significa +40%. O mesmo valor é aplicado como exaustão extra por bloco percorrido enquanto corre (padrão: `0.2`).
- `jump_height_bonus_blocks`: altura adicional do pulo em blocos enquanto Blackfire estiver ativo (de `0.0` a `10.0`; padrão: `1.0`).
- `jump_presses_to_activate` e `jump_hold_ticks`: opções antigas mantidas enquanto o código legado aguarda remoção; não afetam a ativação atual.

Se o JSON estiver ausente, inválido ou fora dos limites, os valores padrão são usados e o problema é registrado no log.

Com menos de 3 pontos de fome, o bônus especial de velocidade e a exaustão extra ficam suspensos. A corrida normal continua disponível enquanto o fogo estiver ativo. Durante um salto iniciado correndo com o bônus especial, o mod preserva a velocidade horizontal alcançada no chão para reduzir a perda de embalo no ar.

## Ativação antiga, atualmente inativa

A sequência antiga era pressionar Pulo várias vezes e segurar o último pressionamento. Ela está desativada no código. `jump_presses_to_activate` e `jump_hold_ticks` permanecem no JSON apenas enquanto esse código legado aguarda remoção.

**Manutenção futura:** remover a implementação antiga em `JumpGesture` e `client/KiFireInput`, o payload legado `KiFire.Input` e as duas opções antigas do JSON quando não forem mais necessários.
