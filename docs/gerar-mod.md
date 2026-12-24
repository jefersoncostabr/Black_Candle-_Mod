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

Se texturas antigas continuarem aparecendo, feche o Minecraft e execute na raiz do projeto:

```powershell
.\limpar-cache-dashloader.bat
```

Após confirmação, o script exclui somente `C:\Users\Jeferson\AppData\Roaming\.minecraft\instances\Flower_ina_Hurricane\dashloader-cache` e seu conteúdo. O DashLoader poderá recriar o cache ao iniciar o jogo.

## Hope Breaker

O código do elemento HopeBreaker está bloqueado no MCreator para preservar suas funções personalizadas de espada, machado e tridente. Alterações feitas no editor visual não regeneram o código enquanto ele estiver bloqueado.

O lançamento e os encantamentos de tridente seguem as regras vanilla, exceto Correnteza (Riptide), que não pode ser aplicado à Hope Breaker na mesa de encantamentos ou na bigorna.
