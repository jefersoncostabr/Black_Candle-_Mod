@echo off
rem Script essencial do projeto: nao excluir; automatiza build, instalacao, cache e SKlauncher.
setlocal
chcp 65001 >nul
title Gerar e instalar Black Candle Mod

cd /d "%~dp0"
if errorlevel 1 goto :root_failed

if not defined APPDATA set "APPDATA=%USERPROFILE%\AppData\Roaming"
set "BUILT_JAR=%~dp0build\libs\black-candle-mod-1.0.jar"
set "INSTALLED_MODS=%APPDATA%\.minecraft\instances\Flower_ina_Hurricane\mods"
set "INSTALLED_JAR=%INSTALLED_MODS%\black-candle-mod-1.0.jar"
set "SKLAUNCHER_DIR=%APPDATA%\sklauncher"
set "SKLAUNCHER_EXE=%SKLAUNCHER_DIR%\jre\bin\javaw.exe"
set "SKLAUNCHER_JAR=%SKLAUNCHER_DIR%\SKlauncher.jar"

if not exist "%~dp0fmine.bat" goto :missing_fmine
if not exist "%~dp0gradlew.bat" goto :missing_gradle
if not exist "%~dp0limpar-cache-dashloader.bat" goto :missing_cache_script
if not exist "%SKLAUNCHER_EXE%" goto :missing_sklauncher
if not exist "%SKLAUNCHER_JAR%" goto :missing_sklauncher

call "%~dp0fmine.bat"
if errorlevel 1 goto :close_failed

echo.
echo Gerando a build e instalando o JAR...
call "%~dp0gradlew.bat" build
if errorlevel 1 goto :build_failed

if not exist "%BUILT_JAR%" goto :missing_built_jar

if not exist "%INSTALLED_MODS%\" (
	mkdir "%INSTALLED_MODS%"
	if errorlevel 1 goto :install_failed
)

echo.
echo Instalando o JAR na instancia...
copy /Y "%BUILT_JAR%" "%INSTALLED_JAR%"
if errorlevel 1 goto :install_failed

fc /b "%BUILT_JAR%" "%INSTALLED_JAR%" >nul
if errorlevel 1 goto :jar_mismatch

echo.
echo Limpando o cache do DashLoader...
call "%~dp0limpar-cache-dashloader.bat"
if errorlevel 1 goto :cache_failed

echo.
echo Abrindo o SKlauncher...
start "" /D "%SKLAUNCHER_DIR%" "%SKLAUNCHER_EXE%" -Xmx512M -jar "%SKLAUNCHER_JAR%"
if errorlevel 1 goto :sklauncher_failed

echo.
echo Build instalada e SKlauncher iniciado:
echo %INSTALLED_JAR%
exit /b 0

:root_failed
echo Erro: nao foi possivel acessar a pasta do projeto.
goto :failed

:missing_fmine
echo Erro: fmine.bat nao foi encontrado na pasta do projeto.
goto :failed

:missing_gradle
echo Erro: gradlew.bat nao foi encontrado na pasta do projeto.
goto :failed

:missing_cache_script
echo Erro: limpar-cache-dashloader.bat nao foi encontrado na pasta do projeto.
goto :failed

:missing_sklauncher
echo Erro: o executavel ou o JAR do SKlauncher nao foi encontrado em:
echo %SKLAUNCHER_DIR%
goto :failed

:close_failed
echo Erro ao detectar ou fechar os processos do Minecraft.
goto :failed

:build_failed
echo Erro: a build ou a copia do JAR falhou. Consulte as mensagens acima.
goto :failed

:missing_built_jar
echo Erro: o JAR gerado nao foi encontrado:
echo %BUILT_JAR%
goto :failed

:install_failed
echo Erro: nao foi possivel instalar o JAR na instancia:
echo %INSTALLED_JAR%
goto :failed

:jar_mismatch
echo Erro: o JAR instalado nao corresponde ao JAR gerado.
echo Gerado: %BUILT_JAR%
echo Instalado: %INSTALLED_JAR%
goto :failed

:cache_failed
echo Erro ao limpar o cache do DashLoader. O SKlauncher nao sera aberto.
goto :failed

:sklauncher_failed
echo Erro ao iniciar o SKlauncher.
goto :failed

:failed
exit /b 1
