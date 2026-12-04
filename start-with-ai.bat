@echo off
REM ========================================
REM MailFlow with AI Career Assistant
REM Quick Start Script for Windows
REM ========================================

echo.
echo ========================================
echo  MailFlow AI Career Assistant Setup
echo ========================================
echo.

REM Check if OpenAI API key is set
if "%OPENAI_API_KEY%"=="" (
    echo [WARNING] OPENAI_API_KEY environment variable is not set.
    echo.
    echo Please set it before continuing:
    echo   set OPENAI_API_KEY=your-api-key-here
    echo.
    echo Or press Ctrl+C to exit and set it, then run this script again.
    echo.
    pause
)

echo [1/3] Starting Backend...
echo.
start "MailFlow Backend" cmd /k "cd /d backend && mvn spring-boot:run"

REM Wait for backend to start
echo Waiting 15 seconds for backend to initialize...
timeout /t 15 /nobreak >nul

echo.
echo [2/3] Starting Frontend...
echo.
start "MailFlow Frontend" cmd /k "npm start"

echo.
echo [3/3] Opening Browser...
timeout /t 5 /nobreak >nul
start http://localhost:4200

echo.
echo ========================================
echo  MailFlow is starting up!
echo ========================================
echo.
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:4200
echo.
echo Click "AI Career Assistant" in the sidebar to start!
echo.
echo Press any key to exit this window (servers will keep running)...
pause >nul
