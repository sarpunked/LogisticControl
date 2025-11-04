-- =====================================================================
-- Esquema y search_path
-- =====================================================================
CREATE SCHEMA IF NOT EXISTS costos;
SET search_path TO costos;

-- =====================================================================
-- Secuencias (alineadas con @SequenceGenerator)
-- =====================================================================
CREATE SEQUENCE IF NOT EXISTS SEQ_BANDA_VOLUMEN INCREMENT BY 1 START WITH 1;
CREATE SEQUENCE IF NOT EXISTS SEQ_TARIFA_DEP    INCREMENT BY 1 START WITH 1;
CREATE SEQUENCE IF NOT EXISTS SEQ_CALC_COSTO    INCREMENT BY 1 START WITH 1;

-- =====================================================================
-- BANDA_VOLUMEN
-- =====================================================================
CREATE TABLE IF NOT EXISTS BANDA_VOLUMEN (
  ID_BANDA       BIGINT PRIMARY KEY DEFAULT nextval('SEQ_BANDA_VOLUMEN'),
  VOL_MIN_M3     NUMERIC(12,3) NOT NULL,
  VOL_MAX_M3     NUMERIC(12,3),                -- NULL = abierto superior
  COSTO_BASE_KM  NUMERIC(12,2) NOT NULL,
  CONSTRAINT CK_BANDA__VOL
    CHECK (VOL_MAX_M3 IS NULL OR VOL_MAX_M3 >= VOL_MIN_M3)
);

-- =====================================================================
-- TARIFA_DEPOSITO (referencia externa a DEPOSITO, sin FK)
-- =====================================================================
CREATE TABLE IF NOT EXISTS TARIFA_DEPOSITO (
  ID_TARIFA_DEP   BIGINT PRIMARY KEY DEFAULT nextval('SEQ_TARIFA_DEP'),
  ID_DEPOSITO     BIGINT       NOT NULL,       -- referencia a Logística (sin FK)
  COSTO_DIARIO    NUMERIC(12,2) NOT NULL,
  VIGENCIA_DESDE  DATE         NOT NULL,
  VIGENCIA_HASTA  DATE,
  CONSTRAINT CK_TARIFA__VIG CHECK (VIGENCIA_HASTA IS NULL OR VIGENCIA_HASTA >= VIGENCIA_DESDE)
);

CREATE INDEX IF NOT EXISTS IX_TARIFA_DEP__ID_DEP      ON TARIFA_DEPOSITO(ID_DEPOSITO);
CREATE INDEX IF NOT EXISTS IX_TARIFA_DEP__VIG_RANGO   ON TARIFA_DEPOSITO(VIGENCIA_DESDE, VIGENCIA_HASTA);

-- =====================================================================
-- CALCULO_COSTO (FK interna a BANDA_VOLUMEN; refs externas a TRAMO y CAMION)
-- =====================================================================
CREATE TABLE IF NOT EXISTS CALCULO_COSTO (
  ID_CALCULO        BIGINT PRIMARY KEY DEFAULT nextval('SEQ_CALC_COSTO'),
  ID_TRAMO          BIGINT       NOT NULL,     -- referencia a Logística (sin FK)
  ID_CAMION         BIGINT,                    -- referencia a Flota (sin FK)
  ID_BANDA          BIGINT       NOT NULL,     -- FK interna
  DIST_KM           NUMERIC(12,3) NOT NULL,
  COSTO_KM          NUMERIC(14,2),
  CONSUMO_LITROS    NUMERIC(12,3),
  COSTO_COMBUSTIBLE NUMERIC(14,2),
  COSTO_ESTADIA     NUMERIC(14,2),
  COSTO_TOTAL       NUMERIC(14,2) NOT NULL,
  ES_ESTIMADO       CHAR(1) DEFAULT 'S',
  CONSTRAINT FK_CALC__BANDA  FOREIGN KEY (ID_BANDA) REFERENCES BANDA_VOLUMEN(ID_BANDA),
  CONSTRAINT CK_CALC__ES_EST  CHECK (ES_ESTIMADO IN ('S','N'))
);

CREATE INDEX IF NOT EXISTS IX_CALC_COSTO__ID_TRAMO   ON CALCULO_COSTO(ID_TRAMO);
CREATE INDEX IF NOT EXISTS IX_CALC_COSTO__ID_CAMION  ON CALCULO_COSTO(ID_CAMION);
CREATE INDEX IF NOT EXISTS IX_CALC_COSTO__ID_BANDA   ON CALCULO_COSTO(ID_BANDA);
