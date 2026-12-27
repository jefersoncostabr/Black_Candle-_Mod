@echo off
chcp 65001 >nul
setlocal
title Gerar e instalar Black Candle

set "WORKSPACE=%~dp0"
set "INSTANCE_DIR=%APPDATA%\.minecraft\instances\Flower_ina_Hurricane"
set "MODS_DIR=%INSTANCE_DIR%\mods"
set "BUILT_JAR=%WORKSPACE%build\libs\black-candle-mod-1.0.jar"
set "INSTALLED_JAR=%MODS_DIR%\black-candle-mod-1.0.jar"

echo Fechando somente processos Java da instancia Flower_ina_Hurricane...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$needle = [regex]::Escape($env:APPDATA + '\.minecraft\instances\Flower_ina_Hurricane'); $targets = @(Get-CimInstance Win32_Process | Where-Object { $_.Name -in @('java.exe', 'javaw.exe') -and $_.CommandLine -match $needle }); foreach ($item in $targets) { Stop-Process -Id $item.ProcessId -Force -ErrorAction SilentlyContinue }; if ($targets.Count -gt 0) { Start-Sleep -Seconds 2 }; $remaining = @(Get-CimInstance Win32_Process | Where-Object { $_.Name -in @('java.exe', 'javaw.exe') -and $_.CommandLine -match $needle }); if ($remaining.Count -gt 0) { Write-Host 'Ainda ha um processo Minecraft aberto.'; exit 1 }; Write-Host ('Processos Minecraft encerrados: ' + $targets.Count)"
if errorlevel 1 goto close_failed

echo.
echo Gerando o mod...
pushd "%WORKSPACE%"
call "%WORKSPACE%gradlew.bat" build
if errorlevel 1 (
    popd
    goto build_failed
)
popd

if not exist "%BUILT_JAR%" (
    echo ERRO: a build terminou sem gerar "%BUILT_JAR%".
    exit /b 1
)

if not exist "%MODS_DIR%" mkdir "%MODS_DIR%"
if errorlevel 1 goto copy_failed

echo.
echo Instalando o JAR em "%MODS_DIR%"...
copy /Y "%BUILT_JAR%" "%INSTALLED_JAR%" >nul
if errorlevel 1 goto copy_failed

fc /B "%BUILT_JAR%" "%INSTALLED_JAR%" >nul
if errorlevel 1 goto copy_failed
echo JAR instalado e validado.

powershell -NoProfile -ExecutionPolicy Bypass -Command "$launcher = @(Get-CimInstance Win32_Process | Where-Object { $_.Name -in @('java.exe', 'javaw.exe') -and $_.CommandLine -like '*SKlauncher.jar*' }); if ($launcher.Count -gt 0) { exit 0 } else { exit 1 }"
if errorlevel 1 (
    if not exist "%APPDATA%\SKLauncher\jre\bin\javaw.exe" goto launcher_failed
    if not exist "%APPDATA%\SKLauncher\SKlauncher.jar" goto launcher_failed
    echo Abrindo SKLauncher...
    call "%WORKSPACE%abrir-sklauncher.bat"
    timeout /t 2 /nobreak >nul
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$launcher = @(Get-CimInstance Win32_Process | Where-Object { $_.Name -in @('java.exe', 'javaw.exe') -and $_.CommandLine -like '*SKlauncher.jar*' }); if ($launcher.Count -gt 0) { exit 0 } else { exit 1 }"
    if errorlevel 1 goto launcher_failed
) else (
    echo SKLauncher ja esta aberto.
)

echo.
echo Concluido. Build, instalacao do JAR e abertura do SKLauncher finalizadas.
exit /b 0

:close_failed
echo ERRO: nao foi possivel confirmar o encerramento da instancia Minecraft.
exit /b 1

:build_failed
echo ERRO: a build falhou. O JAR da instancia nao foi substituido e o SKLauncher nao foi aberto.
exit /b 1

:copy_failed
echo ERRO: nao foi possivel instalar e validar o JAR em "%MODS_DIR%".
exit /b 1

:launcher_failed
echo ERRO: nao foi possivel abrir o SKLauncher.
exit /b 1
