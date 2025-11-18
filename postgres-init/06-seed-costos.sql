-- =========================================================================
-- 06-seed-costos.sql
-- Datos iniciales para el microservicio de Costos
-- =========================================================================

\c backend_db;
SET search_path TO costos;

-- =========================================================================
-- DATOS DE PRUEBA - Cálculos de Costo
-- =========================================================================
INSERT INTO CALCULO_COSTO (ID_PEDIDO, ID_CAMION, PESO_KG, VOLUMEN_M3, DISTANCIA_KM, COSTO_TRANSPORTE, COSTO_COMBUSTIBLE, COSTO_MANEJO, COSTO_TOTAL, MONEDA, ESTADO, DESCRIPCION_RUTA) VALUES 
  (1, 1, 500.00, 5.5, 250.0, 37625.00, 8750.00, 2000.00, 48375.00, 'ARS', 'COMPLETADO', 'Buenos Aires - Rosario'),
  (2, 2, 750.00, 8.0, 500.0, 90000.00, 20000.00, 3500.00, 113500.00, 'ARS', 'COMPLETADO', 'Buenos Aires - Córdoba'),
  (3, 3, 1000.00, 10.0, 400.0, 66300.00, 15200.00, 3000.00, 84500.00, 'ARS', 'EN_PROGRESO', 'Córdoba - Mendoza'),
  (4, 4, 600.00, 6.5, 350.0, 68250.00, 14700.00, 2500.00, 85450.00, 'ARS', 'PENDIENTE', 'Rosario - Santa Fe'),
  (5, 5, 800.00, 9.0, 300.0, 48075.00, 10500.00, 2800.00, 61375.00, 'ARS', 'COMPLETADO', 'Buenos Aires - La Plata'),
  (6, 1, 450.00, 5.0, 200.0, 30100.00, 7000.00, 1500.00, 38600.00, 'ARS', 'PENDIENTE', 'La Plata - Tandil'),
  (7, 2, 700.00, 7.5, 450.0, 81000.00, 18000.00, 3200.00, 102200.00, 'ARS', 'EN_PROGRESO', 'Tandil - Mar del Plata'),
  (8, 3, 950.00, 9.5, 380.0, 62985.00, 14440.00, 2900.00, 80325.00, 'ARS', 'COMPLETADO', 'Mar del Plata - Bahía Blanca'),
  (9, 4, 550.00, 6.0, 320.0, 62400.00, 13440.00, 2400.00, 78240.00, 'ARS', 'PENDIENTE', 'Bahía Blanca - Neuquén'),
  (10, 5, 1200.00, 11.0, 600.0, 102000.00, 23400.00, 4000.00, 129400.00, 'ARS', 'COMPLETADO', 'Neuquén - Río Gallegos')
ON CONFLICT DO NOTHING;

-- Actualizar secuencia de cálculos de costo
SELECT setval('SEQ_CALCULO_COSTO', (SELECT MAX(ID_CALCULO_COSTO) FROM CALCULO_COSTO));

-- =========================================================================
-- MENSAJE DE CONFIRMACIÓN
-- =========================================================================
DO $$
DECLARE
    total_calculos INTEGER;
    costo_total_general DECIMAL;
BEGIN
    SELECT COUNT(*) INTO total_calculos FROM CALCULO_COSTO;
    SELECT SUM(COSTO_TOTAL) INTO costo_total_general FROM CALCULO_COSTO;
    
    RAISE NOTICE '✅ Datos de Costos cargados correctamente:';
    RAISE NOTICE '   - Cálculos de costo registrados: %', total_calculos;
    RAISE NOTICE '   - Costo total general: ARS %', costo_total_general;
END $$;
