-- =========================================================================
-- 02c-create-costos.sql
-- Crea las tablas para el microservicio de Costos
-- =========================================================================

\c backend_db;
CREATE SCHEMA IF NOT EXISTS costos;
SET search_path TO costos;

-- =========================================================================
-- Secuencias
-- =========================================================================
CREATE SEQUENCE IF NOT EXISTS SEQ_CALCULO_COSTO START 1;

-- =========================================================================
-- Tabla: CALCULO_COSTO
-- =========================================================================
CREATE TABLE IF NOT EXISTS CALCULO_COSTO (
    ID_CALCULO_COSTO INTEGER PRIMARY KEY DEFAULT NEXTVAL('SEQ_CALCULO_COSTO'),
    ID_PEDIDO INTEGER NOT NULL,
    ID_CAMION INTEGER,
    PESO_KG DECIMAL(10,2) NOT NULL,
    VOLUMEN_M3 DECIMAL(10,3) NOT NULL,
    DISTANCIA_KM DECIMAL(10,2) NOT NULL,
    COSTO_TRANSPORTE DECIMAL(12,2) NOT NULL,
    COSTO_COMBUSTIBLE DECIMAL(12,2) NOT NULL,
    COSTO_MANEJO DECIMAL(12,2) NOT NULL,
    COSTO_TOTAL DECIMAL(12,2) NOT NULL,
    MONEDA VARCHAR(3) DEFAULT 'ARS',
    ESTADO VARCHAR(50) DEFAULT 'PENDIENTE',
    DESCRIPCION_RUTA VARCHAR(500),
    CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPDATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS IDX_CALCULO_PEDIDO ON CALCULO_COSTO(ID_PEDIDO);
CREATE INDEX IF NOT EXISTS IDX_CALCULO_CAMION ON CALCULO_COSTO(ID_CAMION);
CREATE INDEX IF NOT EXISTS IDX_CALCULO_ESTADO ON CALCULO_COSTO(ESTADO);
