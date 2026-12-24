@echo off
set "SKLAUNCHER_HOME=%APPDATA%\SKLauncher"
set "SKLAUNCHER_JAVA=%SKLAUNCHER_HOME%\jre\bin\javaw.exe"
set "SKLAUNCHER_JAR=%SKLAUNCHER_HOME%\SKlauncher.jar"

if not exist "%SKLAUNCHER_JAVA%" (
    echo Java do SKlauncher nao encontrado: "%SKLAUNCHER_JAVA%"
    exit /b 1
)

if not exist "%SKLAUNCHER_JAR%" (
    echo JAR do SKlauncher nao encontrado: "%SKLAUNCHER_JAR%"
    exit /b 1
)

start "" "%SKLAUNCHER_JAVA%" -Xmx512M -jar "%SKLAUNCHER_JAR%"
