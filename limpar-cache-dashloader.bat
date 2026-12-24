@echo off
setlocal

if not exist "C:\Users\Jeferson\AppData\Roaming\.minecraft\instances\Flower_ina_Hurricane\dashloader-cache" (
    echo A pasta de cache do DashLoader nao existe. Nada a excluir.
    exit /b 0
)

echo Feche o Minecraft antes de continuar.
echo A seguinte pasta e todo o seu conteudo serao excluidos:
echo C:\Users\Jeferson\AppData\Roaming\.minecraft\instances\Flower_ina_Hurricane\dashloader-cache
choice /c SN /n /m "Confirma a exclusao? [S/N] "
if errorlevel 3 (
    echo Nao foi possivel obter a confirmacao. Nada foi excluido.
    exit /b 1
)
if errorlevel 2 (
    echo Operacao cancelada. Nada foi excluido.
    exit /b 0
)

rmdir /s /q "C:\Users\Jeferson\AppData\Roaming\.minecraft\instances\Flower_ina_Hurricane\dashloader-cache"
if errorlevel 1 (
    echo Erro ao excluir o cache. Alguns arquivos podem nao ter sido removidos.
    exit /b 1
)
if exist "C:\Users\Jeferson\AppData\Roaming\.minecraft\instances\Flower_ina_Hurricane\dashloader-cache" (
    echo Erro: a pasta de cache ainda existe.
    exit /b 1
)
echo Cache do DashLoader excluido.
exit /b 0
