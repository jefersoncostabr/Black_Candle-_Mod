# Gerar o mod

## Requisitos

- JDK 25 instalado e disponível no `PATH`.
- Executar os comandos na pasta raiz do projeto, onde estão `gradlew.bat` e `fmine.bat`.

## Compilar

No PowerShell, execute:

```powershell
.\fmine.bat
.\gradlew.bat build
```

O script `fmine.bat` encerra as instâncias do Minecraft e do SKlauncher que estejam abertas, evitando falhas ao substituir o JAR. Ele não encerra o processo `java.exe` usado pelo VS Code.

Depois, o Gradle compila o mod e executa as verificações da tarefa `build`. O arquivo gerado fica em:

```text
build\libs\black-candle-mod-1.0.jar
```

Ao concluir a build, o projeto também copia o JAR para `%APPDATA%\.minecraft\instances\Flower_ina_Hurricane\mods`, substituindo a versão anterior. Se o Minecraft estiver usando o arquivo, feche-o antes de gerar o mod para permitir a cópia.

Para gerar novamente após alterações, execute o mesmo comando. O wrapper `gradlew.bat` usa a versão do Gradle configurada pelo projeto.

## Hope Breaker

O código do elemento HopeBreaker está bloqueado no MCreator para preservar suas funções personalizadas de espada, machado e tridente. Alterações feitas no editor visual não regeneram o código enquanto ele estiver bloqueado.

O lançamento e os encantamentos de tridente seguem as regras vanilla, exceto Correnteza (Riptide), que não pode ser aplicado à Hope Breaker na mesa de encantamentos ou na bigorna.
