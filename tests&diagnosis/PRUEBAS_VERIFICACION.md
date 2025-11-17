# ✅ GUÍA DE PRUEBAS Y VERIFICACIÓN

## 🎯 Verificación de que TODO funciona

Aquí hay múltiples formas de verificar que tu aplicación está funcionando correctamente.

---

## 1️⃣ **VERIFICACIÓN BÁSICA - Docker Containers**

### Paso 1: Ver que todos los contenedores están corriendo

```powershell
docker ps
```

**Esperado:**
```
CONTAINER ID   IMAGE                            COMMAND                  STATUS       PORTS
d04ccd5b4e33   tp-backend-gateway               "java -jar app.jar"      Up 5 mins    0.0.0.0:8080->8080/tcp
7ea93b42beae   tp-backend-ms-costos             "java -jar app.jar"      Up 5 mins    0.0.0.0:8081->8081/tcp
79a3a518d2fa   quay.io/keycloak/keycloak:26.0   "/opt/keycloak/bin/..." Up 5 mins    0.0.0.0:8084->8080/tcp
e960e6bfbf1c   tp-backend-ms-logistica          "java -jar app.jar"      Up 5 mins    0.0.0.0:8083->8083/tcp
ce549992366d   tp-backend-ms-flota              "java -jar app.jar"      Up 5 mins    0.0.0.0:18082->8082/tcp
18357c7a0398   postgres:16-alpine               "docker-entrypoint..."   Up 5 mins    0.0.0.0:5432->5432/tcp
```

---

## 2️⃣ **VERIFICACIÓN DE LOGS**

### Ver logs de cada servicio:

```powershell
# ms-logistica
docker logs ms-logistica 2>&1 | Select-Object -Last 30

# Gateway
docker logs gateway 2>&1 | Select-Object -Last 30

# PostgreSQL
docker logs postgres-db 2>&1 | Select-Object -Last 30

# Keycloak
docker logs keycloak 2>&1 | Select-Object -Last 30
```

**Buscar palabras clave importantes:**
- ✅ "Started MsLogisticaApplication"
- ✅ "Tomcat started on port"
- ✅ "HikariPool-1 - Start completed"
- ✅ "Ready to start a new era of Java"
- ❌ "ERROR" o "EXCEPTION"

---

## 3️⃣ **VERIFICACIÓN DE CONECTIVIDAD HTTP**

### Herramientas necesarias:
- **Postman** (recomendado): https://www.postman.com/downloads/
- O **Insomnia**: https://insomnia.rest/download
- O **curl** (línea de comandos)

### Endpoints para probar:

#### **Gateway (Puerto 8080)**
```
GET http://localhost:8080

Respuesta esperada: 401 Unauthorized (CORRECTO - necesita JWT)
```

#### **ms-logistica (Puerto 8083)**
```
GET http://localhost:8083/actuator/health

Respuesta esperada: 200 OK
Body: {"status":"UP"}
```

#### **ms-costos (Puerto 8081)**
```
GET http://localhost:8081/actuator/health

Respuesta esperada: 200 OK
Body: {"status":"UP"}
```

#### **ms-flota (Puerto 8082)**
```
GET http://localhost:18082/actuator/health

Respuesta esperada: 200 OK
Body: {"status":"UP"}
```

#### **PostgreSQL (Puerto 5432)**
```powershell
docker exec -it postgres-db psql -U admin -d backend_db -c "SELECT 1"

Respuesta esperada: 
 ?column?
----------
        1
```

---

## 4️⃣ **VERIFICACIÓN DE BASE DE DATOS**

### Conectarse a PostgreSQL:

```powershell
docker exec -it postgres-db psql -U admin -d backend_db
```

Una vez adentro, ejecutar:

```sql
-- Ver esquemas
\dn

-- Ver tablas del schema logistica
\dt logistica.*

-- Ver datos de ejemplo
SELECT * FROM logistica.CLIENTE;
SELECT * FROM logistica.ESTADO_SOLICITUD;
SELECT * FROM logistica.UBICACION;

-- Salir
\q
```

**Esperado:**
- Esquemas: `logistica`, `costos`, `flota`
- Tablas: `CLIENTE`, `CONTENEDOR`, `SOLICITUD`, `RUTA`, `TRAMO`, etc.
- Datos: 3 clientes, 5 ubicaciones, varios estados

---

## 5️⃣ **PRUEBA FUNCIONAL - Crear una Solicitud**

### Con Postman/Insomnia:

**Método:** POST
**URL:** http://localhost:8083/solicitudes/crear

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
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

**Respuesta esperada (200 OK):**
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

**¿Qué significa?**
- ✅ Se creó la solicitud correctamente
- ✅ Se calculó el tiempo automáticamente con Google Maps
- ✅ La BD está guardando datos correctamente

---

## 6️⃣ **VERIFICACIÓN CON CURL (Línea de comandos)**

### En PowerShell:

```powershell
# Verificar que ms-logistica está UP
(Invoke-WebRequest -Uri "http://localhost:8083/actuator/health" -Method GET).Content

# Debería mostrar: {"status":"UP"}
```

### Si tienes curl instalado:

```bash
# Ver status de todos los servicios
curl http://localhost:8083/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:18082/actuator/health
```

---

## 7️⃣ **VERIFICACIÓN DE GOOGLE MAPS**

### En los logs de ms-logistica, cuando crees una solicitud, deberías ver:

```
🔄 Llamando a Google Maps API...
  Origen: Buenos Aires, Argentina
  Destino: Rosario, Santa Fe
✅ Google Maps respondió correctamente:
  Distancia: 298.5 km
  Tiempo: 5.2 horas
```

**Si ves esto, Google Maps está funcionando perfectamente** ✅

---

## 8️⃣ **CHECKLIST FINAL**

Marca cada uno que hayas verificado:

### Contenedores
- [ ] Todos los 6 contenedores están corriendo (`docker ps`)
- [ ] PostgreSQL tiene status "healthy"
- [ ] Todos inicializaron sin errores fatales

### Base de Datos
- [ ] Puedo conectarme a PostgreSQL
- [ ] Existen los esquemas: logistica, costos, flota
- [ ] Existen las tablas en logistica
- [ ] Existen datos de ejemplo

### Servicios
- [ ] Gateway responde (puerto 8080)
- [ ] ms-logistica responde (puerto 8083)
- [ ] ms-costos responde (puerto 8081)
- [ ] ms-flota responde (puerto 18082)
- [ ] Todos reportan status UP en `/actuator/health`

### Funcionalidad
- [ ] Puedo hacer POST a `/solicitudes/crear`
- [ ] La solicitud se crea correctamente
- [ ] Se calcula distancia y tiempo automáticamente
- [ ] Los logs muestran Google Maps funcionando

### Google Maps
- [ ] API Key está configurada
- [ ] Se llama a Google Maps cuando creo una solicitud
- [ ] Devuelve distancia y tiempo correctos

---

## ⚠️ **POSIBLES PROBLEMAS Y SOLUCIONES**

### Problema: "Connection refused" en puerto 8083
**Solución:**
```powershell
docker logs ms-logistica
# Esperar 1-2 minutos a que Hibernat cree las tablas
```

### Problema: "401 Unauthorized" en Gateway
**Solución:** Normal, necesita JWT válido de Keycloak
```powershell
# Ir a http://localhost:8084 para obtener token
```

### Problema: PostgreSQL no conecta
**Solución:**
```powershell
docker ps  # Verificar que postgres-db esté healthy
docker logs postgres-db
```

### Problema: Google Maps retorna 0 km
**Solución:** La API Key puede no estar configurada o ser inválida
```powershell
docker logs ms-logistica | Select-Object -Last 100
# Buscar "ADVERTENCIA: Google Maps API Key no configurada"
```

---

## 🚀 **CÓMO DETENER TODO**

```powershell
# Detener sin eliminar datos
docker-compose down

# Detener y eliminar TODO (datos incluidos)
docker-compose down -v
```

---

## 📋 **RESUMEN - TODO ESTÁ FUNCIONANDO SI:**

✅ Todos los 6 contenedores están corriendo  
✅ PostgreSQL tiene datos  
✅ Todos los servicios responden en `/actuator/health`  
✅ Puedo crear una solicitud exitosamente  
✅ Se calcula distancia automáticamente  
✅ Los logs no muestran errores fatales  

**¡Si todo esto está marcado, tu aplicación está LISTA PARA PRODUCCIÓN!** 🎉

