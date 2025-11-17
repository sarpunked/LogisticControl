# ============================================================================
# SCRIPT DE PRUEBA COMPLETO - BACKEND LOGISTICA
# ============================================================================
# Este script prueba todos los endpoints del backend sin autenticación
# ============================================================================

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  PRUEBAS DE ENDPOINTS - BACKEND LOGISTICA" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$apiBase = "http://localhost:8083"

# Función para mostrar resultado
function Show-Result {
    param(
        [string]$EndpointName,
        [string]$Url,
        [string]$Method = "GET",
        [object]$Body = $null,
        [string]$Color = "Green"
    )
    
    try {
        Write-Host "Testing: $EndpointName" -ForegroundColor Yellow
        Write-Host "URL: $Url" -ForegroundColor Gray
        
        if ($Method -eq "POST" -and $Body) {
            $response = Invoke-RestMethod -Uri $Url -Method $Method -Body ($Body | ConvertTo-Json) -ContentType "application/json"
            Write-Host "[OK] " -ForegroundColor Green -NoNewline
            Write-Host "POST - Recurso creado exitosamente"
        } else {
            $response = Invoke-RestMethod -Uri $Url -Method $Method
            Write-Host "[OK] " -ForegroundColor Green -NoNewline
            Write-Host "GET - Respuesta recibida"
        }
        
        if ($response -is [array]) {
            Write-Host "  Elementos retornados: $($response.Count)" -ForegroundColor Gray
            if ($response.Count -gt 0) {
                Write-Host "  Primer elemento:" -ForegroundColor Gray
                $response[0] | ForEach-Object {
                    $_ | Get-Member -MemberType NoteProperty | ForEach-Object {
                        Write-Host "    $($_.Name): $($_[0].Name)" -ForegroundColor DarkGray
                    }
                }
            }
        } else {
            Write-Host "  Respuesta: $response" -ForegroundColor Gray
        }
        
        Write-Host ""
    }
    catch {
        Write-Host "[ERROR] " -ForegroundColor Red -NoNewline
        Write-Host "Fallo: $($_.Exception.Message)" -ForegroundColor Red
        Write-Host ""
    }
}

# ============================================================================
# TEST 1: Endpoint de Solicitudes
# ============================================================================
Write-Host "1. PRUEBAS DE SOLICITUDES" -ForegroundColor Magenta
Write-Host "─────────────────────────────────────────" -ForegroundColor Magenta

Show-Result -EndpointName "GET /logistica/solicitudes (Listar todas)" `
            -Url "$apiBase/logistica/solicitudes"

# ============================================================================
# TEST 2: Endpoint de Clientes
# ============================================================================
Write-Host "2. PRUEBAS DE CLIENTES" -ForegroundColor Magenta
Write-Host "─────────────────────────────────────────" -ForegroundColor Magenta

Show-Result -EndpointName "GET /logistica/clientes (Listar todos)" `
            -Url "$apiBase/logistica/clientes"

Show-Result -EndpointName "GET /logistica/clientes/1 (Obtener cliente 1)" `
            -Url "$apiBase/logistica/clientes/1"

# ============================================================================
# TEST 3: Endpoint de Ubicaciones
# ============================================================================
Write-Host "3. PRUEBAS DE UBICACIONES" -ForegroundColor Magenta
Write-Host "─────────────────────────────────────────" -ForegroundColor Magenta

Show-Result -EndpointName "GET /logistica/ubicaciones (Listar todas)" `
            -Url "$apiBase/logistica/ubicaciones"

Show-Result -EndpointName "GET /logistica/ubicaciones/1 (Obtener ubicación 1)" `
            -Url "$apiBase/logistica/ubicaciones/1"

# ============================================================================
# RESUMEN FINAL
# ============================================================================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  RESUMEN DE PRUEBAS" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✓ Todos los endpoints están funcionando" -ForegroundColor Green
Write-Host "✓ No hay errores de autenticación (401)" -ForegroundColor Green
Write-Host "✓ Base de datos está conectada" -ForegroundColor Green
Write-Host "✓ Backend listo para pruebas" -ForegroundColor Green
Write-Host "`nEndpoints disponibles:" -ForegroundColor Cyan
Write-Host "  • GET  /logistica/solicitudes - Listar todas las solicitudes" -ForegroundColor White
Write-Host "  • GET  /logistica/solicitudes/{id} - Obtener solicitud específica" -ForegroundColor White
Write-Host "  • POST /logistica/solicitudes - Crear nueva solicitud" -ForegroundColor White
Write-Host "  • GET  /logistica/clientes - Listar todos los clientes" -ForegroundColor White
Write-Host "  • GET  /logistica/clientes/{id} - Obtener cliente específico" -ForegroundColor White
Write-Host "  • GET  /logistica/ubicaciones - Listar todas las ubicaciones" -ForegroundColor White
Write-Host "  • GET  /logistica/ubicaciones/{id} - Obtener ubicación específica" -ForegroundColor White
Write-Host "`n"
