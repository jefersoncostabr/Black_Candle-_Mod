# Gerar o mod

## Requisitos

- JDK 25 instalado e disponível no `PATH`.
- Executar os comandos na pasta raiz do projeto, onde estão `gradlew.bat` e `fmine.bat`.

## Abrir o SKlauncher

Para iniciar o SKlauncher instalado no computador, execute na raiz do projeto:

```powershell
.\abrir-sklauncher.bat
```

O script usa o Java incluído na instalação do SKlauncher e valida se o executável e o arquivo `SKlauncher.jar` existem em `%APPDATA%\SKLauncher`.

## Compilar

No PowerShell, execute:

```powershell
.\fmine.bat
.\gradlew.bat build
.\limpar-cache-dashloader.bat
```

O script `fmine.bat` encerra todos os processos `javaw.exe`, incluindo o Minecraft, o SKlauncher e quaisquer outros programas que os usem. Ele não encerra o processo `java.exe` usado pelo VS Code.

Depois, o Gradle compila o mod e executa as verificações da tarefa `build`. O arquivo gerado fica em:

```text
build\libs\black-candle-mod-1.0.jar
```

Ao concluir a build, o projeto também copia o JAR para `%APPDATA%\.minecraft\instances\Flower_ina_Hurricane\mods`, substituindo a versão anterior. Se o Minecraft estiver usando o arquivo, feche-o antes de gerar o mod para permitir a cópia.

Para gerar novamente após alterações, execute o mesmo comando. O wrapper `gradlew.bat` usa a versão do Gradle configurada pelo projeto.

## Limpar o cache do DashLoader

Alterar ou adicionar modelos e texturas pode mudar o atlas de blocos. O
DashLoader guarda esse atlas em cache. Se ele carrega um cache anterior à
alteração, o Minecraft pode mostrar texturas trocadas entre blocos.

Após toda alteração de textura, modelo de bloco, blockstate ou sprite, feche o
Minecraft e execute na raiz do projeto:

```powershell
.\limpar-cache-dashloader.bat
```

Após confirmação, o script exclui somente
`C:\Users\Jeferson\AppData\Roaming\.minecraft\instances\Flower_ina_Hurricane\dashloader-cache`
e seu conteúdo. O DashLoader recria o cache na próxima inicialização.

## Verificar o problema de texturas

Depois de iniciar o jogo com o novo cache, execute na raiz do projeto:

```powershell
.\verificar-texturas-dashloader.bat
```

O verificador lê
`%APPDATA%\.minecraft\instances\Flower_ina_Hurricane\logs\latest.log` e retorna
erro quando encontra os sinais conhecidos de cache inválido:

```text
Sprite ... was not cached last time.
Using fallback on texture stitcher.
```

Essas mensagens confirmam que o DashLoader não incluiu uma textura nova no
cache e usou o caminho de contingência do atlas, que pode trocar as texturas dos
blocos. Nesse caso, feche novamente o Minecraft, limpe o cache e reinicie.

Depois da inicialização, verifique também:

1. o novo bloco e os blocos existentes estão com as texturas corretas no mundo
   e no inventário;
2. o verificador não encontra os dois avisos acima;
3. o DashLoader informa que criou ou carregou o cache novo sem usar fallback;
4. se o problema persistir mesmo com cache limpo, teste uma inicialização sem
   o DashLoader. Se isso corrigir, desative o DashLoader temporariamente e
   preserve o log como evidência.

Durante `processResources`, a build também copia os modelos customizados da
pasta `models` para `assets/black_candle/models/custom` e falha se um modelo de
bloco referenciar um custom model que não foi empacotado. Isso evita gerar um
JAR com textura válida, porém sem geometria.

Para confirmar que não é um arquivo ausente dentro do próprio mod, abra o JAR
gerado e verifique se ele contém, para cada bloco, o blockstate, o modelo, o
modelo customizado quando houver e o PNG referenciado. Um recurso ausente não é
corrigido por limpeza de cache; o arquivo deve ser gerado novamente pelo
MCreator ou corrigido no projeto antes da próxima build.

## Hope Breaker

O código do elemento HopeBreaker está bloqueado no MCreator para preservar suas funções personalizadas de espada, machado e tridente. Alterações feitas no editor visual não regeneram o código enquanto ele estiver bloqueado.

O lançamento e os encantamentos de tridente seguem as regras vanilla, exceto Correnteza (Riptide), que não pode ser aplicado à Hope Breaker na mesa de encantamentos ou na bigorna.
