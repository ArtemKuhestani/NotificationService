@echo off
chcp 65001 >nul
title Notification Service - Logs

cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════╗
echo ║     NOTIFICATION SERVICE - ЛОГИ              ║
echo ╚══════════════════════════════════════════════╝
echo.
echo Нажмите Ctrl+C для выхода
echo.

docker-compose logs -f
