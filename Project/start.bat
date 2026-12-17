@echo off
REM Starts the Pet Portal Spring Boot application using settings from .env.
setlocal
cd /d "%~dp0"

if not exist ".env" (
    echo Error: .env file not found. Copy .env.example to .env and set DB_PASSWORD.
    pause
    exit /b 1
)

for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env") do (
    if not "%%~A"=="" set "%%A=%%B"
)

if "%DB_PASSWORD%"=="" (
    echo Error: DB_PASSWORD is not set in .env.
    pause
    exit /b 1
)

sc query postgresql-x64-16 | findstr /C:"RUNNING" >nul
if errorlevel 1 (
    echo Starting PostgreSQL 16 service...
    net start postgresql-x64-16
    if errorlevel 1 (
        echo Error: Could not start postgresql-x64-16. Run start.bat as Administrator or start the service manually.
        pause
        exit /b 1
    )
) else (
    echo PostgreSQL 16 is already running.
)

echo.
echo Available links (once started):
echo   Swagger UI  : http://localhost:8080/swagger-ui.html
echo   Health Check: http://localhost:8080/actuator/health
echo   Pets API    : http://localhost:8080/api/v1/pets
echo   OpenAPI Spec: http://localhost:8080/v3/api-docs
echo.
echo Starting Pet Portal on http://localhost:8080 ...
echo Opening Swagger UI in your browser once ready...
start "" /b powershell -NoProfile -Command "for ($i=0; $i -lt 60; $i++) { Start-Sleep -Seconds 1; try { $r = Invoke-RestMethod 'http://localhost:8080/actuator/health' -TimeoutSec 2; if ($r.status -eq 'UP') { Start-Process 'http://localhost:8080/swagger-ui.html'; break } } catch {} }"
call mvn clean spring-boot:run
if errorlevel 1 (
    echo.
    echo Application exited with an error.
    pause
    exit /b 1
)
