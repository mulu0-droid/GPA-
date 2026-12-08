@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo ===============================================================
echo     Running DBU CGPA Calculator - Lab 01 Verification Suite
echo ===============================================================

set "JAVA_CMD=C:\Program Files\Java\jdk-25.0.2\bin\java.exe"
set "JAVAC_CMD=C:\Program Files\Java\jdk-25.0.2\bin\javac.exe"

if not exist "%JAVAC_CMD%" (
    set "JAVA_CMD=java"
    set "JAVAC_CMD=javac"
)

if not exist "bin" mkdir "bin"

echo Compiling model and test runner...
dir /s /b src\main\java\com\dbu\cgpa\model\*.java src\main\java\com\dbu\cgpa\StandaloneTestRunner.java > sources.txt
"%JAVAC_CMD%" -encoding UTF-8 -d bin @sources.txt
del sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Test compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Executing tests...
echo.
"%JAVA_CMD%" -cp bin com.dbu.cgpa.StandaloneTestRunner
