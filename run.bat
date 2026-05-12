@echo off
REM ============================================================
REM  Script para compilar y ejecutar la app Casino - Windows
REM  Requisitos: Java 8 JDK + Maven instalados y en el PATH
REM ============================================================

echo Compilando proyecto con Maven...
call mvn -q clean package
if errorlevel 1 (
    echo.
    echo ERROR: la compilacion fallo. Revisa los mensajes anteriores.
    pause
    exit /b 1
)

echo.
echo Ejecutando la aplicacion...
java -jar target\casino-app.jar
