#!/usr/bin/env bash
# ============================================================
#  Script para compilar y ejecutar la app Casino - macOS / Linux
#  Requisitos: Java 8 JDK + Maven instalados y en el PATH
# ============================================================
set -e

echo "Compilando proyecto con Maven..."
mvn -q clean package

echo ""
echo "Ejecutando la aplicación..."
java -jar target/casino-app.jar
