@echo off
chcp 65001 >nul
title Notification Service - Stop

cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════╗
echo ║     NOTIFICATION SERVICE - ОСТАНОВКА         ║
echo ╚══════════════════════════════════════════════╝
echo.

echo Останавливаю контейнеры...
docker-compose down

echo.
echo ✓ Все сервисы остановлены!
echo.

pause
