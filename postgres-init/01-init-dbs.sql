-- 01-init-dbs.sql
-- Script de inicialización de la base de datos PostgreSQL (para docker-entrypoint-initdb.d)

-- 1) Crear la base de datos principal (si no existe)
-- Usamos un DO block para evitar que el script falle si la DB ya existe
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'backend_db') THEN
        PERFORM pg_sleep(0); -- placeholder to run in PL/pgSQL context
        EXECUTE 'CREATE DATABASE backend_db';
    END IF;
END$$;

-- Si necesitás otras bases, crealas aquí (opcional)
-- CREATE DATABASE other_db;

-- 2) Conectar a la base de datos recién creada para crear extensiones y schemas allí
\connect backend_db

-- Extensiones (se crean dentro de cada base que las necesite)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Schemas para cada microservicio
CREATE SCHEMA IF NOT EXISTS costos;
CREATE SCHEMA IF NOT EXISTS flota;
CREATE SCHEMA IF NOT EXISTS logistica;

-- Ajustar search_path (ahora que la DB existe)
ALTER DATABASE backend_db SET search_path TO public, costos, flota, logistica;

-- 3) (Opcional) Crear usuarios/roles por microservicio (descomentar si los querés)
-- CREATE USER costos_user WITH PASSWORD 'costos123';
-- CREATE USER flota_user WITH PASSWORD 'flota123';
-- CREATE USER logistica_user WITH PASSWORD 'logistica123';
-- GRANT USAGE ON SCHEMA costos TO costos_user;
-- GRANT ALL PRIVILEGES ON SCHEMA costos TO costos_user;
-- ... (resto de grants)

-- Mensaje de confirmación
DO $$
BEGIN
    RAISE NOTICE 'Base de datos backend_db inicializada correctamente';
    RAISE NOTICE 'Esquemas creados: costos, flota, logistica';
    RAISE NOTICE 'Extensiones instaladas (en backend_db): uuid-ossp, pgcrypto';
END $$;
