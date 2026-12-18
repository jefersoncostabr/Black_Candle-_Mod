# Gerar o mod

## Requisitos

- JDK 25 instalado e disponível no `PATH`.
- Executar os comandos na pasta raiz do projeto, onde está `gradlew.bat`.

## Compilar

No PowerShell, execute:

```powershell
.\gradlew.bat build
```

O Gradle compila o mod e executa as verificações da tarefa `build`. O arquivo gerado fica em:

```text
build\libs\black-candle-1.0.jar
```

Para gerar novamente após alterações, execute o mesmo comando. O wrapper `gradlew.bat` usa a versão do Gradle configurada pelo projeto.
