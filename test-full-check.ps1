# Script: prueba completa de microservicios
# - Obtiene token client_credentials
# - Verifica health endpoints
# - Verifica endpoints protegidos con JWT
# - En caso de fallo, vuelca logs del contenedor relacionado

$ErrorActionPreference = 'Continue'

Write-Host "\n==== PRUEBA COMPLETA DE MICROSERVICIOS ====" -ForegroundColor Cyan

$keycloak = 'http://localhost:8084'
$realm = 'tpi-realm'
$clientId = 'servicio-logistica'
$clientSecret = 'aME7k5DeLAkWpuFEWe5iKnwpUfoV4e3G'

# Intentar obtener token
Write-Host "Obteniendo token client_credentials para cliente: $clientId" -ForegroundColor Yellow
$token = $null
try {
    $resp = Invoke-RestMethod -Uri "$keycloak/realms/$realm/protocol/openid-connect/token" -Method POST -Body @{ grant_type='client_credentials'; client_id=$clientId; client_secret=$clientSecret } -TimeoutSec 15
    $token = $resp.access_token
    if ($token) { Write-Host "Token obtenido. longitud: $($token.Length)" -ForegroundColor Green }
} catch {
    Write-Host "ERROR al obtener token: $($_.Exception.Message)" -ForegroundColor Red
}

# Mapeo de endpoints a contenedores para logs
$checks = @(
    @{ name='Keycloak root'; url="$keycloak/"; auth=$false; container='keycloak' },
    @{ name='Gateway health'; url='http://localhost:8080/actuator/health'; auth=$false; container='gateway' },
    @{ name='ms-logistica health'; url='http://localhost:8083/actuator/health'; auth=$false; container='ms-logistica' },
    @{ name='ms-costos health'; url='http://localhost:8081/actuator/health'; auth=$false; container='ms-costos' },
    @{ name='ms-flota health'; url='http://localhost:18082/actuator/health'; auth=$false; container='ms-flota' },

    @{ name='ms-logistica clientes'; url='http://localhost:8083/logistica/clientes'; auth=$true; container='ms-logistica' },
    @{ name='ms-costos calculos-costo'; url='http://localhost:8081/calculos-costo'; auth=$true; container='ms-costos' },
    @{ name='ms-flota transportistas'; url='http://localhost:18082/transportistas'; auth=$true; container='ms-flota' },
    @{ name='Gateway -> logistica via gateway'; url='http://localhost:8080/api/logistica/clientes'; auth=$true; container='gateway' }
)

$results = @()

foreach ($c in $checks) {
    Write-Host "\n-- Comprobando: $($c.name) -> $($c.url)" -ForegroundColor Yellow
    $headers = @{}
    if ($c.auth) {
        if (-not $token) {
            Write-Host "  Saltando (no hay token)" -ForegroundColor Magenta
            $results += @{ name=$c.name; url=$c.url; ok=$false; code='NO_TOKEN'; container=$c.container }
            continue
        }
        $headers = @{ Authorization = "Bearer $token" }
    }

    try {
        $resp = Invoke-RestMethod -Uri $c.url -Method GET -Headers $headers -TimeoutSec 15
        # Si llegamos acá, OK
        Write-Host "  [OK] Respuesta recibida" -ForegroundColor Green
        # contar elementos si es array
        if ($resp -is [System.Array]) { Write-Host "    Elementos: $($resp.Count)" -ForegroundColor Gray }
        $results += @{ name=$c.name; url=$c.url; ok=$true; code=200; container=$c.container }
    } catch {
        $code = 'N/A'
        if ($_.Exception.Response) { $code = $_.Exception.Response.StatusCode.Value__ }
        Write-Host "  [FAIL] HTTP $code - $($_.Exception.Message)" -ForegroundColor Red
        $results += @{ name=$c.name; url=$c.url; ok=$false; code=$code; container=$c.container }
        # Volcar ultimos logs del contenedor
        Write-Host "  === Últimos logs del contenedor '$($c.container)' ===" -ForegroundColor DarkYellow
        try {
            docker logs $($c.container) 2>&1 | Select-Object -Last 120 | ForEach-Object { Write-Host "    $_" }
        } catch {
            Write-Host "    No se pudo obtener logs del contenedor $($c.container): $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

# Resumen
Write-Host "\n==== RESUMEN ====" -ForegroundColor Cyan
$failed = $results | Where-Object { -not $_.ok }
if ($failed.Count -eq 0) {
    Write-Host "Todos los checks pasaron correctamente." -ForegroundColor Green
} else {
    Write-Host "Algunos checks fallaron: $($failed.Count)" -ForegroundColor Red
    foreach ($f in $failed) {
        Write-Host " - $($f.name) => HTTP $($f.code) - contenedor: $($f.container)" -ForegroundColor Yellow
    }
}

# Guardar resultado
$results | ConvertTo-Json -Depth 5 | Out-File -FilePath test-full-check-result.json -Encoding utf8
Write-Host "Resultados guardados en test-full-check-result.json" -ForegroundColor Cyan

Write-Host "\nFin de la prueba completa." -ForegroundColor Cyan
