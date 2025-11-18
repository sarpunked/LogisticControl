-- =========================================================================
-- 05-seed-flota.sql
-- Datos iniciales para el microservicio de Flota
-- =========================================================================

\c backend_db;
SET search_path TO flota;

-- =========================================================================
-- DATOS DE PRUEBA - Transportistas
-- =========================================================================
INSERT INTO TRANSPORTISTA (ID_TRANSPORTISTA, NOMBRE, TELEFONO) VALUES 
  (1, 'Transportes del Norte S.A.', '+54 11 4000-1111'),
  (2, 'Logística Federal', '+54 351 400-2222'),
  (3, 'Expreso del Sur', '+54 221 400-3333'),
  (4, 'Carga Rápida S.R.L.', '+54 11 4000-4444'),
  (5, 'Transportes Patagónicos', '+54 297 400-5555')
ON CONFLICT DO NOTHING;

-- Actualizar secuencia de transportistas
SELECT setval('SEQ_TRANSPORTISTA', (SELECT MAX(ID_TRANSPORTISTA) FROM TRANSPORTISTA));

-- =========================================================================
-- DATOS DE PRUEBA - Camiones
-- =========================================================================
INSERT INTO CAMION (ID_CAMION, ID_TRANSPORTISTA, DOMINIO, CAPACIDAD_PESO_KG, CAPACIDAD_VOLUMEN_M3, COSTO_BASE_KM, CONSUMO_PROM_LITROS_KM, DISPONIBLE) VALUES 
  (1, 1, 'AA123BB', 25000.00, 80.000, 150.50, 0.3500, true),
  (2, 1, 'AC456CD', 30000.00, 100.000, 180.00, 0.4000, true),
  (3, 2, 'AB789EF', 28000.00, 90.000, 165.75, 0.3800, true),
  (4, 2, 'AD111GH', 32000.00, 110.000, 195.00, 0.4200, true),
  (5, 3, 'AE222IJ', 27000.00, 85.000, 160.25, 0.3600, true),
  (6, 3, 'AF333KL', 26000.00, 82.000, 155.00, 0.3550, true),
  (7, 4, 'AG444MN', 35000.00, 120.000, 210.50, 0.4500, true),
  (8, 4, 'AH555OP', 24000.00, 75.000, 145.00, 0.3400, true),
  (9, 5, 'AI666QR', 29000.00, 95.000, 170.00, 0.3900, true),
  (10, 5, 'AJ777ST', 31000.00, 105.000, 185.75, 0.4100, true),
  (11, 1, 'AK888UV', 33000.00, 115.000, 200.00, 0.4300, false),
  (12, 2, 'AL999WX', 23000.00, 70.000, 140.00, 0.3300, true)
ON CONFLICT DO NOTHING;

-- Actualizar secuencia de camiones
SELECT setval('SEQ_CAMION', (SELECT MAX(ID_CAMION) FROM CAMION));

-- =========================================================================
-- DATOS DE PRUEBA - Bloqueos de Disponibilidad
-- =========================================================================
-- Camión 11 está bloqueado por mantenimiento (sin fecha de hasta)
INSERT INTO BLOQUEO_DISPONIBILIDAD (ID_BLOQUEO, ID_CAMION, ID_TRAMO, DESDE, HASTA, MOTIVO) VALUES 
  (1, 11, NULL, '2025-11-10 08:00:00', NULL, 'Mantenimiento preventivo programado'),
  
-- Camión 1 asignado a un tramo (con fecha de finalización estimada)
  (2, 1, 101, '2025-11-18 06:00:00', '2025-11-19 18:00:00', 'Asignado a tramo Buenos Aires - Rosario'),
  
-- Camión 5 asignado a otro tramo
  (3, 5, 102, '2025-11-18 09:00:00', '2025-11-20 15:00:00', 'Asignado a tramo Córdoba - Mendoza'),
  
-- Bloqueo histórico completado (camión 3)
  (4, 3, 100, '2025-11-15 07:00:00', '2025-11-17 16:00:00', 'Asignado a tramo completado Buenos Aires - Paraná'),
  
-- Camión 7 en reparación
  (5, 7, NULL, '2025-11-16 10:00:00', '2025-11-22 17:00:00', 'Reparación de motor'),
  
-- Camión 10 asignado a tramo actual
  (6, 10, 103, '2025-11-17 08:00:00', '2025-11-21 20:00:00', 'Asignado a tramo Rosario - Tucumán')
ON CONFLICT DO NOTHING;

-- Actualizar secuencia de bloqueos
SELECT setval('SEQ_BLOQUEO_DISP', (SELECT MAX(ID_BLOQUEO) FROM BLOQUEO_DISPONIBILIDAD));

-- =========================================================================
-- MENSAJE DE CONFIRMACIÓN
-- =========================================================================
DO $$
DECLARE
    total_transportistas INTEGER;
    total_camiones INTEGER;
    total_bloqueos INTEGER;
    camiones_disponibles INTEGER;
BEGIN
    SELECT COUNT(*) INTO total_transportistas FROM TRANSPORTISTA;
    SELECT COUNT(*) INTO total_camiones FROM CAMION;
    SELECT COUNT(*) INTO total_bloqueos FROM BLOQUEO_DISPONIBILIDAD;
    SELECT COUNT(*) INTO camiones_disponibles FROM CAMION WHERE DISPONIBLE = true;
    
    RAISE NOTICE '✅ Datos de Flota cargados correctamente:';
    RAISE NOTICE '   - Transportistas: %', total_transportistas;
    RAISE NOTICE '   - Camiones: % (% disponibles)', total_camiones, camiones_disponibles;
    RAISE NOTICE '   - Bloqueos de disponibilidad: %', total_bloqueos;
END $$;
