# Análise de performance e organização

## Resumo

O mod é compacto — cerca de 41 classes Java, 3.729 linhas e um JAR de
aproximadamente 0,2 MB —, mas alguns sistemas executam operações cujo custo
cresce rapidamente com a quantidade de jogadores.

Vale a pena otimizar os sistemas de execução periódica e reorganizar o código
gradualmente. Não é recomendável reescrever todo o projeto de uma vez.

## Performance

### 1. Varredura de velas — prioridade alta

O surgimento de zumbis verificava todas as posições de um volume esférico
ao redor de cada jogador. Com o raio configurado de 48 blocos, isso representa
aproximadamente 462.781 posições por jogador em cada ciclo.

Com dez jogadores próximos, são potencialmente cerca de 4,6 milhões de
consultas de blocos por ciclo.

Melhorias recomendadas:

- manter velas conhecidas por chunk ou seção;
- atualizar o registro ao colocar, remover ou alterar uma vela;
- verificar somente chunks novos ou modificados;
- deduplicar áreas sobrepostas de jogadores;
- usar uma varredura inicial limitada para descobrir velas antigas no mundo.

### 2. Busca de posições para spawn — implementada
okokok

### 3. Manutenção do Blackfire — implementada
okokok

### 4. Chefes Blackfire — prioridade média

A cada 10 ticks, o sistema procura entidades num raio de 128 blocos ao redor
de cada jogador.

Melhorias recomendadas:

- manter um conjunto de chefes ativos;
- atualizar diretamente esse conjunto;
- evitar a busca espacial quando não houver chefes relevantes;
- separar surgimento noturno da manutenção dos chefes.

### 5. Receitas condicionais — prioridade baixa/média

As verificações percorrem o conjunto global de receitas ao usar a bancada e
ao retirar resultados do alto-forno. O custo atual deve ser pequeno porque há
poucas receitas condicionais, mas cresce em pacotes com muitos mods.

Melhorias recomendadas:

- indexar apenas receitas condicionais;
- indexar resultados condicionais;
- evitar criar entradas temporárias de forma repetida.

### 6. Renderização

O código visual não apresenta pesquisas globais e processa somente entidades
afetadas. Sprites e animações são preparados no carregamento de recursos.

Não há motivo imediato para priorizar otimização do cliente.

## Organização

Pontos positivos atuais:

- regra de horário e vela centralizada em `BlackCandleConditions`;
- configurações de receitas externas ao Java;
- validação das configurações durante a build;
- fluxo de receitas documentado;
- código cliente e mixins separados por função.

Classes que concentram responsabilidades demais:

- `KiFire.java`, com cerca de 509 linhas;
- `BlackCandleZombieSpawner.java`, com cerca de 368 linhas;
- `BlackCandleCrafting.java`, com cerca de 339 linhas.

Uma futura estrutura por domínio pode seguir este formato:

```text
features/
  blackfire/
    server/
    client/
    config/
    network/
    debug/
  zombie_spawner/
  conditional_recipes/
    crafting/
    blasting/
  hope_breaker/
core/
```

Elementos controlados pelo MCreator não devem ser movidos sem antes avaliar
como o gerador reagirá à mudança.

## Ordem recomendada

1. Otimizar a varredura de velas.
2. Manter a busca amostrada de posições de spawn.
3. Extrair configurações e regras do surgimento de zumbis.
4. Indexar receitas condicionais.
5. Dividir `KiFire` em componentes menores.
6. Adicionar testes para condições, configurações e receitas.

## Testes e build

O projeto ainda não possui testes automatizados. Antes de uma reorganização
mais ampla, devem ser criados testes para retirada de resultados
condicionais, seleção determinística de receitas e regras de horário.

A build também copia automaticamente o JAR para uma pasta específica da
máquina do desenvolvedor. Essa cópia deveria ser opcional, controlada por uma
propriedade de build, para facilitar CI e uso em outros computadores.

