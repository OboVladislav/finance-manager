@echo off
chcp 65001 > nul
title Finance Manager
echo ========================================
echo    Finance Manager - Starting...
echo ========================================
echo.

echo Step 1: Cleaning and compiling project...
call mvn clean compile -q

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo Step 2: Starting application...
echo.
echo ========================================
echo    FINANCE MANAGER - READY
echo ========================================
echo.

java -Dfile.encoding=UTF-8 -cp target/classes com.finance.cli.FinanceCLI

echo.
echo ========================================
echo    Application finished
echo ========================================
pause