# 🔓 CÓMO PROBAR TODO SIN MODIFICAR LA APP

## ✅ Resumen Rápido

**La app requiere autenticación OAuth2**, pero aquí te muestro 3 formas fáciles de probar TODO:

---

## 🚀 OPCIÓN 1: Script PowerShell Automático (MÁS FÁCIL ⭐⭐⭐)

### Paso 1: Ejecutar el script

```powershell
.\test-api-complete.ps1
```

**¡Eso es todo!** El script hace:
- ✅ Obtiene token automáticamente
- ✅ Prueba crear una solicitud
- ✅ Prueba listar solicitudes
- ✅ Prueba listar clientes
- ✅ Prueba listar ubicaciones
- ✅ Muestra resultados en consola

---

## 🔷 OPCIÓN 2: Postman (MÁS VISUAL ⭐⭐)

### Paso 1: Descarga Postman
- https://www.postman.com/downloads/

### Paso 2: Importa la colección

1. Abre Postman
2. Click en "Import"
3. Selecciona el archivo: `Postman-Collection.json` (en la carpeta del proyecto)
4. ¡Importado!

### Paso 3: Obtén token

1. Haz click en: "1️⃣ AUTENTICACIÓN - Obtener Token"
2. Haz click en "Send"
3. Copia el valor de `access_token` de la respuesta

### Paso 4: Usa el token en otras requests

1. En cualquier otra request, en la sección "Authorization"
2. Coloca el token que copiaste en el campo "Bearer Token"
3. O simplemente reemplaza `{{token}}` en el campo de Authorization

### Paso 5: Prueba todos los endpoints

- 2️⃣ Crear Solicitud
- 3️⃣ Listar Solicitudes
- 4️⃣ Listar Clientes
- 5️⃣ Listar Ubicaciones
- Etc.

---

## 💻 OPCIÓN 3: PowerShell Manual (PASO A PASO)

### Paso 1: Obtener Token

```powershell
$tokenResponse = Invoke-RestMethod -Uri "http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token" `
    -Method POST `
    -Body @{
        client_id = "tpi-api-gateway"
        username = "admin"
        password = "admin123"
        grant_type = "password"
    }

$token = $tokenResponse.access_token
Write-Host "Token: $token"
```

### Paso 2: Probar Endpoint

```powershell
$headers = @{ "Authorization" = "Bearer $token" }

# Crear solicitud
$solicitud = @{
    cliente = @{
        nombre = "Test"
        apellido = "User"
        email = "test@example.com"
        telefono = "+54 11 1234-5678"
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

## 📋 CREDENCIALES

| Información | Valor |
|---|---|
| **Keycloak URL** | http://localhost:8084 |
| **Token Endpoint** | http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token |
| **Client ID** | `tpi-api-gateway` |
| **Username** | `admin` |
| **Password** | `admin123` |
| **Token Duration** | 5 minutos (300 segundos) |

---

## 🧪 ENDPOINTS QUE PUEDES PROBAR

### ms-logistica (Puerto 8083)

```
POST   http://localhost:8083/solicitudes/crear      ← Crear nueva solicitud
GET    http://localhost:8083/solicitudes             ← Listar solicitudes
GET    http://localhost:8083/solicitudes/{id}        ← Obtener una solicitud
GET    http://localhost:8083/clientes                ← Listar clientes
GET    http://localhost:8083/ubicaciones             ← Listar ubicaciones
GET    http://localhost:8083/rutas                   ← Listar rutas
GET    http://localhost:8083/tramos                  ← Listar tramos
```

### ms-costos (Puerto 8081)

```
GET    http://localhost:8081/costos                  ← Listar costos
GET    http://localhost:8081/actuator/health         ← Health check
```

### ms-flota (Puerto 18082)

```
GET    http://localhost:18082/vehiculos              ← Listar vehículos
GET    http://localhost:18082/actuator/health        ← Health check
```

### Gateway (Puerto 8080)

```
GET    http://localhost:8080                         ← Requiere autenticación (401)
```

---

## 📁 ARCHIVOS DE AYUDA

| Archivo | Descripción |
|---------|-------------|
| **COMO_PROBAR_CON_JWT.md** | Guía detallada (larga) |
| **test-api-complete.ps1** | Script PowerShell para pruebas automáticas |
| **Postman-Collection.json** | Colección JSON para importar a Postman |
| **APP_LISTA.md** | Resumen final de la app |

---

## ✨ EJEMPLO COMPLETO CON POSTMAN

### 1. Obtener Token

**Request:**
```
POST http://localhost:8084/realms/tpi-realm/protocol/openid-connect/token
Body (x-www-form-urlencoded):
  client_id: tpi-api-gateway
  username: admin
  password: admin123
  grant_type: password
```

**Response:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI...",
  "expires_in": 300,
  "token_type": "Bearer"
}
```

---

### 2. Crear Solicitud

**Request:**
```
POST http://localhost:8083/solicitudes/crear

Headers:
  Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI...
  Content-Type: application/json

Body:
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

**Response:**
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

### 3. Listar Solicitudes

**Request:**
```
GET http://localhost:8083/solicitudes

Headers:
  Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI...
```

**Response:**
```json
[
  {
    "id": 1,
    "cliente": { ... },
    "estado": "PENDIENTE",
    ...
  }
]
```

---

## ⏱️ TOKEN EXPIRA RÁPIDO

Los tokens expiran cada **5 minutos**. Si ves error `401`, simplemente obtén uno nuevo.

---

## 🎯 RESUMEN - PASOS RÁPIDOS

### Camino más rápido (2 minutos):

1. Abre PowerShell
2. Ejecuta: `.\test-api-complete.ps1`
3. ¡Listo! Todo probado automáticamente

### Camino visual (3 minutos):

1. Abre Postman
2. Import → `Postman-Collection.json`
3. Ejecuta cada request de arriba a abajo

### Camino manual (5+ minutos):

1. Copia los comandos PowerShell
2. Ejecuta uno por uno
3. Copia/pega tokens entre requests

---

## ✅ CHECKLIST

- [ ] Docker Compose está corriendo (`docker-compose up -d`)
- [ ] Puedo ejecutar `.\test-api-complete.ps1` sin errores
- [ ] Los endpoints responden correctamente
- [ ] Puedo ver nuevas solicitudes en la BD

---

## 📞 NECESITAS AYUDA?

Revisa estos archivos en orden:
1. **COMO_PROBAR_CON_JWT.md** - Documentación completa
2. **GUIA_EJECUTAR.md** - Cómo ejecutar la app
3. **PRUEBAS_VERIFICACION.md** - Cómo verificar
4. **APP_LISTA.md** - Estado actual de la app

---

## 🎉 ¡LISTO!

**Ahora tienes TODO lo necesario para probar la aplicación completa sin modificar nada** ✅

Elige la opción que prefieras:
- 🚀 Script PowerShell (MÁS FÁCIL)
- 🔷 Postman (MÁS VISUAL)
- 💻 PowerShell Manual (MÁS CONTROL)

