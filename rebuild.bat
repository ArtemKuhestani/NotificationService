@echo off
chcp 65001 >nul
title Notification Service - Rebuild

cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════╗
echo ║     NOTIFICATION SERVICE - ПЕРЕСБОРКА        ║
echo ╚══════════════════════════════════════════════╝
echo.
echo Это полностью пересоберёт проект с нуля.
echo Все данные в БД будут сброшены!
echo.
set /p confirm="Продолжить? (y/n): "
if /i not "%confirm%"=="y" exit /b

echo.
echo [1/4] Остановка контейнеров...
docker-compose down -v

echo.
echo [2/4] Удаление старых образов...
docker rmi notification-notification-service notification-frontend 2>nul

echo.
echo [3/4] Пересборка (без кеша)...
docker-compose build --no-cache

echo.
echo [4/4] Запуск...
docker-compose up -d

echo.
echo Ожидание запуска (20 сек)...
timeout /t 20 /nobreak >nul

echo.
echo ╔══════════════════════════════════════════════╗
echo ║              ГОТОВО!                         ║
echo ╠══════════════════════════════════════════════╣
echo ║  Frontend: http://localhost:3000             ║
echo ║  Backend:  http://localhost:8080             ║
echo ╠══════════════════════════════════════════════╣
echo ║  Логин: admin                                ║
echo ║  Пароль: admin123                            ║
echo ╚══════════════════════════════════════════════╝
echo.

start http://localhost:3000
pause
