-- Script de inicialización de la base de datos PostgreSQL
-- Este script se ejecuta automáticamente la primera vez que el contenedor se crea

-- Crear extensiones útiles
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Crear esquemas para cada microservicio (opcional pero recomendado)
CREATE SCHEMA IF NOT EXISTS costos;
CREATE SCHEMA IF NOT EXISTS flota;
CREATE SCHEMA IF NOT EXISTS logistica;

-- Configurar el search_path por defecto
ALTER DATABASE backend_db SET search_path TO public, costos, flota, logistica;

-- Crear usuario adicional para cada microservicio (opcional, por seguridad)
-- Descomentar si quieres usuarios separados por microservicio
/*
CREATE USER costos_user WITH PASSWORD 'costos123';
CREATE USER flota_user WITH PASSWORD 'flota123';
CREATE USER logistica_user WITH PASSWORD 'logistica123';

GRANT USAGE ON SCHEMA costos TO costos_user;
GRANT ALL PRIVILEGES ON SCHEMA costos TO costos_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA costos TO costos_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA costos TO costos_user;

GRANT USAGE ON SCHEMA flota TO flota_user;
GRANT ALL PRIVILEGES ON SCHEMA flota TO flota_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA flota TO flota_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA flota TO flota_user;

GRANT USAGE ON SCHEMA logistica TO logistica_user;
GRANT ALL PRIVILEGES ON SCHEMA logistica TO logistica_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA logistica TO logistica_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA logistica TO logistica_user;
*/

-- Mensaje de confirmación
DO $$
BEGIN
    RAISE NOTICE 'Base de datos inicializada correctamente';
    RAISE NOTICE 'Esquemas creados: costos, flota, logistica';
    RAISE NOTICE 'Extensiones instaladas: uuid-ossp, pgcrypto';
END $$;
