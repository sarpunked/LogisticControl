#!/usr/bin/env pwsh
# Script simple de prueba para la aplicación

Clear-Host

Write-Host ""
Write-Host "=================================================="
Write-Host "     TEST DE CONECTIVIDAD - APLICACION BACKEND"
Write-Host "=================================================="
Write-Host ""

# 1. Verificar Docker
Write-Host "1. Estado de Docker containers:" -ForegroundColor Cyan
$containers = docker ps --format="{{.Names}}"
$containerList = $containers -split "`n" | Where-Object { $_ }

foreach ($container in $containerList) {
    $status = docker ps --format="table {{.Status}}" | Select-Object -Skip 1
    Write-Host "   - $container" -ForegroundColor Green
}
Write-Host ""

# 2. Probar Keycloak
Write-Host "2. Probando conexión a Keycloak..." -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8084/auth/realms/master" -Method GET -ErrorAction Stop
    Write-Host "   OK - Keycloak respondiendo" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "   ERROR - Keycloak no responde: $_" -ForegroundColor Red
    Write-Host ""
}

# 3. Probar ms-logistica  
Write-Host "3. Probando conexión a ms-logistica..." -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8083/actuator/health" -Method GET -ErrorAction Stop
    Write-Host "   OK - ms-logistica respondiendo (status: $($response.status))" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "   ERROR - ms-logistica no responde" -ForegroundColor Red
    Write-Host ""
}

# 4. Intentar obtener token
Write-Host "4. Intentando obtener token JWT..." -ForegroundColor Cyan
try {
    $tokenResponse = Invoke-RestMethod `
        -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
        -Method POST `
        -ContentType "application/x-www-form-urlencoded" `
        -Body "client_id=tpi-api-gateway&client_secret=tpi-gateway-secret&username=admin1&password=admin123&grant_type=password" `
        -ErrorAction Stop
    
    if ($tokenResponse.access_token) {
        Write-Host "   OK - Token obtenido exitosamente" -ForegroundColor Green
        $token = $tokenResponse.access_token
        Write-Host "   Token (primeros 50 caracteres): $($token.Substring(0,50))..." -ForegroundColor Green
        Write-Host ""
        
        # 5. Intentar acceder a un endpoint protegido
        Write-Host "5. Accediendo a endpoint protegido..." -ForegroundColor Cyan
        try {
            $headers = @{ "Authorization" = "Bearer $token" }
            $response = Invoke-RestMethod `
                -Uri "http://localhost:8083/solicitudes" `
                -Method GET `
                -Headers $headers `
                -ErrorAction Stop
            Write-Host "   OK - Endpoint protegido accesible" -ForegroundColor Green
            Write-Host "   Total de solicitudes: $(($response | Measure-Object).Count)" -ForegroundColor Green
            Write-Host ""
        } catch {
            Write-Host "   ERROR accediendo a endpoint: $_" -ForegroundColor Yellow
            Write-Host ""
        }
    } else {
        Write-Host "   ERROR - No se obtuvo token" -ForegroundColor Red
        Write-Host ""
    }
} catch {
    Write-Host "   ERROR - No se pudo obtener token: $_" -ForegroundColor Red
    Write-Host ""
}

Write-Host "=================================================="
Write-Host "             PRUEBA COMPLETADA"
Write-Host "=================================================="
Write-Host ""
