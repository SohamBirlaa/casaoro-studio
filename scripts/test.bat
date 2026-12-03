@echo off
setlocal
pushd "%~dp0\..\backend"

echo [1/4] Ruff lint...
call conda run -n casaoro ruff check app tests
if errorlevel 1 goto fail

echo [2/4] Ruff format check...
call conda run -n casaoro ruff format --check app tests
if errorlevel 1 goto fail

echo [3/4] Mypy type check...
call conda run -n casaoro mypy app
if errorlevel 1 goto fail

echo [4/4] Pytest...
call conda run -n casaoro pytest -q
if errorlevel 1 goto fail

echo All backend checks passed!
popd
exit /b 0

:fail
echo Backend checks failed.
popd
exit /b 1
