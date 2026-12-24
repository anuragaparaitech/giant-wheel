@echo off
setlocal DisableDelayedExpansion

cd /d "%~dp0"

echo ========================================
echo       GIANT WHEEL - BACKEND STARTUP
echo ========================================
echo.

echo [1/5] Checking Docker...

docker info >nul 2>&1

if errorlevel 1 (
    echo ERROR: Please start Docker Desktop.
    pause
    exit /b 1
)

echo Docker is running.
echo.

echo [2/5] Starting PostgreSQL...

docker compose -f docker/postgres/docker-compose.yml up -d --wait

if errorlevel 1 (
    echo ERROR: PostgreSQL failed to start.
    pause
    exit /b 1
)

echo PostgreSQL is ready.
echo.

echo [3/5] Starting Mailpit...

docker compose -f docker/mailpit/docker-compose.yml up -d --wait

if errorlevel 1 (
    echo ERROR: Mailpit failed to start.
    pause
    exit /b 1
)

echo Mailpit is ready.
echo.

echo [4/5] Loading environment variables...

if not exist ".env.local" (
    echo ERROR: .env.local file is missing.
    pause
    exit /b 1
)

for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env.local") do (
    set "%%A=%%B"
)

if not defined JWT_SECRET (
    echo ERROR: JWT_SECRET is missing.
    pause
    exit /b 1
)

if not defined POSTGRES_PASSWORD (
    echo ERROR: POSTGRES_PASSWORD is missing.
    pause
    exit /b 1
)

if not defined SPRING_DATASOURCE_URL (
    echo ERROR: Database URL is missing.
    pause
    exit /b 1
)

echo Environment variables loaded.
echo.

echo [5/5] Starting Spring Boot...
echo.

echo Backend: http://localhost:8080
echo Mailpit: http://localhost:8025
echo.

cd /d "%~dp0backend"

call mvnw.cmd spring-boot:run

set "RESULT=%ERRORLEVEL%"
pause
exit /b %RESULT%