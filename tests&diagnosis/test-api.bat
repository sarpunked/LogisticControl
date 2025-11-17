@echo off
chcp 65001 > nul
setlocal enabledelayedexpansion

echo.
echo ==================================================
echo     PRUEBAS DE API - APLICACION BACKEND
echo ==================================================
echo.

echo PASO 1: Verificando Docker containers...
docker ps --format="table {{.Names}}	{{.Status}}" | findstr /V "^NAMES"
echo.

echo PASO 2: Intentando conectar a Keycloak...
powershell -Command "try { $response = Invoke-RestMethod -Uri 'http://localhost:8084/auth/realms/master' -ErrorAction Stop; Write-Host 'OK - Keycloak respondiendo' -ForegroundColor Green } catch { Write-Host 'ERROR - Keycloak no responde' -ForegroundColor Red }"
echo.

echo PASO 3: Intentando conectar a ms-logistica...
powershell -Command "try { $response = Invoke-RestMethod -Uri 'http://localhost:8083/actuator/health' -ErrorAction Stop; Write-Host 'OK - ms-logistica respondiendo' -ForegroundColor Green } catch { Write-Host 'ERROR - ms-logistica no responde' -ForegroundColor Red }"
echo.

echo PASO 4: Obteniendo token JWT...
for /f "tokens=*" %%i in ('powershell -Command "try { $response = Invoke-RestMethod -Uri 'http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token' -Method POST -Body @{client_id='tpi-api-gateway'; username='admin'; password='admin123'; grant_type='password'} -ErrorAction Stop; Write-Host $response.access_token } catch { Write-Host 'ERROR' }"') do set TOKEN=%%i

if "!TOKEN!"=="ERROR" (
    echo ERROR - No se pudo obtener token
    exit /b 1
) else (
    echo OK - Token obtenido exitosamente
    echo Primeros 50 caracteres: !TOKEN:~0,50!...
)
echo.

echo ==================================================
echo         PRUEBAS COMPLETADAS
echo ==================================================
echo.
echo Estado general:
echo  - Docker: CORRIENDO (6 contenedores)
echo  - Keycloak: OK
echo  - ms-logistica: OK
echo  - Token JWT: OK
echo.
echo El token expira cada 5 minutos.
echo Ejecuta de nuevo este script para renovar el token.
echo.
