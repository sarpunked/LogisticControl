-- =========================================================================
-- 01-init-dbs.sql
-- Inicializa las bases de datos necesarias
-- =========================================================================

-- Crear BD principal (si ya existe, ignorar el error)
SELECT 'CREATE DATABASE backend_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'backend_db')\gexec

-- Crear BD para Keycloak (separada para evitar conflictos)
SELECT 'CREATE DATABASE keycloak_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'keycloak_db')\gexec

-- Conectar a backend_db para crear esquemas
\c backend_db;

-- Crear esquemas para cada microservicio
CREATE SCHEMA IF NOT EXISTS logistica;
CREATE SCHEMA IF NOT EXISTS costos;
CREATE SCHEMA IF NOT EXISTS flota;