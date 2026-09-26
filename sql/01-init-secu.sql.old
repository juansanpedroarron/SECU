-- =============================================================================
-- PROYECTO DESARROLLO - SECU (Sistema de Evaluación de Convocatorias UTEC)
-- Grupo 10: ANGLO Deploy
-- Script DDL de creación de Esquema, Tablas, Restricciones e Índices
-- Motor: PostgreSQL 16+ | Esquema de trabajo: PROYECTO
-- =============================================================================

-- 1. Creación e inicialización del esquema de trabajo
CREATE SCHEMA IF NOT EXISTS "PROYECTO";
SET search_path TO "PROYECTO";

-- Limpieza de tablas previas (para re-ejecución limpia)
DROP TABLE IF EXISTS "PROYECTO"."EvaluacionCriterio" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Criterio" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."SeccionRubrica" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Evaluacion" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."EvaluadorExternoPostulacion" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."DocumentoAdjunto" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."TutorUtecPostulacion" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."TutorUtec" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Postulacion" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Formacion" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Posgrado" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Carrera" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Institucion" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."CelularesPostulante" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Postulante" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."DocumentoTipoConvocatoria" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."DocumentoTipo" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Convocatoria" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."DeptoAcademico" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Sede" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."EvaluadorExterno" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Administrador" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."TelefonosUsuario" CASCADE;
DROP TABLE IF EXISTS "PROYECTO"."Usuario" CASCADE;

-- =============================================================================
-- TABLAS DEL MÓDULO DE USUARIOS Y ACCESOS
-- =============================================================================

-- Tabla: Usuario
CREATE TABLE "PROYECTO"."Usuario" (
    id_usuario BIGSERIAL PRIMARY KEY,
    ci VARCHAR(20) NOT NULL CONSTRAINT uk_usuario_ci UNIQUE,
    correo VARCHAR(100) NOT NULL CONSTRAINT uk_usuario_correo UNIQUE,
    contrasenia VARCHAR(255) NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    nacionalidad VARCHAR(50) NOT NULL,
    calle VARCHAR(100),
    numero_domicilio VARCHAR(20),
    rol VARCHAR(50) NOT NULL CONSTRAINT chk_usuario_rol CHECK (rol IN ('Administrador', 'Evaluador externo')),
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo' CONSTRAINT chk_usuario_estado CHECK (estado IN ('Activo', 'Inactivo'))
);

-- Tabla: TelefonosUsuario
CREATE TABLE "PROYECTO"."TelefonosUsuario" (
    id_telefono BIGSERIAL PRIMARY KEY,
    id_usuario BIGINT NOT NULL REFERENCES "PROYECTO"."Usuario"(id_usuario) ON DELETE CASCADE,
    num_telefono VARCHAR(30) NOT NULL
);

-- Tabla: Administrador (Especialización de Usuario)
CREATE TABLE "PROYECTO"."Administrador" (
    id_administrador BIGINT PRIMARY KEY REFERENCES "PROYECTO"."Usuario"(id_usuario) ON DELETE CASCADE
);

-- Tabla: EvaluadorExterno (Especialización de Usuario)
CREATE TABLE "PROYECTO"."EvaluadorExterno" (
    id_evaluador_ex BIGINT PRIMARY KEY REFERENCES "PROYECTO"."Usuario"(id_usuario) ON DELETE CASCADE
);

-- =============================================================================
-- TABLAS CATÁLOGOS INSTITUCIONALES Y CONVOCATORIA
-- =============================================================================

-- Tabla: Sede
CREATE TABLE "PROYECTO"."Sede" (
    id_sede SERIAL PRIMARY KEY,
    nombre_sede VARCHAR(100) NOT NULL CONSTRAINT uk_sede_nombre UNIQUE
);

-- Tabla: DeptoAcademico
CREATE TABLE "PROYECTO"."DeptoAcademico" (
    id_depto_academico SERIAL PRIMARY KEY,
    nombre_dep VARCHAR(100) NOT NULL CONSTRAINT uk_depto_nombre UNIQUE
);

-- Tabla: Convocatoria
CREATE TABLE "PROYECTO"."Convocatoria" (
    id_convocatoria BIGSERIAL PRIMARY KEY,
    id_administrador BIGINT NOT NULL REFERENCES "PROYECTO"."Administrador"(id_administrador),
    nombre_convocatoria VARCHAR(150) NOT NULL,
    anio_convocatoria INT NOT NULL CONSTRAINT chk_convocatoria_anio CHECK (anio_convocatoria >= 2020),
    descripcion TEXT,
    cantidad_becas INT NOT NULL CONSTRAINT chk_convocatoria_becas CHECK (cantidad_becas > 0),
    tipo_beca VARCHAR(100) NOT NULL CONSTRAINT chk_convocatoria_tipo CHECK (tipo_beca IN ('Iniciación a la investigación', 'Posgrado', 'Posdoctorado')),
    estado VARCHAR(20) NOT NULL DEFAULT 'Borrador' CONSTRAINT chk_convocatoria_estado CHECK (estado IN ('Borrador', 'Publicada', 'Cerrada')),
    fecha_apertura TIMESTAMP NOT NULL,
    fecha_cierre TIMESTAMP NOT NULL,
    CONSTRAINT chk_convocatoria_fechas CHECK (fecha_cierre > fecha_apertura)
);

-- Tabla: DocumentoTipo
CREATE TABLE "PROYECTO"."DocumentoTipo" (
    id_documento_tipo SERIAL PRIMARY KEY,
    nombre_tipo_doc VARCHAR(100) NOT NULL CONSTRAINT uk_doc_tipo_nombre UNIQUE
);

-- Tabla Intermedia: DocumentoTipoConvocatoria
CREATE TABLE "PROYECTO"."DocumentoTipoConvocatoria" (
    id_documento_tipo INT NOT NULL REFERENCES "PROYECTO"."DocumentoTipo"(id_documento_tipo),
    id_convocatoria BIGINT NOT NULL REFERENCES "PROYECTO"."Convocatoria"(id_convocatoria) ON DELETE CASCADE,
    obligatorio BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_documento_tipo, id_convocatoria)
);

-- =============================================================================
-- TABLAS DE POSTULANTE Y FORMACIÓN ACADÉMICA
-- =============================================================================

-- Tabla: Postulante
CREATE TABLE "PROYECTO"."Postulante" (
    id_postulante BIGSERIAL PRIMARY KEY,
    documento VARCHAR(20) NOT NULL,
    tipo_documento VARCHAR(20) NOT NULL CONSTRAINT chk_postulante_tipo_doc CHECK (tipo_documento IN ('CI', 'Pasaporte', 'Otro')),
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    pais_procedencia VARCHAR(50) NOT NULL,
    departamento_procedencia VARCHAR(50),
    localidad_procedencia VARCHAR(50),
    es_docente_utec BOOLEAN NOT NULL DEFAULT FALSE,
    actividad_laboral TEXT,
    nacionalidad VARCHAR(50) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    calle VARCHAR(100),
    numero_domicilio VARCHAR(20),
    apartamento VARCHAR(20),
    bis VARCHAR(10),
    CONSTRAINT uk_postulante_documento UNIQUE (documento, tipo_documento)
);

-- Tabla: CelularesPostulante
CREATE TABLE "PROYECTO"."CelularesPostulante" (
    id_celular BIGSERIAL PRIMARY KEY,
    id_postulante BIGINT NOT NULL REFERENCES "PROYECTO"."Postulante"(id_postulante) ON DELETE CASCADE,
    num_celular VARCHAR(30) NOT NULL
);

-- Tabla: Institucion
CREATE TABLE "PROYECTO"."Institucion" (
    id_institucion SERIAL PRIMARY KEY,
    nombre_institucion VARCHAR(150) NOT NULL CONSTRAINT uk_institucion_nombre UNIQUE
);

-- Tabla: Carrera
CREATE TABLE "PROYECTO"."Carrera" (
    id_carrera SERIAL PRIMARY KEY,
    nombre_carrera VARCHAR(150) NOT NULL CONSTRAINT uk_carrera_nombre UNIQUE
);

-- Tabla: Posgrado
CREATE TABLE "PROYECTO"."Posgrado" (
    id_posgrado SERIAL PRIMARY KEY,
    id_institucion INT NOT NULL REFERENCES "PROYECTO"."Institucion"(id_institucion),
    nombre_posgrado VARCHAR(150) NOT NULL
);

-- Tabla: Formacion (Académica del Postulante)
CREATE TABLE "PROYECTO"."Formacion" (
    id_postulante BIGINT PRIMARY KEY REFERENCES "PROYECTO"."Postulante"(id_postulante) ON DELETE CASCADE,
    id_carrera INT REFERENCES "PROYECTO"."Carrera"(id_carrera),
    id_posgrado INT REFERENCES "PROYECTO"."Posgrado"(id_posgrado)
);

-- =============================================================================
-- TABLAS DEL PROCESO DE POSTULACIÓN Y TUTORÍA
-- =============================================================================

-- Tabla: Postulacion
CREATE TABLE "PROYECTO"."Postulacion" (
    id_postulacion BIGSERIAL PRIMARY KEY,
    id_postulante BIGINT NOT NULL REFERENCES "PROYECTO"."Postulante"(id_postulante),
    id_convocatoria BIGINT NOT NULL REFERENCES "PROYECTO"."Convocatoria"(id_convocatoria),
    id_depto_academico INT NOT NULL REFERENCES "PROYECTO"."DeptoAcademico"(id_depto_academico),
    id_sede INT NOT NULL REFERENCES "PROYECTO"."Sede"(id_sede),
    nombre_proyecto VARCHAR(200) NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'Registrada' CONSTRAINT chk_postulacion_estado CHECK (estado IN ('Registrada', 'En revisión', 'No elegible', 'En evaluación', 'Evaluada', 'Aprobada', 'Rechazada', 'Cancelada')),
    cantidad_meses INT NOT NULL CONSTRAINT chk_postulacion_meses CHECK (cantidad_meses > 0),
    linea_investigacion VARCHAR(150) NOT NULL,
    fecha_solicitud TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacion_ces TEXT,
    grupo_investigacion VARCHAR(150) NOT NULL,
    otro_g_investigacion VARCHAR(150),
    puntaje_consolidado NUMERIC(5,2),
    orden_final_ces INT,
    orden_pre_calculado INT,
    CONSTRAINT uk_postulante_convocatoria UNIQUE (id_postulante, id_convocatoria)
);

-- Tabla: TutorUtec
CREATE TABLE "PROYECTO"."TutorUtec" (
    id_tutor SERIAL PRIMARY KEY,
    correo_utec VARCHAR(100) NOT NULL CONSTRAINT uk_tutor_correo UNIQUE,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    departamento_area VARCHAR(100)
);

-- Tabla Intermedia: TutorUtecPostulacion
CREATE TABLE "PROYECTO"."TutorUtecPostulacion" (
    id_tutor INT NOT NULL REFERENCES "PROYECTO"."TutorUtec"(id_tutor),
    id_postulacion BIGINT NOT NULL REFERENCES "PROYECTO"."Postulacion"(id_postulacion) ON DELETE CASCADE,
    rol_tutor VARCHAR(50) NOT NULL CONSTRAINT chk_rol_tutor CHECK (rol_tutor IN ('Tutor Principal', 'Co-tutor')),
    PRIMARY KEY (id_tutor, id_postulacion)
);

-- Tabla: DocumentoAdjunto
CREATE TABLE "PROYECTO"."DocumentoAdjunto" (
    id_documento_adjunto BIGSERIAL PRIMARY KEY,
    id_documento_tipo INT NOT NULL REFERENCES "PROYECTO"."DocumentoTipo"(id_documento_tipo),
    id_postulacion BIGINT NOT NULL REFERENCES "PROYECTO"."Postulacion"(id_postulacion) ON DELETE CASCADE,
    ruta_archivo VARCHAR(255) NOT NULL
);

-- =============================================================================
-- TABLAS DEL PROCESO DE EVALUACIÓN Y RÚBRICA
-- =============================================================================

-- Tabla Intermedia: EvaluadorExternoPostulacion (Asignación de Evaluadores)
CREATE TABLE "PROYECTO"."EvaluadorExternoPostulacion" (
    id_evaluador_ex BIGINT NOT NULL REFERENCES "PROYECTO"."EvaluadorExterno"(id_evaluador_ex),
    id_postulacion BIGINT NOT NULL REFERENCES "PROYECTO"."Postulacion"(id_postulacion) ON DELETE CASCADE,
    PRIMARY KEY (id_evaluador_ex, id_postulacion)
);

-- Tabla: Evaluacion
CREATE TABLE "PROYECTO"."Evaluacion" (
    id_evaluacion BIGSERIAL PRIMARY KEY,
    id_postulacion BIGINT NOT NULL REFERENCES "PROYECTO"."Postulacion"(id_postulacion) ON DELETE CASCADE,
    id_evaluador_ex BIGINT NOT NULL REFERENCES "PROYECTO"."EvaluadorExterno"(id_evaluador_ex),
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente' CONSTRAINT chk_evaluacion_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Completada')),
    juicio_global TEXT,
    comentario_evaluador TEXT,
    puntaje_total NUMERIC(5,2),
    CONSTRAINT uk_evaluacion_dupla UNIQUE (id_postulacion, id_evaluador_ex)
);

-- Tabla: SeccionRubrica
CREATE TABLE "PROYECTO"."SeccionRubrica" (
    id_seccion_rubrica SERIAL PRIMARY KEY,
    nombre_seccion VARCHAR(100) NOT NULL CONSTRAINT uk_seccion_nombre UNIQUE,
    peso NUMERIC(5,2) NOT NULL CONSTRAINT chk_seccion_peso CHECK (peso > 0 AND peso <= 100)
);

-- Tabla: Criterio
CREATE TABLE "PROYECTO"."Criterio" (
    id_criterio SERIAL PRIMARY KEY,
    id_seccion_rubrica INT NOT NULL REFERENCES "PROYECTO"."SeccionRubrica"(id_seccion_rubrica),
    nombre_criterio VARCHAR(150) NOT NULL
);

-- Tabla Intermedia: EvaluacionCriterio
CREATE TABLE "PROYECTO"."EvaluacionCriterio" (
    id_evaluacion BIGINT NOT NULL REFERENCES "PROYECTO"."Evaluacion"(id_evaluacion) ON DELETE CASCADE,
    id_criterio INT NOT NULL REFERENCES "PROYECTO"."Criterio"(id_criterio),
    puntaje INT NOT NULL CONSTRAINT chk_criterio_puntaje CHECK (puntaje BETWEEN 1 AND 5),
    PRIMARY KEY (id_evaluacion, id_criterio)
);

-- =============================================================================
-- ÍNDICES PARA OPTIMIZACIÓN DE CONSULTAS Y BÚSQUEDAS
-- =============================================================================

CREATE INDEX idx_usuario_correo ON "PROYECTO"."Usuario"(correo);
CREATE INDEX idx_usuario_ci ON "PROYECTO"."Usuario"(ci);
CREATE INDEX idx_convocatoria_estado ON "PROYECTO"."Convocatoria"(estado);
CREATE INDEX idx_postulacion_estado ON "PROYECTO"."Postulacion"(estado);
CREATE INDEX idx_postulacion_convocatoria ON "PROYECTO"."Postulacion"(id_convocatoria);
CREATE INDEX idx_postulacion_postulante ON "PROYECTO"."Postulacion"(id_postulante);
CREATE INDEX idx_evaluacion_postulacion ON "PROYECTO"."Evaluacion"(id_postulacion);
CREATE INDEX idx_documento_postulacion ON "PROYECTO"."DocumentoAdjunto"(id_postulacion);

-- =============================================================================
-- INSERCIÓN DE DATOS HARDCODE (CATÁLOGOS E INICIALIZACIÓN)
-- =============================================================================

-- Sedes UTEC
INSERT INTO "PROYECTO"."Sede" (nombre_sede) VALUES
('Centro-Sur'),
('Este'),
('Norte'),
('Suroeste');

-- Departamentos Académicos
INSERT INTO "PROYECTO"."DeptoAcademico" (nombre_dep) VALUES
('Departamento de Innovación y Emprendimiento'),
('Departamento de Tecnologías de la Información'),
('Departamento de Energías Renovables'),
('Departamento de Procesos Industriales');

-- Tipos de Documentos Requeridos (CU06)
INSERT INTO "PROYECTO"."DocumentoTipo" (nombre_tipo_doc) VALUES
('Plan de trabajo'),
('Presupuesto'),
('Constancia de inscripción al posgrado'),
('Escolaridad de grado'),
('CVuy del postulante'),
('CVuy del tutor'),
('Carta aval del tutor'),
('Carta de motivación');

-- Secciones de la Rúbrica de Evaluación (CU09)
INSERT INTO "PROYECTO"."SeccionRubrica" (nombre_seccion, peso) VALUES
('Antecedentes del postulante', 20.00),
('Antecedentes del tutor y grupo receptor', 20.00),
('Descripción del plan de trabajo', 25.00),
('Cronograma de actividades', 15.00),
('Aporte al desarrollo del postulante', 10.00),
('Aporte al grupo receptor', 10.00);

-- Criterios por Sección
INSERT INTO "PROYECTO"."Criterio" (id_seccion_rubrica, nombre_criterio) VALUES
(1, 'Mérito académico y escolaridad de grado/posgrado'),
(1, 'Calidad de antecedentes y producciones previas en CVuy'),
(2, 'Trayectoria y producción científica reciente del tutor'),
(2, 'Capacidad y fortaleza del grupo de investigación receptor'),
(3, 'Claridad, rigor metodológico y viabilidad del plan propuesto'),
(3, 'Innovación e impacto de la propuesta de investigación'),
(4, 'Coherencia y distribución temporal de hitos y actividades'),
(5, 'Contribución a la formación académica del becario'),
(6, 'Impacto directo en las líneas de investigación del grupo receptor');

-- Usuario Administrador Inicial
INSERT INTO "PROYECTO"."Usuario" (ci, correo, contrasenia, nombre, apellido, nacionalidad, rol, estado) VALUES
('12345678', 'admin@secu.edu.uy', 'Proyecto2026!', 'Administrador', 'SECU', 'Uruguaya', 'Administrador', 'Activo');

INSERT INTO "PROYECTO"."Administrador" (id_administrador) VALUES (1);
