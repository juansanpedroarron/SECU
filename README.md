# SECU — Sistema de Evaluación de Convocatorias UTEC
**Licenciatura en Tecnologías de la Información — UTEC (Generación 2026)**  
**Grupo 10 — ANGLO Deploy**

---

## Descripción del Proyecto
**SECU** es una plataforma de software desarrollada en Java y PostgreSQL concebida para centralizar, automatizar y auditar el proceso de postulación, evaluación y selección de becas académicas de la Universidad Tecnológica (UTEC).

---

## Integrantes del Equipo (ANGLO Deploy)
* **Jorge Pedreira** — Java Developer (Apoyo)
* **Steven Cecilia** — DBA & Base de Datos
* **Juan San Pedro** — Java Developer (Líder)
* **Facundo Fernández** — Software QA & Testing
* **Rocio Cortazzo** — Líder de Proyecto & Coordinación QA

---

## Módulos Implementados
El sistema cubre los 4 módulos funcionales asignados al Grupo 10:

1. **CU01 – Autenticación y Gestión de Sesión:**
    * Inicio de sesión seguro con control de estado ('Activo'/'Inactivo') y rol.
    * Obligatoriedad de cambio de contraseña en primer ingreso o tras restablecimiento (control mediante campo `requiere_cambio_clave`).
    * Flujo de recuperación de contraseña con generación de clave temporal.
2. **CU03 – Gestión de Usuarios y Credenciales Iniciales:**
    * Registro, modificación y baja lógica (inactivación) de Administradores y Evaluadores Externos.
    * Validación de unicidad de cédula (con DV) y correo electrónico.
    * Asignación automática de perfiles especializados.
3. **CU08 – Asignación de Evaluadores:**
    * Designación de duplas de evaluadores externos por postulación.
4. **CU09 – Rúbrica de Evaluación:**
    * Calificación cuantitativa por criterios y ponderación automática sobre las 6 secciones fijas de la rúbrica (suma del 100%).

### Módulos Opcionales Integrados
5. **CU06 – Gestión de Documentos Adjuntos (Opcional):**
    * Carga, conservación y validación de archivos en formato PDF (límite de 10 MB) para respaldo de las postulaciones.
6. **CU11 – Registro del Orden Final CES (Opcional):**
    * Registro de la prelación definitiva determinada por el Consejo de Enseñanza Superior (CES) con justificación obligatoria cuando difiere del orden calculado por SECU.
7. **CU12 – Vista Consolidada y Reportes (Opcional):**
    * Panel integral de consulta del ciclo completo de evaluación y exportación de datos a planillas Excel.

---

## Patrones de Diseño Implementados

El sistema implementa una arquitectura orientada a objetos desacoplada mediante **4 patrones de diseño**:

| Patrón | Nivel de Pauta | Clase(s) Participante(s) | Funcionalidad y Justificación Técnica |
| :--- | :--- | :--- | :--- |
| **Singleton** | Mínimo Requerido | `ConexionBD` | Garantiza una **única instancia activa de conexión JDBC** hacia la base de datos PostgreSQL, gestionando eficientemente el ciclo de vida del recurso. |
| **Factory Method** | Mínimo Requerido | `PerfilUsuarioFactory`, `PerfilUsuarioDAO` | Encapsula la lógica de creación de objetos DAO de perfil específicos (`AdministradorDAO` o `EvaluadorExternoDAO`) según el rol del usuario. |
| **Proxy** | Nivel Esperado | `SeguridadProxy` | Intercepta todas las operaciones hacia la capa de datos. **Valida sesión activa y autoriza permisos de Administrador** antes de delegar la ejecución a `UsuarioDAO`. Lanza `AccesoDenegadoException` ante accesos no autorizados. |
| **Facade** *(Fachada / Servicio)* | **Supera las Expectativas** | `UsuarioService` | Proporciona una **interfaz unificada para la consola (`Main`)**, ocultando la coordinación interna entre la seguridad (`SeguridadProxy`) y la persistencia (`UsuarioDAO`), logrando un desacoplamiento total de la capa de presentación. |

---

## Cifrado de Contraseñas y Seguridad
* **Clase responsable:** `ServicioCifrado.java`
* **Mecanismo:** Servicio aislado que implementa un cifrado artesanal y reversible: cada carácter se desplaza según su posición (`código + (índice + 1)`). `hashPassword` delega en `cifrar`, y `descifrar` aplica la operación inversa. No es un hash criptográfico; se recomienda migrar a BCrypt o Argon2 en un entorno productivo.
* **Aislamiento:** La lógica de cifrado se encuentra totalmente desvinculada de la interfaz de usuario (`Main`) y de la capa de acceso a datos (`UsuarioDAO`).
* **Persistencia:** La base de datos PostgreSQL almacena el texto cifrado resultante en la columna `contrasenia` de la tabla `PROYECTO.Usuarios`.

---

## Excepciones Personalizadas
* **`AccesoDenegadoException`**: Excepción de negocio derivada de `SecurityException`. Se dispara desde el `SeguridadProxy` cuando un usuario intenta ejecutar una acción reservada para Administradores o sin haber iniciado sesión. Es capturada por la consola (`Main`) para informar el error de forma controlada sin detener la ejecución de la aplicación.

---

## Requisitos e Instalación del Entorno

### Prerrequisitos
* Java JDK 17 o superior.
* Apache Maven 3.8+.
* Docker & Docker Desktop (recomendado para la base de datos).

---

## Configuración de la Base de Datos (PostgreSQL)

### Opción 1: Levantamiento con Docker Compose (Recomendado)
Desde la raíz del proyecto, ejecutar en la terminal:
```bash
docker compose up -d
Parámetros de Conexión:
Host: localhost
Puerto: 5432
Base de datos: secu_db
Esquema de trabajo: PROYECTO
Usuario: PROYECTO
Contraseña: Proyecto2026!
URL JDBC: jdbc:postgresql://localhost:5432/secu_db?currentSchema="PROYECTO"
Opción 2: Carga Manual del Script SQL
Si no se utiliza Docker, ejecutar el script oficial consolidado e idempotente sobre PostgreSQL 16+:
sql/01-init-secu.sql
El script recrea el esquema PROYECTO, genera las 24 tablas normalizadas en 3FN y carga las semillas iniciales (incluyendo el usuario Administrador admin@secu.edu.uy con clave Proyecto2026!).
Ejecución de la Aplicación
Compilar el proyecto con Maven:
mvn clean compile
Ejecutar la consola interactiva:
mvn exec:java -Dexec.mainClass="utec.secu.ui.Main"
(O ejecutar la clase Main.java directamente desde el IDE).