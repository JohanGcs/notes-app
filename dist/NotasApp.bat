@echo off
rem Lanzador de NotasApp para Windows. Requiere Java 17 o superior.
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
    echo No se encontro Java. Instala Java 17 o superior desde https://adoptium.net
    pause
    exit /b 1
)
start "" javaw -jar "NotasApp.jar"
