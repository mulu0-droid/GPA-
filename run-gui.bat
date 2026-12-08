



@echo off
setlocal
cd /d "%~dp0"

echo ===============================================================
echo       Starting DBU Registrar Information System
echo ===============================================================

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Maven was not found. Install Maven and Java 21, then try again.
    pause
    exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run-registrar.ps1"
set "exitCode=%ERRORLEVEL%"
if not "%exitCode%"=="0" pause
exit /b %exitCode%
