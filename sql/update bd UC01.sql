-- =============================================================================
-- MIGRACIÓN BASE DE DATOS - SECU (CU01)
-- Agrega el control booleano para cambio obligatorio de contraseña
-- =============================================================================

-- 1. Agregar columna booleana a la tabla Usuario (por defecto TRUE para nuevos usuarios)
ALTER TABLE "PROYECTO"."Usuario"
    ADD COLUMN requiere_cambio_clave BOOLEAN NOT NULL DEFAULT TRUE;

-- 2. Desactivar la bandera para el Administrador inicial
UPDATE "PROYECTO"."Usuario"
SET requiere_cambio_clave = FALSE
WHERE correo = 'admin@secu.edu.uy';