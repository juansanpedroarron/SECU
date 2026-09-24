# SECU - Sistema de Evaluación de Convocatorias UTEC

**Grupo 10: ANGLO Deploy**  
*Licenciatura en Tecnologías de la Información — UTEC (Generación 2026)*

---

## Descripción del Proyecto
**SECU** es una plataforma de software diseñada para centralizar, auditar y optimizar el proceso de gestión, postulación y evaluación de becas académicas de la Dirección de Investigación y Desarrollo (DI+D) de la Universidad Tecnológica (UTEC).

Sustituye flujos manuales y dispersos mediante un circuito digital unificado con persistencia transaccional en PostgreSQL, lógica de negocio orientada a objetos en Java y control de calidad basado en pruebas formales.

---

## Integrantes y Roles
* **Steven Cecilia:** Especialista en Base de Datos (DBA)
* **Juan San Pedro:** Desarrollador de Programación Líder (Java Developer)
* **Jorge Pedreira:** Desarrollador de Programación de Apoyo (Java Developer)
* **Facundo Fernández:** Analista de Calidad de Software (QA Tester)
* **Rocío Cortazzo:** Líder de Proyecto y Coordinadora de Testing (QA Lead)

**Tutores:** María Pilar Albacete (Grupo/Testing), Sergio Baudine (Base de Datos), Juan Maccio (Programación).

---

## Módulos Desarrollados y Alcance

### Módulos Obligatorios
1. **CU01 – Autenticación, Gestión de Sesión y Primer Ingreso:** Control de acceso por rol (`Administrador` / `Evaluador externo`), cierre de sesión y gestión de contraseña temporal mediante la bandera `requiere_cambio_clave`.
2. **CU03 – Gestión de Usuarios y Credenciales Iniciales:** Alta, modificación, lista y baja lógica (inactivación) de usuarios con generación de clave temporal.
3. **CU07 – Consulta y Gestión de Postulaciones:** Seguimiento administrativo, filtrado por convocatoria y transiciones de estados (`Registrada`, `En revisión`, `No elegible`, `En evaluación`, `Evaluada`, `Aprobada`, `Rechazada`, `Cancelada`).
4. **CU08 + CU09 – Asignación de Evaluadores y Rúbrica de Evaluación:** Asignación de exactamente dos evaluadores por candidatura y calificación mediante rúbrica fija de 6 secciones con pesos ponderados (suma 100.00%) y escala de 1 a 5.

### Módulos Opcionales
5. **CU06 – Gestión de Documentos Adjuntos:** Reglas de validación para carga de archivos PDF (máx. 10 MB) con 8 tipos obligatorios y hasta 4 opcionales.
6. **CU11 – Registro del Orden Final CES:** Registro del fallo final del Consejo de Enseñanza Superior manteniendo la trazabilidad con el orden precalculado por SECU y observación obligatoria si difieren.
7. **CU12 – Vista Consolidada y Reportes:** Panel unificado de resultados exportable a formato Excel.

---

## Requisitos Previos
* **Java Development Kit (JDK):** Versión 17 o 21.
* **Apache Maven:** Versión 3.8+ (gestión de dependencias).
* **Motor de Base de Datos / Contenedor:** Docker Desktop **o** PostgreSQL 16+ instalado localmente.

---

## Configuración de la Base de Datos y Entorno

### Parámetros Generales de Conexión (JDBC)
* **Host:** `localhost`
* **Puerto:** `5432`
* **Base de Datos:** `secu_db`
* **Esquema:** `PROYECTO`
* **Usuario BD:** `PROYECTO`
* **Contraseña BD:** `Proyecto2026!`
* **URL JDBC:** `jdbc:postgresql://localhost:5432/secu_db?currentSchema=%22PROYECTO%22`

---

### Opción A: Despliegue Rápido con Docker (Recomendado)

1. Iniciar **Docker Desktop**.
2. Desde la terminal en la raíz del proyecto, ejecutar:
   ```bash
   docker compose up -d