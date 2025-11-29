@echo off
chcp 65001 >nul
title Notification Service

cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════╗
echo ║     NOTIFICATION SERVICE - ЗАПУСК            ║
echo ╚══════════════════════════════════════════════╝
echo.

echo [1/3] Проверка Docker...
docker info >nul 2>&1
if errorlevel 1 (
    echo ✗ Docker не запущен! Запустите Docker Desktop.
    pause
    exit /b 1
)
echo ✓ Docker работает

echo.
echo [2/3] Запуск сервисов...
docker-compose up -d

echo.
echo [3/3] Ожидание запуска (15 сек)...
timeout /t 15 /nobreak >nul

echo.
echo ╔══════════════════════════════════════════════╗
echo ║              ГОТОВО!                         ║
echo ╠══════════════════════════════════════════════╣
echo ║  Frontend: http://localhost:3000             ║
echo ║  Backend:  http://localhost:8080             ║
echo ║  Swagger:  http://localhost:8080/swagger-ui.html  ║
echo ╠══════════════════════════════════════════════╣
echo ║  Логин: admin                                ║
echo ║  Пароль: admin123                            ║
echo ╚══════════════════════════════════════════════╝
echo.

start http://localhost:3000

echo Нажмите любую клавишу для выхода...
pause >nul
