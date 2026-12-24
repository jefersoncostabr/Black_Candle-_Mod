@echo off
chcp 65001 >nul
title Fechar Minecraft (1 clique)
tasklist /FI "IMAGENAME eq javaw.exe" | find /I "javaw.exe" >nul
if errorlevel 1 (
    echo Nenhuma instancia do Minecraft/SKlauncher aberta. Nada fechado.
    timeout /t 2 >nul
    exit /b 0
)
taskkill /IM javaw.exe /F >nul
echo Pronto: Minecraft/SKlauncher fechado. O VS Code ^(java.exe^) nao foi tocado.
timeout /t 2 >nul
exit /b 0
