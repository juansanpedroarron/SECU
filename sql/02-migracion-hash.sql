-- =============================================================================
-- MIGRACIÓN BASE DE DATOS - SECU (CU01)
-- Paso A: agrega la columna requiere_cambio_clave (script original de Jorge)
-- Paso B: actualiza las contraseñas existentes al nuevo formato con hash SHA-256
-- =============================================================================

-- A.1. Agregar columna booleana a la tabla Usuario (por defecto TRUE para nuevos usuarios)
ALTER TABLE "PROYECTO"."Usuario"
    ADD COLUMN requiere_cambio_clave BOOLEAN NOT NULL DEFAULT TRUE;

-- A.2. Desactivar la bandera para el Administrador inicial
UPDATE "PROYECTO"."Usuario"
SET requiere_cambio_clave = FALSE
WHERE correo = 'admin@secu.edu.uy';

-- B.1. Actualizar la contraseña del admin a su versión con hash SHA-256
-- (este hash corresponde al texto "Proyecto2026!")
UPDATE "PROYECTO"."Usuario"
SET contrasenia = '65eb43da2348d99aa77a0680ab927ce211cb8384891997c14c2fd125f39247d5'
WHERE correo = 'admin@secu.edu.uy';

-- B.2. Borrar los usuarios de prueba creados antes del cambio (su contraseña
-- quedó guardada en texto plano y ya no sirve para el login). El ON DELETE
-- CASCADE se encarga de borrar también su fila en Administrador/EvaluadorExterno.
DELETE FROM "PROYECTO"."Usuario" WHERE correo <> 'admin@secu.edu.uy';
