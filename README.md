```markdown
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

```

3. Acceso opcional a pgAdmin Web:
* **URL:** `http://localhost:5050`
* **Usuario pgAdmin:** `admin@anglo.com` | **Clave:** `admin`
*(Nota: Para conectar pgAdmin con el contenedor PostgreSQL dentro de la red Docker, usar como Host name: `secu_postgres`).*



---

### Opción B: Configuración Manual Local (Sin Docker / Fallback)

Si no se utiliza Docker, ejecutar los siguientes comandos SQL en la consola de PostgreSQL (`psql` o `pgAdmin` local con usuario `postgres`) para preparar el entorno antes de correr las tablas:

```sql
-- 1. Crear la base de datos de la aplicación
CREATE DATABASE secu_db;

-- 2. Crear el usuario/rol dedicado
CREATE USER "PROYECTO" WITH PASSWORD 'Proyecto2026!';

-- 3. Otorgar permisos administrativos sobre la base
GRANT ALL PRIVILEGES ON DATABASE secu_db TO "PROYECTO";
ALTER USER "PROYECTO" CREATEDB;

```

---

### Inicialización y Estandarización de Datos (Mandatorio)

Independientemente de si se utiliza Docker o instalación local, se debe ejecutar obligatoriamente el script oficial de consolidación sobre la base `secu_db`:

* **Ubicación del script:** `sql/01-init-secu.sql`

Para ejecutarlo mediante la consola de PostgreSQL (`psql`), puedes utilizar el siguiente comando:

```bash
psql -h localhost -U PROYECTO -d secu_db -f sql/01-init-secu.sql

```

*(O bien abrir y ejecutar el contenido de dicho archivo directamente desde tu cliente SQL de preferencia, como pgAdmin).*

Este script realiza de forma automatizada e idempotente:

* Recreación limpia del esquema (`DROP SCHEMA IF EXISTS "PROYECTO" CASCADE; CREATE SCHEMA "PROYECTO";`).
* Creación de las 24 tablas en Tercera Forma Normal (3FN), restricciones CHECK, UNIQUE e índices.
* Creación de la columna `requiere_cambio_clave` en "Usuario".
* Carga del usuario Administrador inicial y catálogos completos (11 tipos de doc, 8 departamentos académicos, 4 sedes, 6 secciones de rúbrica y 16 criterios).

#### Credenciales por Defecto del Sistema (CU01)

| Rol | Correo Electrónico | Contraseña | Estado | Primer Ingreso |
| --- | --- | --- | --- | --- |
| **Administrador SECU** | `admin@secu.edu.uy` | `Proyecto2026!` | Activo | Ingreso directo (`requiere_cambio_clave = FALSE`) |
| **Usuario Nuevo (Alta CU03)** | *Correo del usuario* | *Clave temporal generada (8 chars)* | Activo | Exige cambio obligatorio (`requiere_cambio_clave = TRUE`) |

---

### Patrones de Diseño e Implementación Técnica

| Patrón | Clase / Interfaz Participante | Ubicación / Paquete | Funcionalidad y Uso Concreto |
| --- | --- | --- | --- |
| **Singleton** | `ConexionBD` | `com.secu.persistencia` | Garantiza una única instancia de conexión JDBC compartida hacia PostgreSQL, evitando la apertura innecesaria de múltiples sockets de red. |
| **Factory Method** | `PerfilUsuarioFactory`, `PerfilUsuarioDAO` | `com.secu.persistencia.factory` | Instancia dinámicamente el DAO especializado del perfil (`AdministradorDAO` o `EvaluadorExternoDAO`) según el rol asignado durante el alta de usuario (CU03). |
| **DAO (Data Access Object)** | `UsuarioDAO`, `AdministradorDAO`, `EvaluadorExternoDAO` | `com.secu.persistencia.dao` | Desacopla la lógica de interfaz (Swing) de las sentencias SQL. Traduce los `ResultSet` en objetos del dominio `Usuario`. |
| **Proxy** | `SeguridadProxy / Interceptor` | `com.secu.seguridad` | Intercepta el acceso a recursos protegidos y operaciones críticas, verificando que la sesión esté activa y que el rol tenga permisos antes de delegar la ejecución. |

#### Cifrado de Contraseñas (Seguridad)

Las contraseñas nunca se persisten en texto plano. La clase `UsuarioDAO` utiliza el algoritmo SHA-256 (`hashPassword()`) para convertir la clave ingresada en un digest de 64 caracteres hexadecimales antes de interactuar con la base de datos.

---

## Compilación y Ejecución de la Aplicación

1. **Verificar dependencias y compilar:**
```bash
mvn clean compile

```


2. **Ejecutar la aplicación (Ventana Principal de Login):**
```bash
mvn exec:java -Dexec.mainClass="LoginVentana"

```


3. **Ejecutar Pruebas Unitarias:**
```bash
mvn test

```



---

## Estrategia de Ramas en Git (Git Flow)

* **`main`**: Código estable y probado para entregas oficiales.
* **`develop`**: Rama principal de integración continua.
* **`feature/nombre-funcionalidad`**: Ramas auxiliares para el desarrollo individual de cada caso de uso (ej. `feature/cambio-contrasenia-cu01`).

```

```