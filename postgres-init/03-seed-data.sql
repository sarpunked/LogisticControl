-- =========================================================================
-- 03-seed-data.sql
-- Datos iniciales necesarios para que la aplicación funcione
-- =========================================================================

\c backend_db;
SET search_path TO logistica;

-- =========================================================================
-- CATÁLOGOS - Estados de Solicitud
-- =========================================================================
INSERT INTO ESTADO_SOLICITUD (ID_ESTADO_SOLICITUD, CODIGO, DESCRIPCION) VALUES 
  (1, 'PENDIENTE', 'Solicitud creada, pendiente de asignar'),
  (2, 'CONFIRMADA', 'Solicitud confirmada y en proceso'),
  (3, 'EN_TRAYECTO', 'El contenedor está en camino'),
  (4, 'ENTREGADA', 'Contenedor entregado exitosamente'),
  (5, 'CANCELADA', 'Solicitud cancelada')
ON CONFLICT DO NOTHING;

-- =========================================================================
-- CATÁLOGOS - Estados de Tramo
-- =========================================================================
INSERT INTO ESTADO_TRAMO (ID_ESTADO_TRAMO, CODIGO, DESCRIPCION) VALUES 
  (1, 'PLANIFICADO', 'Tramo planificado'),
  (2, 'EN_PROGRESO', 'Tramo en ejecución'),
  (3, 'COMPLETADO', 'Tramo completado'),
  (4, 'RETRASADO', 'Tramo con retraso'),
  (5, 'CANCELADO', 'Tramo cancelado')
ON CONFLICT DO NOTHING;

-- =========================================================================
-- CATÁLOGOS - Tipos de Tramo
-- =========================================================================
INSERT INTO TIPO_TRAMO (ID_TIPO_TRAMO, CODIGO, DESCRIPCION) VALUES 
  (1, 'TERRESTRE', 'Transporte terrestre'),
  (2, 'FERROVIARIO', 'Transporte por ferrocarril'),
  (3, 'MARITIMO', 'Transporte marítimo'),
  (4, 'AEREO', 'Transporte aéreo'),
  (5, 'DEPOSITO', 'Paso por depósito de almacenamiento')
ON CONFLICT DO NOTHING;

-- =========================================================================
-- DATOS DE PRUEBA - Ubicaciones
-- =========================================================================
INSERT INTO UBICACION (LAT, LNG, DIRECCION_TEXTUAL) VALUES 
  (-34.6037, -58.3816, 'Buenos Aires, Argentina'),
  (-34.9011, -56.1645, 'Montevideo, Uruguay'),
  (-31.6373, -60.7000, 'Paraná, Entre Ríos'),
  (-32.9068, -60.6318, 'Rosario, Santa Fe'),
  (-27.4898, -55.5032, 'Puerto Iguazú, Misiones')
ON CONFLICT DO NOTHING;

-- =========================================================================
-- DATOS DE PRUEBA - Clientes
-- =========================================================================
INSERT INTO CLIENTE (NOMBRE, APELLIDO, EMAIL, TELEFONO) VALUES 
  ('Juan', 'Pérez', 'juan.perez@example.com', '+54 11 2345-6789'),
  ('María', 'García', 'maria.garcia@example.com', '+54 11 3456-7890'),
  ('Carlos', 'López', 'carlos.lopez@example.com', '+54 11 4567-8901')
ON CONFLICT DO NOTHING;

-- =========================================================================
-- DATOS DE PRUEBA - Depósitos
-- =========================================================================
INSERT INTO DEPOSITO (ID_UBICACION, NOMBRE, DESCRIPCION) VALUES 
  (1, 'Depósito Central BA', 'Centro de distribución principal en Buenos Aires'),
  (3, 'Depósito Paraná', 'Centro de almacenamiento en Paraná'),
  (4, 'Depósito Rosario', 'Centro de distribución en Rosario')
ON CONFLICT DO NOTHING;

-- =========================================================================
-- MENSAJE DE CONFIRMACIÓN
-- =========================================================================
DO $$
BEGIN
    RAISE NOTICE '✅ Datos iniciales cargados correctamente en el schema logistica';
END $$;

