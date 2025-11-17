# Configuración de Keycloak para el Proyecto

Este documento explica cómo configurar Keycloak para autenticación y autorización en el proyecto.

## 🚀 Inicio Rápido

### 1. Levantar los servicios

```bash
docker-compose up -d
```

### 2. Acceder a Keycloak

- URL: http://localhost:8084
- Usuario: `admin`
- Contraseña: `admin123`

## 📋 Configuración de Keycloak

### Paso 1: Crear el Realm

1. En la consola de Keycloak, haz clic en el menú desplegable de realms (arriba a la izquierda)
2. Selecciona "Create Realm"
3. Nombre del realm: `tpi-realm`
4. Haz clic en "Create"

### Paso 2: Crear los Roles

1. Ve a "Realm roles" en el menú lateral
2. Crea los siguientes roles haciendo clic en "Create role":
   - **CLIENTE**: Para usuarios que pueden crear solicitudes y consultar estados
   - **ADMINISTRADOR**: Para usuarios con acceso completo al sistema
   - **TRANSPORTISTA**: Para usuarios que manejan los tramos de transporte

### Paso 3: Crear el Client

1. Ve a "Clients" en el menú lateral
2. Haz clic en "Create client"
3. Configura:
   - **Client ID**: `tpi-api-gateway`
   - **Client type**: OpenID Connect
   - Haz clic en "Next"
4. En "Capability config":
   - ✅ Client authentication: ON
   - ✅ Authorization: ON
   - ✅ Standard flow: ON
   - ✅ Direct access grants: ON
5. Haz clic en "Save"

### Paso 4: Configurar el Client

1. En la pestaña "Settings" del client:
   - **Valid redirect URIs**: `http://localhost:8080/*`
   - **Valid post logout redirect URIs**: `http://localhost:8080/*`
   - **Web origins**: `http://localhost:8080`
2. Guarda los cambios

### Paso 5: Crear Usuarios de Prueba

#### Usuario Cliente
1. Ve a "Users" → "Create new user"
2. Username: `cliente1`
3. Email: `cliente@test.com`
4. First name: `Cliente`
5. Last name: `Test`
6. Guarda
7. Ve a la pestaña "Credentials"
   - Set password: `cliente123`
   - Temporary: OFF
8. Ve a la pestaña "Role mappings"
   - Asigna el rol **CLIENTE**

#### Usuario Administrador
1. Ve a "Users" → "Create new user"
2. Username: `admin1`
3. Email: `admin@test.com`
4. First name: `Admin`
5. Last name: `Test`
6. Guarda
7. Ve a la pestaña "Credentials"
   - Set password: `admin123`
   - Temporary: OFF
8. Ve a la pestaña "Role mappings"
   - Asigna el rol **ADMINISTRADOR**

#### Usuario Transportista
1. Ve a "Users" → "Create new user"
2. Username: `transportista1`
3. Email: `transportista@test.com`
4. First name: `Transportista`
5. Last name: `Test`
6. Guarda
7. Ve a la pestaña "Credentials"
   - Set password: `trans123`
   - Temporary: OFF
8. Ve a la pestaña "Role mappings"
   - Asigna el rol **TRANSPORTISTA**

## 🔑 Obtener Token de Acceso

### Usando cURL

```bash
# Para cliente
curl -X POST 'http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=tpi-api-gateway' \
  -d 'username=cliente1' \
  -d 'password=cliente123'

# Para administrador
curl -X POST 'http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=tpi-api-gateway' \
  -d 'username=admin1' \
  -d 'password=admin123'

# Para transportista
curl -X POST 'http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=tpi-api-gateway' \
  -d 'username=transportista1' \
  -d 'password=trans123'
```

### Respuesta esperada

```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expires_in": 300,
  "refresh_expires_in": 1800,
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer"
}
```

## 📡 Usar el Token en las Peticiones

```bash
# Guardar el token en una variable
TOKEN="eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."

# Hacer petición al API
curl -X GET 'http://localhost:8080/api/costos/tarifas-deposito' \
  -H "Authorization: Bearer $TOKEN"
```

## 🔐 Matriz de Permisos

### CLIENTE
- ✅ GET `/api/costos/**` - Ver costos y tarifas
- ✅ POST `/api/logistica/solicitudes` - Crear solicitudes
- ✅ GET `/api/logistica/solicitudes/**` - Ver solicitudes

### TRANSPORTISTA
- ✅ GET `/api/logistica/solicitudes/rutas/{idRuta}/tramos` - Ver tramos asignados
- ✅ PATCH `/api/flota/bloqueos/{id}/finalizar` - Finalizar tramos

### ADMINISTRADOR
- ✅ **Acceso completo a todos los endpoints**
- Incluye todas las operaciones CRUD en:
  - Tarifas y bandas de volumen
  - Camiones y transportistas
  - Bloqueos y disponibilidad
  - Solicitudes de logística

## 🏗️ Arquitectura de Seguridad

```
Cliente → Gateway (8080) → Keycloak (valida JWT)
                ↓
         Microservicios (8081, 8082, 8083)
              ↓
    Validan JWT y verifican @PreAuthorize
```

## 🐛 Troubleshooting

### Error: "Invalid token"
- Verifica que el realm se llama `tpi-realm`
- Verifica que los servicios están corriendo
- El token tiene una expiración de 5 minutos por defecto

### Error: "Access Denied"
- Verifica que el usuario tenga el rol correcto asignado
- Los roles deben estar en mayúsculas: CLIENTE, ADMINISTRADOR, TRANSPORTISTA

### Keycloak no inicia
- Verifica que PostgreSQL esté corriendo primero
- Revisa los logs: `docker logs keycloak`
- Verifica que el puerto 8084 esté disponible

## 📚 Recursos Adicionales

- [Documentación de Keycloak](https://www.keycloak.org/documentation)
- [Spring Security OAuth2](https://spring.io/guides/tutorials/spring-boot-oauth2/)
