@echo off
REM Script simple para verificar que todo funciona
REM Ejecutar desde PowerShell o CMD

echo.
echo ======================================================
echo         VERIFICACION DE SERVICIOS BACKEND
echo ======================================================
echo.

REM Paso 1: Estado de Docker
echo Estado de contenedores:
docker ps --format="table {{.Names}}\t{{.Status}}" | findstr /V "^NAMES" | findstr /V "^---"
echo.

REM Paso 2: Prueba rapida
echo Intentando obtener token...
powershell -NoProfile -Command ^
  "$r = Invoke-RestMethod -Uri 'http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token' -Method POST -ContentType 'application/x-www-form-urlencoded' -Body 'client_id=tpi-api-gateway^&client_secret=tpi-gateway-secret^&username=admin1^&password=admin123^&grant_type=password' -ErrorAction SilentlyContinue; if($r.access_token) { Write-Host 'Token OK' -ForegroundColor Green } else { Write-Host 'Error obteniendo token' -ForegroundColor Red }"

echo.
echo ======================================================
echo           VERIFICACION COMPLETADA
echo ======================================================
echo.
echo Para pruebas completas ejecutar:
echo   powershell -ExecutionPolicy Bypass -File test-todo.ps1
echo.
