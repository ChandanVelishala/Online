@echo off
echo ============================================
echo Healthcare Management System - Run Script
echo ============================================
echo.

REM Check if Maven wrapper exists
if exist "mvnw.cmd" (
    echo Starting application with Maven Wrapper...
    call mvnw.cmd spring-boot:run
) else (
    echo Maven wrapper not found. Attempting to use system Maven...
    where mvn >nul 2>nul
    if %ERRORLEVEL% == 0 (
        mvn spring-boot:run
    ) else (
        echo ERROR: Maven is not installed or not in PATH
        echo.
        echo Please run build.bat first to build the project
        echo Then you can run the JAR file directly:
        echo   java -jar target\healthcare-management-1.0.0.jar
        echo.
        pause
        exit /b 1
    )
)
