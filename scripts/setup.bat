@echo off
setlocal enabledelayedexpansion
pushd "%~dp0\.."

echo [1/4] Checking backend\.env...
if not exist "backend\.env" (
    copy "backend\.env.example" "backend\.env" >nul
    echo Created backend\.env from backend\.env.example
)

echo [2/4] Installing backend dependencies into conda env casaoro...
call conda run -n casaoro pip install -e "backend[dev]"
if errorlevel 1 (
    echo ERROR: Failed to install backend dependencies in conda env casaoro.
    popd
    exit /b 1
)

echo [3/4] Starting PostgreSQL via Docker Compose...
docker compose -f infra\docker-compose.yml up -d postgres
if errorlevel 1 (
    echo ERROR: Failed to start PostgreSQL container. Ensure Docker Desktop is running.
    popd
    exit /b 1
)

echo Waiting for PostgreSQL readiness...
set /a retries=0
:wait_pg
docker exec casaoro-postgres pg_isready -U casaoro -d casaoro_studio >nul 2>&1
if not errorlevel 1 goto pg_ready
set /a retries+=1
if !retries! geq 20 (
    echo ERROR: PostgreSQL did not become ready in time.
    popd
    exit /b 1
)
ping -n 3 127.0.0.1 >nul
goto wait_pg

:pg_ready
echo [4/4] Running Alembic migrations...
pushd backend
call conda run -n casaoro alembic upgrade head
set MIG_ERR=%errorlevel%
popd
if not "%MIG_ERR%"=="0" (
    echo ERROR: Alembic migration failed.
    popd
    exit /b %MIG_ERR%
)

echo Setup complete. Run scripts\run.bat to start backend + Postgres.
popd
exit /b 0
