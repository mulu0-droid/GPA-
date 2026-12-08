@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo ===============================================================
echo            Building DBU CGPA Calculator Project
echo ===============================================================

set "JAVAC_CMD=C:\Program Files\Java\jdk-25.0.2\bin\javac.exe"

if not exist "%JAVAC_CMD%" (
    set "JAVAC_CMD=javac"
)

if not exist "bin" mkdir "bin"

echo Compiling all source classes...
dir /s /b src\main\java\com\dbu\cgpa\model\*.java src\main\java\com\dbu\cgpa\swing\*.java src\main\java\com\dbu\cgpa\StandaloneTestRunner.java > sources.txt
"%JAVAC_CMD%" -encoding UTF-8 -d bin @sources.txt
del sources.txt

if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Project compiled successfully into bin/ directory!
) else (
    echo [ERROR] Compilation failed.
)
pause
