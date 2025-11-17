# Docker Setup - Backend Microservicios

Este proyecto utiliza Docker y Docker Compose para ejecutar todos los microservicios y la base de datos PostgreSQL en contenedores.

## Prerrequisitos

- Docker Desktop instalado
- Docker Compose instalado (incluido en Docker Desktop)

## Estructura de Servicios

- **Gateway**: Puerto 8080
- **ms-costos**: Puerto 8081
- **ms-flota**: Puerto 8082
- **ms-logistica**: Puerto 8083
- **PostgreSQL**: Puerto 5432

Todos los servicios están conectados en una red Docker llamada `backend-network`.

## Configuración de Base de Datos

La base de datos PostgreSQL se configura automáticamente con:
- Usuario: `admin`
- Contraseña: `admin123`
- Base de datos: `backend_db`

Los microservicios están configurados para conectarse automáticamente a esta base de datos.

## Comandos Docker

### Construir y levantar todos los servicios

```powershell
docker-compose up --build
```

### Levantar servicios en modo background (detached)

```powershell
docker-compose up -d
```

### Ver logs de todos los servicios

```powershell
docker-compose logs -f
```

### Ver logs de un servicio específico

```powershell
docker-compose logs -f gateway
docker-compose logs -f ms-costos
docker-compose logs -f ms-flota
docker-compose logs -f ms-logistica
docker-compose logs -f postgres
```

### Detener todos los servicios

```powershell
docker-compose down
```

### Detener y eliminar volúmenes (borra los datos de la BD)

```powershell
docker-compose down -v
```

### Reconstruir un servicio específico

```powershell
docker-compose up --build gateway
docker-compose up --build ms-costos
```

### Ver el estado de los contenedores

```powershell
docker-compose ps
```

### Acceder a la consola de PostgreSQL

```powershell
docker exec -it postgres-db psql -U admin -d backend_db
```

## Verificación

Una vez levantados los servicios, puedes verificar que funcionen correctamente:

- Gateway: http://localhost:8080
- ms-costos: http://localhost:8081
- ms-flota: http://localhost:8082
- ms-logistica: http://localhost:8083

## Solución de Problemas

### Los contenedores no inician correctamente

1. Verifica los logs: `docker-compose logs -f`
2. Asegúrate de que los puertos no estén en uso
3. Verifica que tienes suficiente espacio en disco

### Error de conexión a la base de datos

- Espera a que PostgreSQL termine de inicializar (el healthcheck lo verifica automáticamente)
- Verifica que el contenedor de postgres esté corriendo: `docker-compose ps`

### Reconstruir desde cero

```powershell
docker-compose down -v
docker-compose build --no-cache
docker-compose up
```

## Notas Importantes

- Los Dockerfiles usan construcción multi-etapa para optimizar el tamaño de las imágenes
- Los datos de PostgreSQL persisten en un volumen Docker llamado `postgres_data`
- Todos los servicios se reinician automáticamente en caso de fallo (`restart: unless-stopped`)
- El Gateway espera a que los microservicios estén disponibles antes de iniciar
- Los microservicios esperan a que PostgreSQL esté saludable antes de iniciar
