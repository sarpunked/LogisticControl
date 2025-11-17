#!/usr/bin/env pwsh
# Script para diagnosticar el problema 401

Clear-Host

Write-Host ""
Write-Host "=================================================="
Write-Host "     DIAGNOSTICO DEL PROBLEMA 401"
Write-Host "=================================================="
Write-Host ""

# Obtener token
Write-Host "Paso 1: Obteniendo token..."
$tokenResponse = Invoke-RestMethod `
    -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
    -Method POST `
    -ContentType "application/x-www-form-urlencoded" `
    -Body "client_id=tpi-api-gateway&client_secret=tpi-gateway-secret&username=admin1&password=admin123&grant_type=password" `
    -ErrorAction Stop

$token = $tokenResponse.access_token
Write-Host "OK - Token obtenido" -ForegroundColor Green
Write-Host ""

# Probar endpoint sin token
Write-Host "Paso 2: Probando endpoint SIN token..."
try {
    Invoke-RestMethod -Uri "http://localhost:8083/solicitudes" -Method GET -ErrorAction Stop
    Write-Host "ERROR - Endpoint sin proteccion??" -ForegroundColor Red
} catch {
    Write-Host "OK - Rechaza sin token (esperado)" -ForegroundColor Green
}
Write-Host ""

# Probar endpoint CON token
Write-Host "Paso 3: Probando endpoint CON token..."
$headers = @{ "Authorization" = "Bearer $token" }
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8083/solicitudes" -Method GET -Headers $headers -ErrorAction Stop
    Write-Host "EXITO - Endpoint accesible!" -ForegroundColor Green
    Write-Host "Respuesta: $response" -ForegroundColor Cyan
} catch {
    Write-Host "ERROR 401 - El token no es aceptado" -ForegroundColor Red
    Write-Host ""
    Write-Host "Posibles causas:" -ForegroundColor Yellow
    Write-Host "  1. El issuer en el token no coincide con lo que espera ms-logistica" -ForegroundColor Yellow
    Write-Host "  2. Las claves de firma (JWKs) no son accesibles desde ms-logistica" -ForegroundColor Yellow
    Write-Host "  3. El token ha expirado" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "=================================================="
Write-Host "     DIAGNOSTICO COMPLETADO"
Write-Host "=================================================="
Write-Host ""
