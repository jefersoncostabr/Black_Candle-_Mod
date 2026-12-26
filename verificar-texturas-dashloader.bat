@echo off
setlocal

set "LOG=%APPDATA%\.minecraft\instances\Flower_ina_Hurricane\logs\latest.log"

if not exist "%LOG%" (
    echo Log do Minecraft nao encontrado:
    echo %LOG%
    echo Inicie o jogo uma vez antes de executar a verificacao.
    exit /b 1
)

findstr /c:"was not cached last time" /c:"Using fallback on texture stitcher" "%LOG%" >nul
if not errorlevel 1 (
    echo PROBLEMA DETECTADO: o DashLoader usou fallback para uma textura sem cache.
    echo.
    findstr /c:"was not cached last time" /c:"Using fallback on texture stitcher" "%LOG%"
    echo.
    echo Feche o Minecraft e execute limpar-cache-dashloader.bat.
    exit /b 1
)

echo Nenhum sinal conhecido de cache invalido no latest.log.
echo Confirme visualmente os blocos no mundo e no inventario.
exit /b 0
