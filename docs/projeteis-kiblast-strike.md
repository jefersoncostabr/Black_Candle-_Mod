# Projéteis: Ki Blast e Strike

Este documento explica como funcionam os projéteis **Ki Blast** e **Strike**, quais valores cada forma aplica e como eles diferem entre si. Ele não altera regras do jogo, apenas registra o comportamento atual para consulta dos jogadores.

## Os itens e os projéteis

- **Ki Blast** é lançado pelo item `ki_blast_3d` (exibido como "Kiblast"). É uma esfera que viaja sem gravidade e some após um tempo se não atingir nada.
- **Strike** é lançado pelo item `strike`. O código do Strike é uma extensão direta do Ki Blast: ele herda todo o comportamento e apenas ajusta alguns valores.

Quando o jogador segura o botão de uso, o projétil é disparado na direção do olhar. A forma ativa no momento do disparo (sem transformação, Blackfire ou Blackfire 2) define o dano, o empurrão e o raio de explosão.

## Impacto direto versus dano de área

Há dois tipos de efeito quando o projétil chega ao alvo:

1. **Impacto direto** — acontece quando o projétil encosta diretamente em uma entidade viva (jogador, mob, etc.). Só essa entidade recebe o **dano direto**.
2. **Dano de área** — acontece na explosão que ocorre no ponto de impacto. Todas as entidades vivas dentro da área da explosão recebem o **dano de área**, exceto o jogador que lançou o projétil.

A entidade atingida diretamente recebe o dano direto **e não** recebe também o dano de área: o código aplica um ou outro, nunca ambos ao mesmo alvo. Qualquer outra entidade dentro da área recebe apenas o dano de área.

## Área da explosão

A área da explosão é uma **esfera** imaginária centrada no ponto de impacto, definida pelo **raio** da explosão. Entidades dentro dessa esfera recebem dano; entidades fora dela não. O raio mede a distância a partir do centro do impacto em todas as direções, incluindo para cima e para baixo.

## Margem de acerto

A **margem de acerto** é uma tolerância usada para decidir se o projétil "encostou" em uma entidade. Quanto maior a margem, mais fácil é acertar entidade pequena, porque o projétil é considerado como tendo atingido o alvo mesmo passando um pouco perto dela.

- Ki Blast: margem de **1.0F**
- Strike: margem de **2.0F**

A margem é diferente da área de explosão: a margem serve apenas para detectar o impacto direto, enquanto a área de explosão define quem recebe o dano de área após o impacto.

## Strike versus Ki Blast

O Strike é mais forte que o Ki Blast nas mesmas condições:

- O **dano direto** do Strike é o **dobro** do dano direto do Ki Blast.
- O **dano de área** do Strike é o **dobro** do dano de área do Ki Blast.
- O **raio** da explosão do Strike é o **dobro** do raio do Ki Blast.
- O **empurrão** do Strike tem valores próprios, maiores que os do Ki Blast.
- A **margem de acerto** do Strike (2.0F) é o dobro da do Ki Blast (1.0F).

## Valores atuais por forma

A tabela abaixo lista os valores usados pelo código, separados por forma de transformação. "Não transformado" significa que o jogador não está em Blackfire nem Blackfire 2.

### Ki Blast (margem de acerto: 1.0F)

| Forma | Dano direto | Dano de área | Empurrão | Raio da explosão |
|-------|-------------|--------------|----------|------------------|
| Não transformado | 19.6 | 7.84 | 0.42 | 2.0 |
| Blackfire | 22.4 | 9.8 | 0.70 | 2.5 |
| Blackfire 2 | 25.2 | 11.76 | 1.12 | 3.0 |

### Strike (margem de acerto: 2.0F)

| Forma | Dano direto | Dano de área | Empurrão | Raio da explosão |
|-------|-------------|--------------|----------|------------------|
| Não transformado | 39.2 | 15.68 | 1.4 | 4.0 |
| Blackfire | 44.8 | 19.6 | 2.1 | 5.0 |
| Blackfire 2 | 50.4 | 23.52 | 2.8 | 6.0 |

O empurrão afasta o alvo do ponto de impacto. Valores maiores de empurrão arremessam a entidade mais longe.

## Valores originais (para comparação)

Antes da última atualização, os projéteis usavam os valores abaixo. Eles são mantidos aqui apenas como referência histórica; não estão mais em uso.

### Ki Blast (antes — margem era 0.6F)

| Forma | Dano direto | Dano de área | Empurrão | Raio da explosão |
|-------|-------------|--------------|----------|------------------|
| Não transformado | 14 | 4 | 0.30 | 2.0 |
| Blackfire | 16 | 5 | 0.50 | 2.5 |
| Blackfire 2 | 18 | 6 | 0.80 | 3.0 |

### Strike (antes — margem era 1.5F)

| Forma | Dano direto | Dano de área | Empurrão | Raio da explosão |
|-------|-------------|--------------|----------|------------------|
| Não transformado | 28 | 8 | 1.0 | 4.0 |
| Blackfire | 32 | 10 | 1.5 | 5.0 |
| Blackfire 2 | 36 | 12 | 2.0 | 6.0 |

O dano direto e o empurrão tiveram uma evolução de 40%, seguida por uma nova evolução de 40% no dano de área, resultando nos valores atuais.

## Como a forma afeta o disparo

A forma é lida no momento em que o projétil é criado. Se o jogador mudar de forma depois de disparar (por exemplo, ativar Blackfire enquanto o projétil já está no ar), o projétil em voo mantém os valores da forma em que foi lançado. Apenas projéteis disparados depois da mudança usam os novos valores.

## Links relacionados

- [Efeito Black Fire.md](Efeito%20Black%20Fire.md) — explica como ativar Blackfire e Blackfire 2, formas que alteram o dano dos projéteis.
- [livro-tutorial.md](livro-tutorial.md) — guia geral do mod, incluindo entrega do livro tutorial ao jogador.
