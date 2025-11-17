#!/usr/bin/env pwsh
# Script para importar el realm a Keycloak

Clear-Host

Write-Host "Importando Realm TPI a Keycloak..." -ForegroundColor Cyan
Write-Host ""

# Paso 1: Obtener token de admin
Write-Host "Paso 1: Obteniendo token de admin..." -ForegroundColor Yellow
try {
    $adminToken = Invoke-RestMethod `
        -Uri "http://localhost:8084/realms/master/protocol/openid-connect/token" `
        -Method POST `
        -ContentType "application/x-www-form-urlencoded" `
        -Body "client_id=admin-cli&username=admin&password=admin123&grant_type=password" `
        -ErrorAction Stop
    
    Write-Host "OK - Token obtenido" -ForegroundColor Green
    $token = $adminToken.access_token
} catch {
    Write-Host "ERROR - No se pudo obtener token de admin" -ForegroundColor Red
    Write-Host $_ -ForegroundColor Red
    exit 1
}

Write-Host ""

# Paso 2: Cargar el archivo del realm
Write-Host "Paso 2: Cargando archivo del realm..." -ForegroundColor Yellow
$realmFile = "c:\Users\Usuario\Desktop\tp-backend\tp-backend-terminado\tp-backend\keycloak-config\tpi-realm.json"
try {
    $realmJson = Get-Content $realmFile -Raw -ErrorAction Stop
    Write-Host "OK - Archivo cargado" -ForegroundColor Green
} catch {
    Write-Host "ERROR - No se pudo cargar archivo del realm" -ForegroundColor Red
    Write-Host $_ -ForegroundColor Red
    exit 1
}

Write-Host ""

# Paso 3: Importar el realm
Write-Host "Paso 3: Importando realm a Keycloak..." -ForegroundColor Yellow
try {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    $response = Invoke-RestMethod `
        -Uri "http://localhost:8084/admin/realms" `
        -Method POST `
        -Headers $headers `
        -Body $realmJson `
        -ErrorAction Stop
    
    Write-Host "OK - Realm importado exitosamente" -ForegroundColor Green
} catch {
    # Keycloak devuelve un error 201 Created pero PowerShell lo interpreta como error
    $statusCode = $_.Exception.Response.StatusCode.Value__
    if ($statusCode -eq 201 -or $statusCode -eq 204) {
        Write-Host "OK - Realm importado exitosamente (status: $statusCode)" -ForegroundColor Green
    } elseif ($_.Exception.Message -like "*409*" -or $_.Exception.Message -like "*Conflict*") {
        Write-Host "INFO - El realm ya existe (409 Conflict)" -ForegroundColor Yellow
    } else {
        Write-Host "ERROR - No se pudo importar el realm" -ForegroundColor Red
        Write-Host $_ -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "=================================================="
Write-Host "     IMPORTACION COMPLETADA"
Write-Host "=================================================="
Write-Host ""
Write-Host "El realm 'tpi-realm' debe estar disponible en:"
Write-Host "   http://localhost:8084/admin/realms/tpi-realm"
Write-Host ""
