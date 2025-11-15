-- Script para insertar datos de prueba (seed data)
-- Este script se ejecuta después del script de inicialización

-- Puedes agregar aquí datos de prueba para tus microservicios
-- Por ejemplo:

-- Datos de ejemplo para el esquema de costos
-- CREATE TABLE IF NOT EXISTS costos.ejemplo (
--     id SERIAL PRIMARY KEY,
--     nombre VARCHAR(255),
--     valor DECIMAL(10,2)
-- );

-- INSERT INTO costos.ejemplo (nombre, valor) VALUES 
--     ('Ejemplo 1', 100.00),
--     ('Ejemplo 2', 200.00);

-- Datos de ejemplo para el esquema de flota
-- CREATE TABLE IF NOT EXISTS flota.ejemplo (
--     id SERIAL PRIMARY KEY,
--     vehiculo VARCHAR(255),
--     estado VARCHAR(50)
-- );

-- Datos de ejemplo para el esquema de logistica
-- CREATE TABLE IF NOT EXISTS logistica.ejemplo (
--     id SERIAL PRIMARY KEY,
--     ruta VARCHAR(255),
--     destino VARCHAR(255)
-- );

-- Mensaje de confirmación
DO $$
BEGIN
    RAISE NOTICE 'Datos de prueba cargados correctamente (si los hay)';
END $$;
