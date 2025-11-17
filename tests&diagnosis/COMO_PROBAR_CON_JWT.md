# 🔐 GUÍA COMPLETA - CÓMO PROBAR TODO CON AUTENTICACIÓN JWT

## 📋 Resumen

La aplicación requiere JWT (token) para acceder a los endpoints. Aquí te muestro **exactamente cómo hacerlo paso a paso** sin cambiar nada de la app.

---

## 🔑 PASO 1: OBTENER UN TOKEN JWT DE KEYCLOAK

### Opción A: Con Postman (Recomendado) ⭐

1. **Abre Postman**

2. **Crea una nueva Request**
   - Método: `POST`
   - URL: `http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token`

3. **Ve a la pestaña "Body"**
   - Selecciona: `x-www-form-urlencoded`
   - Agrega estos parámetros:

   | Key | Value |
   |-----|-------|
   | `client_id` | `tpi-api-gateway` |
   | `client_secret` | (dejar vacío) |
   | `username` | `admin` |
   | `password` | `admin123` |
   | `grant_type` | `password` |

4. **Haz clic en "Send"**

5. **Copia el token** de la respuesta (campo `access_token`)

```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cC...",  ← COPIAR ESTE
  "expires_in": 300,
  "refresh_expires_in": 1800,
  "token_type": "Bearer",
  ...
}
```

---

### Opción B: Con PowerShell (Línea de comandos)

```powershell
$body = @{
    client_id = "tpi-api-gateway"
    username = "admin"
    password = "admin123"
    grant_type = "password"
}

$response = Invoke-RestMethod -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
    -Method POST `
    -Body $body

$token = $response.access_token
Write-Host "Token: $token"
```

---

### Opción C: Con curl (Si tienes curl instalado)

```bash
curl -X POST "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=tpi-api-gateway&username=admin&password=admin123&grant_type=password"
```

---

## 🧪 PASO 2: PROBAR ENDPOINTS CON EL TOKEN

### Una vez que tienes el token, úsalo en las requests:

#### **Con Postman:**

1. **Crea nueva Request** 
   - Método: `POST`
   - URL: `http://localhost:8083/solicitudes/crear`

2. **Ve a la pestaña "Headers"**
   - Agrega: 
     - Key: `Authorization`
     - Value: `Bearer YOUR_TOKEN_HERE`
   - O simplemente usa la pestaña "Auth" y selecciona "Bearer Token"

3. **Ve a "Body"** → `raw` → `JSON`
   - Pega esto:

```json
{
  "cliente": {
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan@example.com",
    "telefono": "+54 11 2345-6789"
  },
  "contenedor": {
    "pesoKg": 500,
    "volumenM3": 10
  },
  "origen": {
    "direccion": "Buenos Aires, Argentina",
    "lat": -34.6037,
    "lng": -58.3816
  },
  "destino": {
    "direccion": "Rosario, Santa Fe",
    "lat": -32.9068,
    "lng": -60.6318
  }
}
```

4. **Haz clic en "Send"** ✅

---

#### **Con PowerShell:**

```powershell
# 1. Obtener token
$body = @{
    client_id = "tpi-api-gateway"
    username = "admin"
    password = "admin123"
    grant_type = "password"
}

$response = Invoke-RestMethod -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
    -Method POST `
    -Body $body

$token = $response.access_token

# 2. Usar el token en la request
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

$solicitud = @{
    cliente = @{
        nombre = "Juan"
        apellido = "Pérez"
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
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8083/solicitudes/crear" `
    -Method POST `
    -Headers $headers `
    -Body $solicitud
```

---

## 📚 ENDPOINTS QUE PUEDES PROBAR

Todos estos requieren el header: `Authorization: Bearer YOUR_TOKEN`

### ms-logistica (Puerto 8083)

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/solicitudes/crear` | POST | Crear nueva solicitud |
| `/solicitudes` | GET | Listar todas las solicitudes |
| `/solicitudes/{id}` | GET | Obtener una solicitud específica |
| `/clientes` | GET | Listar clientes |
| `/ubicaciones` | GET | Listar ubicaciones |
| `/rutas` | GET | Listar rutas |

### ms-costos (Puerto 8081)

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/costos` | GET | Listar costos |
| `/costos/calcular` | POST | Calcular costo |

### ms-flota (Puerto 8082)

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/vehiculos` | GET | Listar vehículos |
| `/camiones` | GET | Listar camiones |

### Gateway (Puerto 8080)

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/logistica/**` | (todos) | Ruta a ms-logistica |
| `/costos/**` | (todos) | Ruta a ms-costos |
| `/flota/**` | (todos) | Ruta a ms-flota |

---

## 🎯 EJEMPLO COMPLETO - Paso a Paso

### PASO 1: Obtener Token

**URL:** `http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token`

**Body (x-www-form-urlencoded):**
```
client_id: tpi-api-gateway
username: admin
password: admin123
grant_type: password
```

**Respuesta:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCIsInR5cCI6IkpXVCIsImtpZCI6IjAxIn0.eyJqdGkiOiI2MzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzMzM2OWY5ZjkiLCJleHAiOjE2MzE2MzMzMzMsIm5iZiI6MCwiaWF0IjoxNjMxNjMzMzMzLCJpc3MiOiJodHRwOi8vbG9jYWxob3N0OjgwODQvcmVhbG1zL3RwaS1yZWFsbSIsImF1ZCI6WyJhY2NvdW50Il0sInN1YiI6IjEyMzQ1Njc4LWFiY2QtMTIzNC01Njc4LWFiY2RlZjAxMjM0NSIsInR5cCI6IkJlYXJlciIsImF6cCI6InRwaS1hcGktZ2F0ZXdheSIsInNlc3Npb25fc3RhdGUiOiI1YTU1YTU1YS01YTU1LTVhNTUtNWE1NS01YTU1YTU1YTVhNTUiLCJhY3IiOiIxIiwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2NvdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19LCJuYW1lIjoiQWRtaW4gVXNlciIsInByZWZlcnJlZF91c2VybmFtZSI6ImFkbWluIiwiZ2l2ZW5fbmFtZSI6IkFkbWluIiwiZmFtaWx5X25hbWUiOiJVc2VyIiwiZW1haWwiOiJhZG1pbkBleGFtcGxlLmNvbSJ9.SIGNATURE",
  "expires_in": 300,
  "refresh_expires_in": 1800,
  "token_type": "Bearer"
}
```

---

### PASO 2: Usar el Token

**URL:** `http://localhost:8083/solicitudes/crear`

**Headers:**
```
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI...
Content-Type: application/json
```

**Body:**
```json
{
  "cliente": {
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan@example.com",
    "telefono": "+54 11 2345-6789"
  },
  "contenedor": {
    "pesoKg": 500,
    "volumenM3": 10
  },
  "origen": {
    "direccion": "Buenos Aires, Argentina",
    "lat": -34.6037,
    "lng": -58.3816
  },
  "destino": {
    "direccion": "Rosario, Santa Fe",
    "lat": -32.9068,
    "lng": -60.6318
  }
}
```

**Respuesta (200 OK):**
```json
{
  "idSolicitud": 1,
  "costoEstimado": 0.00,
  "tiempoEstimadoHs": 1.75,
  "ruta": {
    "idRuta": 1,
    "cantTramos": 1
  }
}
```

---

## ⚙️ CREDENCIALES KEYCLOAK

| Campo | Valor |
|-------|-------|
| **URL Token** | `http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token` |
| **client_id** | `tpi-api-gateway` |
| **username** | `admin` |
| **password** | `admin123` |
| **grant_type** | `password` |

---

## 🔄 RENOVAR TOKEN (Si expira)

Los tokens expiran en **5 minutos** (300 segundos).

Para renovar:

```powershell
$refreshBody = @{
    client_id = "tpi-api-gateway"
    grant_type = "refresh_token"
    refresh_token = "YOUR_REFRESH_TOKEN"  # Del primer response
}

$response = Invoke-RestMethod -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
    -Method POST `
    -Body $refreshBody

$newToken = $response.access_token
```

---

## 💡 TIPS ÚTILES

### 1. **Guardar Token en Variable** (PowerShell)

```powershell
# Obtener token
$token = (Invoke-RestMethod -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
    -Method POST `
    -Body @{
        client_id = "tpi-api-gateway"
        username = "admin"
        password = "admin123"
        grant_type = "password"
    }).access_token

# Reutilizar en múltiples requests
$headers = @{ "Authorization" = "Bearer $token" }

# Request 1
Invoke-RestMethod -Uri "http://localhost:8083/solicitudes" -Headers $headers

# Request 2
Invoke-RestMethod -Uri "http://localhost:8083/clientes" -Headers $headers
```

### 2. **Decodificar Token**

Para ver qué contiene el token:

```powershell
# Copiar este script en PowerShell
$token = "YOUR_TOKEN_HERE"
$parts = $token.Split('.')
$payload = $parts[1]

# Agregar padding si falta
while ($payload.Length % 4) { $payload += "=" }

$decoded = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($payload))
$decoded | ConvertFrom-Json | ConvertTo-Json
```

### 3. **Postman - Configurar Automáticamente**

1. En Postman, ve a "Authorization"
2. Selecciona "OAuth 2.0"
3. Configurar:
   - Auth URL: `http://localhost:8084/realms/tpi-realm/protocol/openid-connect/auth`
   - Access Token URL: `http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token`
   - Client ID: `tpi-api-gateway`
   - Username: `admin`
   - Password: `admin123`
   - Grant Type: `Password Credentials`
4. Haz clic en "Get New Access Token"

---

## 🚀 PARA DESARROLLO RÁPIDO

**Script PowerShell completo** que puedes guardar como `test-api.ps1`:

```powershell
# Variables
$KEYCLOAK_URL = "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token"
$API_URL = "http://localhost:8083/solicitudes/crear"
$CLIENT_ID = "tpi-api-gateway"
$USERNAME = "admin"
$PASSWORD = "admin123"

# 1. Obtener token
Write-Host "🔐 Obteniendo token..." -ForegroundColor Yellow
$tokenResponse = Invoke-RestMethod -Uri $KEYCLOAK_URL -Method POST -Body @{
    client_id = $CLIENT_ID
    username = $USERNAME
    password = $PASSWORD
    grant_type = "password"
}
$token = $tokenResponse.access_token
Write-Host "✅ Token obtenido" -ForegroundColor Green

# 2. Crear solicitud
Write-Host "📝 Creando solicitud..." -ForegroundColor Yellow
$headers = @{ "Authorization" = "Bearer $token"; "Content-Type" = "application/json" }

$solicitud = @{
    cliente = @{
        nombre = "Juan"
        apellido = "Pérez"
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
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri $API_URL -Method POST -Headers $headers -Body $solicitud
Write-Host "✅ Solicitud creada:" -ForegroundColor Green
$response | ConvertTo-Json

Write-Host "`n✅ ¡Test completado exitosamente!" -ForegroundColor Green
```

**Para ejecutar:**
```powershell
.\test-api.ps1
```

---

## ❌ ERRORES COMUNES

| Error | Causa | Solución |
|-------|-------|----------|
| `401 Unauthorized` | Token inválido o expirado | Obtener nuevo token |
| `403 Forbidden` | Roles insuficientes | Usar credenciales `admin` |
| `Connection refused` | Servicio no activo | `docker-compose up -d` |
| `{"error":"invalid_grant"}` | Credenciales incorrectas | Verificar usuario/password |

---

## ✅ RESUMEN - CÓMO PROBAR TODO

1. **Obtén token:** POST a Keycloak con credenciales
2. **Usa token:** Agrega `Authorization: Bearer TOKEN` en headers
3. **Prueba endpoints:** POST/GET/PUT/DELETE con el token
4. **Renueva:** Si expira en 5 minutos, obtén uno nuevo

**¡Listo! Ahora puedes probar TODO sin modificar nada** ✅

