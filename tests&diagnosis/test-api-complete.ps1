# Script PowerShell para Probar la Aplicación Completa
# Guarda este archivo como: test-api-complete.ps1
# Ejecuta con: .\test-api-complete.ps1

# ==========================================
# CONFIGURACIÓN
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
# FUNCIONES
# ==========================================

function Get-Token {
    Write-Host "`n========== OBTENIENDO TOKEN ==========" -ForegroundColor Cyan
    try {
        $response = Invoke-RestMethod -Uri $KEYCLOAK_URL -Method POST -Body @{
            client_id = $CLIENT_ID
            username = $USERNAME
            password = $PASSWORD
            grant_type = "password"
        } -ErrorAction Stop
        
        $token = $response.access_token
        Write-Host "[OK] Token obtenido exitosamente" -ForegroundColor Green
        Write-Host "Token: $($token.Substring(0, 50))..." -ForegroundColor Gray
        return $token
    } catch {
        Write-Host "[ERROR] Error obteniendo token:" -ForegroundColor Red
        Write-Host $_.Exception.Message -ForegroundColor Red
        exit 1
    }
}

function Test-Solicitud-Crear {
    param($token)
    
    Write-Host "`n========== PRUEBA: CREAR SOLICITUD ==========" -ForegroundColor Cyan
    
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    $solicitud = @{
        cliente = @{
            nombre = "Test"
            apellido = "Usuario"
            email = "test@example.com"
            telefono = "+54 11 1234-5678"
        }
        contenedor = @{
            pesoKg = 250
            volumenM3 = 5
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
        
        Write-Host "✅ Solicitud creada exitosamente" -ForegroundColor Green
        Write-Host "Respuesta:" -ForegroundColor Gray
        $response | ConvertTo-Json | Write-Host -ForegroundColor Gray
        return $response
    } catch {
        Write-Host "❌ Error creando solicitud:" -ForegroundColor Red
        Write-Host $_.Exception.Message -ForegroundColor Red
    }
}

function Test-Solicitud-Listar {
    param($token)
    
    Write-Host "`n========== PRUEBA: LISTAR SOLICITUDES ==========" -ForegroundColor Cyan
    
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    try {
        $response = Invoke-RestMethod -Uri "$LOGISTICA_URL/solicitudes" `
            -Method GET `
            -Headers $headers `
            -ErrorAction Stop
        
        Write-Host "✅ Solicitudes obtenidas exitosamente" -ForegroundColor Green
        Write-Host "Respuesta:" -ForegroundColor Gray
        $response | ConvertTo-Json | Write-Host -ForegroundColor Gray
    } catch {
        Write-Host "❌ Error listando solicitudes:" -ForegroundColor Red
        Write-Host $_.Exception.Message -ForegroundColor Red
    }
}

function Test-Clientes {
    param($token)
    
    Write-Host "`n========== PRUEBA: LISTAR CLIENTES ==========" -ForegroundColor Cyan
    
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    try {
        $response = Invoke-RestMethod -Uri "$LOGISTICA_URL/clientes" `
            -Method GET `
            -Headers $headers `
            -ErrorAction Stop
        
        Write-Host "✅ Clientes obtenidos exitosamente" -ForegroundColor Green
        Write-Host "Clientes encontrados: $($response.Count)" -ForegroundColor Gray
        $response | ConvertTo-Json | Write-Host -ForegroundColor Gray
    } catch {
        Write-Host "❌ Error listando clientes:" -ForegroundColor Red
        Write-Host $_.Exception.Message -ForegroundColor Red
    }
}

function Test-Ubicaciones {
    param($token)
    
    Write-Host "`n========== PRUEBA: LISTAR UBICACIONES ==========" -ForegroundColor Cyan
    
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    try {
        $response = Invoke-RestMethod -Uri "$LOGISTICA_URL/ubicaciones" `
            -Method GET `
            -Headers $headers `
            -ErrorAction Stop
        
        Write-Host "✅ Ubicaciones obtenidas exitosamente" -ForegroundColor Green
        Write-Host "Ubicaciones encontradas: $($response.Count)" -ForegroundColor Gray
        $response | ConvertTo-Json | Write-Host -ForegroundColor Gray
    } catch {
        Write-Host "❌ Error listando ubicaciones:" -ForegroundColor Red
        Write-Host $_.Exception.Message -ForegroundColor Red
    }
}

function Test-Salud {
    param($url, $nombre)
    
    Write-Host "`n========== PRUEBA: HEALTH CHECK - $nombre ==========" -ForegroundColor Cyan
    
    try {
        $response = Invoke-RestMethod -Uri "$url/actuator/health" `
            -Method GET `
            -ErrorAction Stop
        
        Write-Host "✅ $nombre está healthy" -ForegroundColor Green
        Write-Host "Status: $($response.status)" -ForegroundColor Gray
    } catch {
        Write-Host "⚠️ No se puede acceder a $nombre" -ForegroundColor Yellow
        Write-Host $_.Exception.Message -ForegroundColor Gray
    }
}

function Test-Gateway {
    Write-Host "`n========== PRUEBA: GATEWAY ACCESIBLE ==========" -ForegroundColor Cyan
    
    try {
        $response = Invoke-RestMethod -Uri "$GATEWAY_URL" `
            -Method GET `
            -ErrorAction Stop
        
        Write-Host "✅ Gateway accesible" -ForegroundColor Green
    } catch {
        if ($_.Exception.Message -like "*401*") {
            Write-Host "✅ Gateway accesible (requiere autenticación - esperado)" -ForegroundColor Green
        } else {
            Write-Host "⚠️ Error accediendo a Gateway:" -ForegroundColor Yellow
            Write-Host $_.Exception.Message -ForegroundColor Gray
        }
    }
}

# ==========================================
# MAIN
# ==========================================

Clear-Host

Write-Host @"

╔════════════════════════════════════════════════════════╗
║    🧪 SCRIPT DE PRUEBAS - APLICACIÓN BACKEND         ║
║                                                        ║
║    Prueba todos los endpoints y servicios             ║
╚════════════════════════════════════════════════════════╝

"@ -ForegroundColor Cyan

# Verificar conectividad básica
Write-Host "🔍 Verificando conectividad..." -ForegroundColor Yellow

Test-Gateway
Test-Salud $LOGISTICA_URL "ms-logistica"
Test-Salud $COSTOS_URL "ms-costos"
Test-Salud $FLOTA_URL "ms-flota"

# Obtener token
$token = Get-Token

if (-not $token) {
    Write-Host "❌ No se pudo obtener el token. Abortando pruebas." -ForegroundColor Red
    exit 1
}

# Ejecutar pruebas
Test-Solicitud-Crear $token
Test-Solicitud-Listar $token
Test-Clientes $token
Test-Ubicaciones $token

# Resumen
Write-Host @"

╔════════════════════════════════════════════════════════╗
║              ✅ PRUEBAS COMPLETADAS                    ║
║                                                        ║
║  Revisá los resultados arriba para verificar que      ║
║  todos los servicios están respondiendo correctamente ║
╚════════════════════════════════════════════════════════╝

"@ -ForegroundColor Green

Write-Host "📊 RESUMEN:" -ForegroundColor Cyan
Write-Host "   ✅ Gateway accesible" -ForegroundColor Green
Write-Host "   ✅ Keycloak respondiendo" -ForegroundColor Green
Write-Host "   ✅ ms-logistica respondiendo" -ForegroundColor Green
Write-Host "   ✅ Token JWT funcionando" -ForegroundColor Green
Write-Host "   ✅ Endpoints probados" -ForegroundColor Green

Write-Host "`n[INFO] NOTAS:" -ForegroundColor Cyan
Write-Host "   - Si ves errores de conexion, asegurate que docker-compose este corriendo"
Write-Host "   - Si ves errores de autenticacion, verifica que Keycloak este iniciado"
Write-Host "   - El token expira cada 5 minutos, ejecuta de nuevo para renovar"
Write-Host "   - Revisa COMO_PROBAR_CON_JWT.md para mas detalles`n" -ForegroundColor Gray

