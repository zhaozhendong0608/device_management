@echo off
REM =================================================================
REM RuoYi-Vue Offline Deployment Script for Windows
REM =================================================================
setlocal enabledelayedexpansion

REM Set UTF-8 encoding
chcp 65001 > nul

REM Move to script directory
cd /d "%~dp0"

echo [1/4] Loading Docker Images...
set "TARS=ruoyi-backend.tar ruoyi-frontend.tar mysql.tar redis.tar"

for %%i in (%TARS%) do (
    if exist "%%i" (
        echo   Loading: %%i
        docker load -i "%%i"
    ) else (
        echo   Warning: %%i not found, skipping.
    )
)

echo [2/4] Preparing SQL scripts...
if not exist "deploy\mysql\init" mkdir "deploy\mysql\init"

if exist "sql\ry_20260417.sql" (
    echo SET NAMES utf8mb4; > "deploy\mysql\init\01_ry.sql"
    type "sql\ry_20260417.sql" >> "deploy\mysql\init\01_ry.sql"
)
if exist "sql\quartz.sql" (
    echo SET NAMES utf8mb4; > "deploy\mysql\init\02_quartz.sql"
    type "sql\quartz.sql" >> "deploy\mysql\init\02_quartz.sql"
)
if exist "sql\equ_init.sql" (
    echo SET NAMES utf8mb4; > "deploy\mysql\init\03_equ_init.sql"
    type "sql\equ_init.sql" >> "deploy\mysql\init\03_equ_init.sql"
)
if exist "sql\equ_lab.sql" (
    echo SET NAMES utf8mb4; > "deploy\mysql\init\04_equ_lab.sql"
    type "sql\equ_lab.sql" >> "deploy\mysql\init\04_equ_lab.sql"
)

echo [3/4] Preparing environment variables...
if not exist "deploy\.env" (
    echo MYSQL_ROOT_PASSWORD=root > "deploy\.env"
)

echo [4/4] Starting Docker Compose...
cd deploy
docker-compose down 2>nul
docker-compose up -d

echo =================================================================
echo Deployment Finished!
echo Access URL: http://localhost
echo View Logs: docker-compose logs -f
echo =================================================================
pause
