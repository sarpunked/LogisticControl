# Guía de Pruebas - Aplicación Backend TPI

## Estado Actual ✅

La aplicación está **completamente operativa** y lista para pruebas. Todos los 6 microservicios están corriendo:

- ✅ **PostgreSQL 16** - Base de datos central
- ✅ **Keycloak 26.0** - Servicio de autenticación OAuth2/JWT
- ✅ **API Gateway** - Enrutador de peticiones
- ✅ **ms-logistica** - Módulo de logística (Puerto 8083)
- ✅ **ms-costos** - Módulo de costos (Puerto 8081)
- ✅ **ms-flota** - Módulo de flota (Puerto 18082)

---

## 1. Verificación Rápida

Para verificar que todo está funcionando correctamente, ejecuta:

```powershell
.\test-todo.ps1
```

Este script verificará:
- Estado de todos los contenedores Docker
- Conectividad a la base de datos
- Generación de token JWT
- Acceso a los endpoints protegidos

---

## 2. Pruebas desde Terminal PowerShell

### 2.1 Obtener Token JWT

```powershell
$tokenResponse = Invoke-RestMethod `
    -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
    -Method POST `
    -ContentType "application/x-www-form-urlencoded" `
    -Body "client_id=tpi-api-gateway&client_secret=tpi-gateway-secret&username=admin1&password=admin123&grant_type=password"

$token = $tokenResponse.access_token
Write-Host "Token obtenido: $token"
```

### 2.2 Listar Clientes

```powershell
$headers = @{ "Authorization" = "Bearer $token" }
Invoke-RestMethod `
    -Uri "http://localhost:8083/clientes" `
    -Method GET `
    -Headers $headers
```

### 2.3 Listar Solicitudes

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8083/solicitudes" `
    -Method GET `
    -Headers $headers
```

### 2.4 Listar Ubicaciones

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8083/ubicaciones" `
    -Method GET `
    -Headers $headers
```

---

## 3. Credenciales de Acceso

### Usuario Administrador
- **Usuario:** admin1
- **Contraseña:** admin123
- **Rol:** ADMINISTRADOR

### Usuario Cliente
- **Usuario:** cliente1
- **Contraseña:** cliente123
- **Rol:** CLIENTE

### Usuario Transportista
- **Usuario:** transportista1
- **Contraseña:** transportista123
- **Rol:** TRANSPORTISTA

---

## 4. Endpoints Disponibles

### ms-logistica (Puerto 8083)
- `GET /solicitudes` - Listar solicitudes
- `POST /solicitudes/crear` - Crear nueva solicitud
- `GET /clientes` - Listar clientes
- `GET /ubicaciones` - Listar ubicaciones
- `GET /actuator/health` - Health check

### ms-costos (Puerto 8081)
- Endpoints de gestión de costos

### ms-flota (Puerto 18082)
- Endpoints de gestión de flota

### API Gateway (Puerto 8080)
- Enruta las peticiones a los microservicios correspondientes

---

## 5. Pruebas con Postman

Importa la colección desde:
```
Postman-Collection.json
```

Esta colección incluye:
- Autenticación con Keycloak
- Ejemplos de todas las operaciones CRUD
- Ambientes preconfigurados

---

## 6. Datos de Prueba

La base de datos incluye datos iniciales:

### Clientes (3)
- Juan García
- Maria López
- Pedro Martínez

### Ubicaciones (5)
- Buenos Aires
- Rosario
- Córdoba
- La Plata
- Quilmes

### Tipos de Solicitud (5)
- PENDIENTE
- CONFIRMADA
- EN_TRAYECTO
- ENTREGADA
- CANCELADA

---

## 7. Validación de Funcionalidades

### ✅ Autenticación
El sistema usa OAuth2/JWT con Keycloak. Todos los endpoints requieren un token válido.

### ✅ Base de Datos
PostgreSQL está sincronizado con 3 esquemas:
- `logistica` - Tablas de logística
- `costos` - Tablas de costos
- `flota` - Tablas de flota

### ✅ Google Maps Integration
El módulo ms-logistica está configurado con la API de Google Maps para calcular distancias y tiempos.

### ✅ Seguridad
Todos los endpoints están protegidos con autenticación JWT (excepto `/actuator/**` que requiere autenticación explícita).

---

## 8. Troubleshooting

### Si un servicio no responde:

```powershell
# Ver estado de contenedores
docker ps

# Ver logs de un servicio
docker logs ms-logistica
docker logs keycloak
docker logs postgres-db

# Reiniciar un servicio
docker restart ms-logistica
```

### Si PostgreSQL no conecta:

```powershell
# Verificar conexión
docker exec postgres-db psql -U admin -d backend_db -c "SELECT 1"

# Ver datos
docker exec postgres-db psql -U admin -d backend_db -c "SELECT * FROM logistica.clientes;"
```

### Si Keycloak no genera tokens:

```powershell
# Reimportar el realm
.\import-realm.ps1
```

---

## 9. Documentación Completa

- `INICIO_RAPIDO.md` - Guía de inicio rápido
- `COMO_PROBAR_CON_JWT.md` - Ejemplos detallados con JWT
- `GUIA_EJECUTAR.md` - Guía completa de ejecución
- `CAMBIOS_REALIZADOS.md` - Listado de cambios realizados
- `APP_LISTA.md` - Estado de la aplicación

---

## 10. URLs de Acceso

- **Keycloak Admin**: http://localhost:8084/admin
  - Usuario: admin
  - Contraseña: admin123

- **ms-logistica**: http://localhost:8083

- **ms-costos**: http://localhost:8081

- **ms-flota**: http://localhost:18082

- **API Gateway**: http://localhost:8080

---

## 11. Flujo Básico de Prueba

```
1. Ejecutar: .\test-todo.ps1
2. Verificar que todos los servicios estén OK
3. Obtener token JWT:
   $token = (Invoke-RestMethod -Uri "..." -Method POST -Body "...").access_token
4. Usar el token para consultar endpoints:
   Invoke-RestMethod -Uri "http://localhost:8083/solicitudes" -Headers @{"Authorization"="Bearer $token"}
5. Ver resultados
```

---

## 12. Contacto y Soporte

Para dudas o problemas:
- Consultar logs: `docker logs [nombre-servicio]`
- Revisar configuración: `docker-compose.yml`
- Consultar propiedades: `**/application-docker.properties`

---

**Última actualización:** 17 de Noviembre de 2025
**Estado:** ✅ Completamente Operativa
