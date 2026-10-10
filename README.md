# SECU — Sistema de Evaluación de Convocatorias UTEC

**Licenciatura en Tecnologías de la Información — UTEC (Generación 2026)**
**Grupo 10 — ANGLO Deploy**

---

## Descripción del proyecto

SECU es una aplicación de consola desarrollada en Java 17 y PostgreSQL 16 que centraliza la gestión del proceso de postulación, evaluación y selección de becas académicas de la Universidad Tecnológica (UTEC).

Esta entrega corresponde a la **Etapa 2 — Programación**: primera versión funcional del sistema con los módulos asignados al Grupo 10 implementados e integrados.

---

## Integrantes del equipo (ANGLO Deploy)

| Integrante | Rol |
| :--- | :--- |
| Juan San Pedro | Java Developer (Líder) |
| Jorge Pedreira | Java Developer |
| Steven Cecilia | DBA y Base de Datos |
| Facundo Fernández | Software QA y Testing |
| Rocío Cortazzo | Líder de Proyecto y Coordinación QA |

---

## Módulos desarrollados

Al Grupo 10 le corresponden cuatro módulos. En esta etapa se entregan **tres módulos funcionales**:

### 1. Gestión de roles y acceso a funcionalidades (CU01) — Implementado

- Inicio de sesión por correo y contraseña, con control de estado (Activo / Inactivo) y rol.
- Cambio de contraseña obligatorio en el primer ingreso o tras un restablecimiento, controlado por el campo `req_cam_clave`.
- Recuperación de contraseña ("Olvidé mi contraseña") con generación de clave temporal, disponible para cualquier rol.
- Cambio de contraseña propia, previa verificación de la contraseña vigente.
- Cierre de sesión y menú diferenciado según el rol.

### 2. Gestión de usuarios (CU03) — Implementado

- Alta, consulta, modificación, baja lógica (inactivación) y reactivación de usuarios.
- Validación de unicidad de cédula y correo electrónico.
- Validación de cédula uruguaya con dígito verificador.
- Asignación automática del perfil especializado (Administrador o Evaluador externo).
- Generación y envío de contraseña temporal al crear, restablecer o reactivar un usuario.

### 3. Gestión y revisión de postulaciones (CU07) — Implementado

- Listado de postulaciones y búsqueda por los ocho filtros previstos: convocatoria, postulante, correo electrónico, documento de identidad, tutor, grupo de investigación, estado y rango de fechas.
- Consulta del detalle de una postulación, con sus datos de CU05, los documentos adjuntos de CU06, los tutores y los evaluadores asignados.
- Modificación de los datos del proyecto y del tutor principal, habilitada solo mientras la postulación está Registrada o En revisión.
- Cambio de estado con las transiciones válidas entre los ocho estados definidos, incluidas No elegible y Cancelada.
- Cancelación de los cambios antes de confirmar.

### 4. Gestión del proceso de evaluación (CU08 y CU09) — En desarrollo

Previsto para la Etapa 3. El modelo de datos ya contempla la asignación de evaluadores, la rúbrica con sus seis secciones ponderadas y el registro de puntajes por criterio.

> Los módulos opcionales (CU06 Documentos adjuntos, CU11 Orden final CES y CU12 Reportes) no están implementados. Sus opciones aparecen en el menú identificadas como "Módulo en desarrollo".

---

## Patrones de diseño implementados

| Patrón | Clases participantes | Justificación y uso real |
| :--- | :--- | :--- |
| **Singleton**  | `ConexionBD` | Garantiza una única instancia y una única conexión JDBC compartida hacia PostgreSQL. Todos los DAO la obtienen mediante `getInstancia()`, en lugar de abrir una conexión por consulta. |
| **Factory Method** | `PerfilUsuarioFactory`, `PerfilUsuarioDAO`, `AdministradorDAO`, `EvaluadorExternoDAO` | Encapsula la creación del DAO de perfil que corresponde al rol. Se usa al crear un usuario y al cambiarle el rol, sin que el código cliente dependa de las implementaciones concretas. |
| **Proxy** | `ProxyBase`, `SeguridadProxy`, `PostulacionProxy` | Intercepta toda llamada hacia los DAO y verifica sesión activa y rol antes de delegar en la base. Un evaluador externo que intente listar usuarios o postulaciones recibe `AccesoDenegadoException`. `ProxyBase` concentra las validaciones comunes a ambos proxys. |
| **Facade** | `UsuarioService`, `PostulacionService` | Único punto de entrada de los menús hacia el resto del sistema. Aplica las reglas de negocio y oculta la coordinación entre seguridad y persistencia, de modo que la capa de presentación no conoce los DAO. |

---

## Organización del proyecto

El código está en `src/main/java`, bajo el paquete raíz `utec.secu`, con responsabilidades separadas por paquete:

| Paquete | Responsabilidad |
| :--- | :--- |
| `conexion` | Conexión única a PostgreSQL (`ConexionBD`). |
| `modelo` | Entidades del dominio: `Usuario`, `Postulacion`, `EstadoPostulacion`. |
| `dao` | Acceso a datos. **Todo el SQL del sistema está dentro de este paquete.** |
| `factory` | Creación de los DAO de perfil según el rol. |
| `seguridad` | Control de acceso (proxys) y cifrado de contraseñas. |
| `servicio` | Reglas de negocio, validaciones y envío de correo simulado. |
| `excepciones` | Excepciones de negocio propias. |
| `ui` | Menús de consola. No contiene reglas de negocio ni SQL. |

Se utilizan colecciones de Java para manejar conjuntos de objetos: `List<Usuario>` y `List<Postulacion>` en los listados, y `Map<Integer, String>` para los catálogos de sedes y departamentos.

---

## Excepciones personalizadas

| Excepción | Cuándo se lanza |
| :--- | :--- |
| `AccesoDenegadoException` | Un usuario intenta una operación sin sesión activa o sin el rol requerido. La lanzan los proxys. |
| `DatoInvalidoException` | Un dato ingresado no cumple su formato, longitud, rango o no existe. |
| `OperacionNoPermitidaException` | La operación es válida en general, pero el estado actual de los datos no la admite (por ejemplo, modificar una postulación ya evaluada). |

Las tres se capturan en los menús y se muestran como mensajes al usuario, sin interrumpir la ejecución.

---

## Cifrado de contraseñas

- **Clase responsable:** `ServicioCifrado`, aislada de la interfaz y del acceso a datos.
- **Mecanismo:** cifrado propio y reversible, en el que cada carácter se desplaza según su posición (`código + (índice + 1)`).
- **Persistencia:** en la base se almacena únicamente el texto cifrado, en la columna `contrasenia`.
- **Limitación conocida:** no es un hash criptográfico. En un entorno productivo corresponde migrar a BCrypt o Argon2.

## Envío de correos

El envío de correos está **simulado**: `ServicioCorreo` escribe cada mensaje en el archivo `correos_simulados/bandeja_salida.txt`, que se crea en la carpeta desde donde se ejecuta la aplicación. Las contraseñas temporales nunca se muestran en la consola, de modo que el flujo es equivalente al de un envío real.

---

## Requisitos

- Java JDK 17 o superior
- Apache Maven 3.8 o superior
- Docker y Docker Compose (recomendado para la base de datos)

---

## Base de datos

### Opción 1: Docker Compose (recomendado)

Desde la raíz del proyecto:

```bash
docker compose up -d
```

Levanta PostgreSQL 16 y pgAdmin, y ejecuta automáticamente los scripts de la carpeta `sql` en orden.

Para reiniciar la base desde cero:

```bash
docker compose down -v
docker compose up -d
```

### Opción 2: carga manual

Ejecutar sobre PostgreSQL 16 o superior, en este orden:

1. `sql/01-init-secu.sql` — crea el esquema `PROYECTO`, los dominios, las 24 tablas normalizadas en 3FN, las restricciones y la carga inicial (usuario administrador, sedes, departamentos, tipos de documento y rúbrica).
2. `sql/02-datos-prueba.sql` — carga datos de prueba para poder demostrar los módulos.

### Parámetros de conexión

| Parámetro | Valor |
| :--- | :--- |
| Host | `localhost` |
| Puerto | `5432` |
| Base de datos | `secu_db` |
| Esquema | `PROYECTO` |
| Usuario | `PROYECTO` |
| Contraseña | `Proyecto2026!` |
| URL JDBC | `jdbc:postgresql://localhost:5432/secu_db?currentSchema=%22PROYECTO%22` |

---

## Ejecución

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="utec.secu.ui.Main"
```

También puede ejecutarse la clase `utec.secu.ui.Main` directamente desde el IDE.

### Usuarios para probar el sistema

Todos los usuarios de prueba tienen la contraseña `Proyecto2026!`.

| Correo | Rol | Estado | Para probar |
| :--- | :--- | :--- | :--- |
| `admin@secu.edu.uy` | Administrador | Activo | Gestión de usuarios y de postulaciones |
| `eval1@utec.edu.uy` | Evaluador externo | Activo | Menú restringido por rol |
| `eval4@utec.edu.uy` | Evaluador externo | Inactivo | Ingreso rechazado por estado |
| `carla.diaz@utec.edu.uy` | Evaluador externo | Inactivo | Reactivación de un usuario |

Los datos de prueba incluyen además 14 postulaciones repartidas en cinco estados distintos, dos convocatorias, tutores UTEC, documentos adjuntos y evaluaciones en distintos estados de avance.

---

## Supuestos documentados

Los casos de uso dejan algunos puntos sin definir. El equipo adoptó los siguientes criterios:

| Tema | Supuesto adoptado |
| :--- | :--- |
| Nacionalidades | Lista cerrada de cinco opciones: Uruguaya, Argentina, Brasileña, Chilena y Paraguaya. |
| Domicilio | Calle de 2 a 40 caracteres y número de hasta 8 caracteres; ambos opcionales. |
| Teléfono | Opcional, solo dígitos, con prefijo internacional opcional, de 6 a 20 dígitos. |
| Contraseña | Mínimo 6 caracteres. Las temporales son alfanuméricas de 8 caracteres y deben cambiarse al ingresar. |
| Envío de correo | Simulado en un archivo de texto, según se describe más arriba. |
| Datos modificables de una postulación | Departamento académico, sede, nombre del proyecto, línea de investigación, grupo de investigación, cantidad de meses y tutor principal. Los datos del postulante y de la convocatoria no se modifican desde CU07. |
| Grupo de investigación | Se ingresa como texto libre de hasta 100 caracteres, en lugar de la lista cerrada que sugiere CU05. |
| Tutor principal | Se asigna seleccionando un tutor UTEC ya registrado, identificado por su correo, para preservar la integridad referencial. |
| Estados En evaluación y Evaluada | No se asignan manualmente: corresponden al avance de las evaluaciones de CU09. |
| Pesos de la rúbrica (CU09) | 20, 15, 30, 10, 15 y 10 por ciento para las seis secciones, sumando 100. |
| Escala de puntajes (CU09) | Números enteros del 1 al 5. |

---

## Control de versiones

Repositorio GitLab con flujo de ramas:

- `main` — versión estable.
- `develop` — rama de integración.
- `feature/*` — una rama por funcionalidad, integrada a `develop` mediante Merge Request. Por ejemplo, `feature/cu07-postulaciones` y `feature/cambio-contrasenia-cu01`.
