@echo off
setlocal
pushd "%~dp0\..\backend"

echo Running CasaOro Studio database seed...
call conda run -n casaoro python -m app.db.seed
set SEED_ERR=%errorlevel%
popd
exit /b %SEED_ERR%
