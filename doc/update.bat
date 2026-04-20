@echo off
REM =================================================================
REM RuoYi-Vue Incremental Update Script for Windows
REM =================================================================
setlocal enabledelayedexpansion

chcp 65001 > nul
cd /d "%~dp0"

echo [1/2] Loading business images...
set "TARS=ruoyi-backend.tar ruoyi-frontend.tar"

for %%i in (%TARS%) do (
    if exist "%%i" (
        echo   Loading: %%i
        docker load -i "%%i"
    ) else (
        echo   Warning: %%i not found, skipping.
    )
)

if not exist "deploy" (
    echo Error: deploy folder not found. Please run deploy.bat first.
    pause
    exit /b 1
)

echo [2/2] Updating services...
cd deploy
docker-compose up -d --no-deps ruoyi-backend ruoyi-frontend

echo =================================================================
echo Update Finished!
echo =================================================================
pause
