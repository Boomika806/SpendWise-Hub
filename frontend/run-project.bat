@echo off

echo ==========================================
echo        Starting SpendWise AI
echo ==========================================

echo.
echo Checking port 8080...

for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    taskkill /PID %%a /F >nul 2>&1
)

echo.
echo Starting Backend...

start "SpendWise Backend" cmd /k "cd /d C:\Users\BOOMI\Desktop\AI Expance Analyzer\backend && mvnw.cmd spring-boot:run"

echo.
echo Waiting for Backend to start...
timeout /t 25 /nobreak >nul

echo.
echo Starting Frontend...

start "SpendWise Frontend" cmd /k "cd /d C:\Users\BOOMI\Desktop\AI Expance Analyzer\frontend && python -m http.server 5500"

echo.
echo Waiting for Frontend...
timeout /t 5 /nobreak >nul

echo.
echo Opening SpendWise AI Login...

start http://127.0.0.1:5500/auth.html

echo.
echo ==========================================
echo Backend  : http://127.0.0.1:8080
echo Frontend : http://127.0.0.1:5500
echo Login    : http://127.0.0.1:5500/auth.html
echo ==========================================

pause