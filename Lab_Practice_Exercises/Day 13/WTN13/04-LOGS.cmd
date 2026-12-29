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
%DC% ps -a
%DC% logs --tail=60 students courses marks gateway registry broker
pause
exit /b 0
:failed
echo This step failed. See the first error above. Use 04-LOGS.cmd for service errors.
pause
exit /b 1
