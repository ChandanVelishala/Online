@echo off
echo ============================================
echo Healthcare Management System - Build Script
echo ============================================
echo.

REM Check if Maven wrapper exists
if exist "mvnw.cmd" (
    echo Using Maven Wrapper...
    call mvnw.cmd clean install -DskipTests
) else (
    echo Maven wrapper not found. Attempting to use system Maven...
    where mvn >nul 2>nul
    if %ERRORLEVEL% == 0 (
        mvn clean install -DskipTests
    ) else (
        echo ERROR: Maven is not installed or not in PATH
        echo.
        echo Please install Maven from: https://maven.apache.org/download.cgi
        echo Or add Maven to your system PATH
        echo.
        echo Alternative: Download and install Maven, then run:
        echo   mvn clean install -DskipTests
        echo.
        pause
        exit /b 1
    )
)

if %ERRORLEVEL% == 0 (
    echo.
    echo ============================================
    echo Build successful!
    echo ============================================
    echo.
    echo To run the application, use:
    echo   run.bat
    echo.
) else (
    echo.
    echo ============================================
    echo Build failed!
    echo ============================================
    echo.
)

pause
