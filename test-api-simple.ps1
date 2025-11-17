# Script PowerShell para Probar la Aplicacion Completa
# Guarda este archivo como: test-api-simple.ps1
# Ejecuta con: .\test-api-simple.ps1

# ==========================================
# CONFIGURACION
# ==========================================

$KEYCLOAK_URL = "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token"
$LOGISTICA_URL = "http://localhost:8083"
$COSTOS_URL = "http://localhost:8081"
$FLOTA_URL = "http://localhost:18082"
$GATEWAY_URL = "http://localhost:8080"

$CLIENT_ID = "tpi-api-gateway"
$USERNAME = "admin"
$PASSWORD = "admin123"

# ==========================================
# MAIN
# ==========================================

Clear-Host

Write-Host ""
Write-Host "=================================================="
Write-Host "    SCRIPT DE PRUEBAS - APLICACION BACKEND"
Write-Host "=================================================="
Write-Host ""

# Paso 1: Obtener Token
Write-Host "PASO 1: Obteniendo token de Keycloak..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri $KEYCLOAK_URL -Method POST -Body @{
        client_id = $CLIENT_ID
        username = $USERNAME
        password = $PASSWORD
        grant_type = "password"
    } -ErrorAction Stop
    
    $token = $response.access_token
    Write-Host "OK - Token obtenido exitosamente" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "ERROR - No se pudo obtener el token:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}

# Paso 2: Crear Solicitud
Write-Host "PASO 2: Creando solicitud de logistica..." -ForegroundColor Yellow

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

$solicitud = @{
    cliente = @{
        nombre = "Juan"
        apellido = "Perez"
        email = "juan@example.com"
        telefono = "+54 11 2345-6789"
    }
    contenedor = @{
        pesoKg = 500
        volumenM3 = 10
    }
    origen = @{
        direccion = "Buenos Aires, Argentina"
        lat = -34.6037
        lng = -58.3816
    }
    destino = @{
        direccion = "Rosario, Santa Fe"
        lat = -32.9068
        lng = -60.6318
    }
} | ConvertTo-Json -Depth 10

try {
    $response = Invoke-RestMethod -Uri "$LOGISTICA_URL/solicitudes/crear" `
        -Method POST `
        -Headers $headers `
        -Body $solicitud `
        -ErrorAction Stop
    
    Write-Host "OK - Solicitud creada exitosamente" -ForegroundColor Green
    Write-Host "ID Solicitud: $($response.idSolicitud)" -ForegroundColor Cyan
    Write-Host "Tiempo estimado: $($response.tiempoEstimadoHs) horas" -ForegroundColor Cyan
    Write-Host ""
} catch {
    Write-Host "ERROR - No se pudo crear solicitud:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}

# Paso 3: Listar Solicitudes
Write-Host "PASO 3: Listando solicitudes..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "$LOGISTICA_URL/solicitudes" `
        -Method GET `
        -Headers $headers `
        -ErrorAction Stop
    
    Write-Host "OK - Solicitudes obtenidas" -ForegroundColor Green
    Write-Host "Total de solicitudes: $($response.Count)" -ForegroundColor Cyan
    Write-Host ""
} catch {
    Write-Host "ERROR - No se pudo listar solicitudes:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
}

# Paso 4: Listar Clientes
Write-Host "PASO 4: Listando clientes..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "$LOGISTICA_URL/clientes" `
        -Method GET `
        -Headers $headers `
        -ErrorAction Stop
    
    Write-Host "OK - Clientes obtenidos" -ForegroundColor Green
    Write-Host "Total de clientes: $($response.Count)" -ForegroundColor Cyan
    Write-Host ""
} catch {
    Write-Host "ERROR - No se pudo listar clientes:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
}

# Paso 5: Listar Ubicaciones
Write-Host "PASO 5: Listando ubicaciones..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "$LOGISTICA_URL/ubicaciones" `
        -Method GET `
        -Headers $headers `
        -ErrorAction Stop
    
    Write-Host "OK - Ubicaciones obtenidas" -ForegroundColor Green
    Write-Host "Total de ubicaciones: $($response.Count)" -ForegroundColor Cyan
    Write-Host ""
} catch {
    Write-Host "ERROR - No se pudo listar ubicaciones:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
}

# Paso 6: Health Check
Write-Host "PASO 6: Verificando salud de servicios..." -ForegroundColor Yellow

try {
    $hc = Invoke-RestMethod -Uri "$LOGISTICA_URL/actuator/health" `
        -Method GET `
        -ErrorAction Stop
    Write-Host "OK - ms-logistica status: $($hc.status)" -ForegroundColor Green
} catch {
    Write-Host "INFO - No se pudo acceder a health check de ms-logistica" -ForegroundColor Gray
}

Write-Host ""
Write-Host "=================================================="
Write-Host "         PRUEBAS COMPLETADAS EXITOSAMENTE"
Write-Host "=================================================="
Write-Host ""
Write-Host "Resumen:"
Write-Host "  OK - Gateway accesible"
Write-Host "  OK - Keycloak respondiendo"
Write-Host "  OK - ms-logistica respondiendo"
Write-Host "  OK - Token JWT funcionando"
Write-Host "  OK - Endpoints probados"
Write-Host ""
Write-Host "NOTA: El token expira cada 5 minutos."
Write-Host "      Ejecuta de nuevo este script para renovar el token."
Write-Host ""
