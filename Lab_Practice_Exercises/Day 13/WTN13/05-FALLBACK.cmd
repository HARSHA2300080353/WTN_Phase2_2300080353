@echo off
setlocal
cd /d "%~dp0"
set "DC=docker compose -p wtn13isolated -f compose.yaml"
docker info >nul 2>&1
if errorlevel 1 (
 echo Open Docker Desktop in Linux containers mode and wait for it to start.
 pause
 exit /b 1
)
echo Temporarily stopping the Day 13 course service.
%DC% stop courses || goto failed
for /L %%i in (1,1,5) do (
 curl.exe -sS --max-time 10 http://localhost:18080/api/students/catalog
 echo.
)
echo Capture the fallback with available=false and state OPEN.
echo Open http://localhost:18080/api/students/circuit after 16 seconds for HALF_OPEN.
echo Press a key to restart courses.
pause
%DC% start courses || goto failed
echo Wait for registration then open /api/students/catalog twice for CLOSED.
pause
exit /b 0
:failed
echo This step failed. See the first error above. Use 04-LOGS.cmd for service errors.
pause
exit /b 1
