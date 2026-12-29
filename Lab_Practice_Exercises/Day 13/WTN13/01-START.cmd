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
echo Building all five applications and running JUnit tests...
docker build --load --progress=plain -t wtn13-local-lab:v1 . || goto failed
%DC% up -d || goto failed
call 02-VERIFY.cmd
exit /b %errorlevel%
pause
exit /b 0
:failed
echo This step failed. See the first error above. Use 04-LOGS.cmd for service errors.
pause
exit /b 1
