-- ============================================
-- SEED DATA OBLIGATORIO PARA MS LOGISTICA
-- ============================================

-- Cambiar a la base correcta
\connect backend_db;

-- Usar el schema logistica
SET search_path TO logistica, public;

-- ===========================
-- ESTADO_SOLICITUD
-- ===========================
INSERT INTO ESTADO_SOLICITUD (ID_ESTADO_SOLICITUD, CODIGO, DESCRIPCION)
VALUES
    (1, 'PENDIENTE', 'Solicitud pendiente'),
    (2, 'EN_CURSO', 'Solicitud en curso'),
    (3, 'FINALIZADA', 'Solicitud finalizada')
ON CONFLICT DO NOTHING;


-- ===========================
-- ESTADO_TRAMO
-- ===========================
INSERT INTO ESTADO_TRAMO (ID_ESTADO_TRAMO, CODIGO, DESCRIPCION)
VALUES
    (1, 'PENDIENTE', 'Tramo pendiente'),
    (2, 'EN_CURSO', 'Tramo en ejecución'),
    (3, 'FINALIZADO', 'Tramo finalizado')
ON CONFLICT DO NOTHING;


-- ===========================
-- TIPO_TRAMO
-- ===========================
INSERT INTO TIPO_TRAMO (ID_TIPO_TRAMO, CODIGO, DESCRIPCION)
VALUES
    (1, 'PRINCIPAL', 'Tramo principal de la ruta'),
    (2, 'INTERMEDIO', 'Tramo intermedio entre depósitos')
ON CONFLICT DO NOTHING;


-- Confirmación
DO $$
BEGIN
    RAISE NOTICE 'Seed MS Logistica cargado correctamente';
END $$;
