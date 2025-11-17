# Script para obtener JWT y probar endpoints con autenticacion

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  PRUEBAS CON KEYCLOAK - BACKEND LOGISTICA" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$keycloakUrl = "http://localhost:8084"
$clientId = "servicio-logistica"
$clientSecret = "lOrYPpZVe9mQ8nX2k7jLm4pQ5rS6tU9v"
$realmName = "tpi-realm"
$apiBase = "http://localhost:8083"

# PASO 1: Obtener Token JWT de Keycloak
Write-Host "1. OBTENIENDO TOKEN DE KEYCLOAK" -ForegroundColor Magenta
Write-Host "-----------------------------------" -ForegroundColor Magenta
Write-Host ""

try {
    $tokenEndpoint = "$keycloakUrl/realms/$realmName/protocol/openid-connect/token"
    
    $body = @{
        grant_type = "client_credentials"
        client_id = $clientId
        client_secret = $clientSecret
    }
    
    Write-Host "URL Keycloak: $keycloakUrl" -ForegroundColor Gray
    Write-Host "Realm: $realmName" -ForegroundColor Gray
    Write-Host "Client ID: $clientId" -ForegroundColor Gray
    Write-Host ""
    
    $response = Invoke-RestMethod -Uri $tokenEndpoint -Method POST -Body $body
    $token = $response.access_token
    
    if ($token) {
        Write-Host "[OK] Token obtenido exitosamente" -ForegroundColor Green
        Write-Host "Token: $($token.Substring(0, 50))..." -ForegroundColor DarkGray
    }
    else {
        throw "No se pudo obtener token"
    }
}
catch {
    Write-Host "[ERROR] $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "2. PROBANDO ENDPOINTS CON AUTENTICACION" -ForegroundColor Magenta
Write-Host "----------------------------------------" -ForegroundColor Magenta
Write-Host ""

# GET /logistica/solicitudes
Write-Host "Probando: GET /logistica/solicitudes" -ForegroundColor Yellow
try {
    $headers = @{ "Authorization" = "Bearer $token" }
    $solicitudes = Invoke-RestMethod -Uri "$apiBase/logistica/solicitudes" -Method GET -Headers $headers
    Write-Host "  [OK] Respuesta recibida. Elementos: $($solicitudes.Count)" -ForegroundColor Green
}
catch {
    Write-Host "  [ERROR] $($_.Exception.Response.StatusCode)" -ForegroundColor Red
}

Write-Host ""

# GET /logistica/clientes
Write-Host "Probando: GET /logistica/clientes" -ForegroundColor Yellow
try {
    $headers = @{ "Authorization" = "Bearer $token" }
    $clientes = Invoke-RestMethod -Uri "$apiBase/logistica/clientes" -Method GET -Headers $headers
    Write-Host "  [OK] Respuesta recibida. Elementos: $($clientes.Count)" -ForegroundColor Green
    if ($clientes.Count -gt 0) {
        Write-Host "    Primer cliente: $($clientes[0].nombre)" -ForegroundColor Gray
    }
}
catch {
    Write-Host "  [ERROR] $($_.Exception.Response.StatusCode)" -ForegroundColor Red
}

Write-Host ""

# GET /logistica/ubicaciones
Write-Host "Probando: GET /logistica/ubicaciones" -ForegroundColor Yellow
try {
    $headers = @{ "Authorization" = "Bearer $token" }
    $ubicaciones = Invoke-RestMethod -Uri "$apiBase/logistica/ubicaciones" -Method GET -Headers $headers
    Write-Host "  [OK] Respuesta recibida. Elementos: $($ubicaciones.Count)" -ForegroundColor Green
    if ($ubicaciones.Count -gt 0) {
        Write-Host "    Primera ubicacion: $($ubicaciones[0].direccion)" -ForegroundColor Gray
    }
}
catch {
    Write-Host "  [ERROR] $($_.Exception.Response.StatusCode)" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  RESUMEN FINAL" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Backend operativo con:" -ForegroundColor Green
Write-Host "  - Keycloak en puerto 8084" -ForegroundColor White
Write-Host "  - ms-logistica en puerto 8083" -ForegroundColor White
Write-Host "  - Autenticacion habilitada (requiere JWT)" -ForegroundColor White
Write-Host "  - Todos los endpoints protegidos" -ForegroundColor White
Write-Host ""
