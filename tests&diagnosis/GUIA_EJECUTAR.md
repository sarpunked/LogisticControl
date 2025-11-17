# 🚀 GUÍA COMPLETA PARA EJECUTAR LA APLICACIÓN

## ✅ CAMBIOS REALIZADOS

He arreglado todos los problemas encontrados:

### 1. **Google Maps Client** ✅
- Agregadas anotaciones Jackson (`@JsonProperty`, `@JsonIgnoreProperties`)
- Mejorado manejo de errores con logs
- Deserialización correcta de respuesta JSON

### 2. **Configuración Docker** ✅
- `application-docker.properties` completa con OAuth2
- `persistence.xml` con rutas correctas de entidades
- `docker-compose.yml` con variable Google Maps

### 3. **Base de Datos** ✅
- `01-init-dbs.sql` - Crear esquemas
- `02-create-logistica.sql` - DDL de tablas (YA EXISTÍA)
- `03-seed-data.sql` - Datos iniciales con catálogos

### 4. **Dependencias** ✅
- Jackson agregado a `pom.xml`
- Spring Security y OAuth2 configurados
- WebFlux y WebClient para APIs externas

---

## 🔑 PASO 1: OBTENER CLAVE DE GOOGLE MAPS

**IMPORTANTE:** Ya hay una clave en el archivo, pero si no funciona, genera la tuya:

1. Ve a: https://console.cloud.google.com/
2. Crea un proyecto
3. Habilita "Distance Matrix API"
4. Crea una "API Key" en Credenciales
5. Copia la clave

---

## 🐳 PASO 2: INICIAR DOCKER DESKTOP

**En Windows:**
1. Abre el menú Inicio
2. Busca "Docker Desktop"
3. Haz click para abrirlo
4. **ESPERA a que diga "Docker Desktop is running"** (puede tardar 1-2 min)

---

## ▶️ PASO 3: EJECUTAR LA APLICACIÓN

Abre PowerShell en la carpeta del proyecto:

```powershell
# Posicionarse en la carpeta correcta
cd "c:\Users\Usuario\Desktop\tp-backend\tp-backend-terminado\tp-backend"

# Ejecutar docker-compose
docker-compose up --build
```

### ¿Qué sucederá?

```
✅ PostgreSQL iniciará en puerto 5432
✅ Keycloak iniciará en puerto 8084
✅ Gateway iniciará en puerto 8080
✅ ms-logistica iniciará en puerto 8083
✅ ms-costos iniciará en puerto 8081
✅ ms-flota iniciará en puerto 8082
```

**Espera 30-60 segundos a que todo termine de cargar.**

---

## 🌐 PASO 4: VERIFICAR QUE FUNCIONA

Una vez que veas "Started" en los logs, prueba en tu navegador:

| Servicio | URL |
|----------|-----|
| **Gateway** | http://localhost:8080 |
| **Keycloak** | http://localhost:8084 |
| **ms-logistica** | http://localhost:8083 |
| **ms-costos** | http://localhost:8081 |
| **ms-flota** | http://localhost:8082 |

### Acceder a Keycloak
- URL: http://localhost:8084
- Usuario: `admin`
- Contraseña: `admin123`

---

## 📋 RUTAS DISPONIBLES EN ms-logistica

Si tienes Postman o insomnia, prueba:

```
POST http://localhost:8083/solicitudes/crear

Body (JSON):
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

---

## 🛑 PARAR LOS CONTENEDORES

Si necesitas detener todo:

```powershell
docker-compose down
```

Para detener y eliminar datos:

```powershell
docker-compose down -v
```

---

## 🐛 SOLUCIÓN DE PROBLEMAS

### Error: "Docker daemon not running"
→ Abre Docker Desktop

### Error: "Port already in use"
→ Cambia los puertos en docker-compose.yml

### Google Maps no funciona
→ Verificar que la API Key esté en `application-docker.properties`

### PostgreSQL no conecta
→ Espera 30 segundos, los scripts de init se ejecutan al inicio

### Logs vacíos
```powershell
docker-compose logs -f ms-logistica
```

---

## 📊 DIAGRAMA DE LA ARQUITECTURA

```
┌─────────────────────────────────────────────────────┐
│           CLIENTE (Navegador/Postman)               │
└──────────────────┬──────────────────────────────────┘
                   │ http://localhost:8080
                   ▼
        ┌──────────────────────┐
        │   API GATEWAY        │ (Puerto 8080)
        │   Spring Cloud       │
        └─┬─────────┬──────────┘
          │         │ Keycloak
          │         │ (8084)
    ┌─────┴────┐ ┌─────┬──────┐
    ▼          ▼ ▼     ▼      ▼
 ms-logistica ms-costos ms-flota Keycloak
 (8083)       (8081)    (8082)  (8084)
    │          │          │        │
    └──────────┬──────────┴────────┘
               ▼
        PostgreSQL (5432)
        [backend_db]
        ├─ schema: logistica
        ├─ schema: costos
        └─ schema: flota
```

---

## ✅ CHECKLIST FINAL

- [ ] Docker Desktop está abierto
- [ ] Estoy en la carpeta correcta
- [ ] Ejecuté `docker-compose up --build`
- [ ] Espéré a que todo iniciara
- [ ] Puedo acceder a http://localhost:8080
- [ ] Puedo acceder a Keycloak en http://localhost:8084
- [ ] Puedo ver logs sin errores

---

## 📞 ¿ALGO NO FUNCIONA?

Revisa los logs:

```powershell
# Logs de todo
docker-compose logs -f

# Logs específico de ms-logistica
docker-compose logs -f ms-logistica

# Ver contenedores
docker ps
```

**¡Listo! Tu aplicación debería estar funcionando completamente** 🚀

