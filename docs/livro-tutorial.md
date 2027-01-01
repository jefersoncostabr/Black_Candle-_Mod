# Livro tutorial

O livro usa a textura vanilla de livro, brilho de encantamento e a interface de
leitura vanilla. Cada jogador o recebe uma vez ao possuir uma bancada de
trabalho ou vela preta no inventário, ou ao interagir com um desses blocos.
Se o inventário estiver cheio, o livro é deixado no chão. A entrega continua
registrada após morte e reconexão. O livro também está na aba criativa de
ferramentas e utilidades.

O conteúdo está em `src/main/resources/tutorial_book.json`: `title`, `author`
e `pages` (lista ordenada de textos). Use `\n` para quebras de linha e teste
as páginas no jogo, pois textos longos podem ultrapassar a área visível.
O arquivo é incluído no JAR; alterações exigem reconstruir o mod e usar a
mesma versão no cliente e no servidor. As páginas atuais estão em português.

As listas e a disposição dos ingredientes são textos manuais: atualize o livro
quando as receitas condicionais ou a receita da Hope Breaker mudarem.

Os projéteis **Ki Blast** e **Strike** não têm páginas próprias no livro tutorial. Seus valores por forma (dano direto, dano de área, empurrão, raio e margem de acerto) estão documentados em [projeteis-kiblast-strike.md](projeteis-kiblast-strike.md).
