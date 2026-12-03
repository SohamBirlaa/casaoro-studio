@echo off
setlocal enabledelayedexpansion
pushd "%~dp0\.."

if not exist "backend\.env" (
    copy "backend\.env.example" "backend\.env" >nul
    echo Created backend\.env from backend\.env.example
)

echo Starting PostgreSQL and FastAPI backend via Docker Compose...
docker compose -f infra\docker-compose.yml up -d --build
if errorlevel 1 (
    echo ERROR: Docker Compose failed to start services.
    popd
    exit /b 1
)

echo Waiting for http://localhost:8000/health/ready ...
set /a retries=0
:wait_api
curl -sf http://localhost:8000/health/ready >nul 2>&1
if not errorlevel 1 goto api_ready
set /a retries+=1
if !retries! geq 20 (
    echo WARNING: Backend did not respond on /health/ready yet. Check logs with:
    echo   docker compose -f infra\docker-compose.yml logs -f backend
    popd
    exit /b 1
)
ping -n 3 127.0.0.1 >nul
goto wait_api

:api_ready
echo CasaOro Studio backend is ready!
echo   Health:  http://localhost:8000/health/ready
echo   Swagger: http://localhost:8000/docs
popd
exit /b 0
