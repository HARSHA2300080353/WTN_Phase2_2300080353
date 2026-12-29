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
%DC% run --rm --no-deps check || goto failed
%DC% exec -T -e MYSQL_PWD=day13_local db mysql -ulab -BN campus < sql\02-verify.sql > mysql-results.log || goto failed
type mysql-results.log
powershell.exe -NoProfile -Command "$a = (Get-Content -Raw mysql-results.log).Trim() -replace '\r','' -replace '\.0+(?=\n|$)',''; $b = (Get-Content -Raw sql/expected.txt).Trim() -replace '\r',''; if ($a -cne $b) {exit 1}" || goto failed
echo PASS - all five MySQL sample queries matched the expected rows
echo DAY 13 VERIFIED
echo Eureka http://localhost:18761
echo Swagger http://localhost:18081/swagger-ui/index.html
echo Gateway http://localhost:18080/api/students
pause
exit /b 0
:failed
echo This step failed. See the first error above. Use 04-LOGS.cmd for service errors.
pause
exit /b 1
