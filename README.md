# SECU — Sistema de Evaluación de Convocatorias UTEC
**Licenciatura en Tecnologías de la Información — UTEC (Generación 2026)**  
**Proyecto de Desarrollo — Grupo 10: ANGLO Deploy**  
**Versión:** 2.0 (Etapa 2 — Primer Entregable Funcional de Programación)

---

## 1. Descripción del Proyecto
**SECU** es una plataforma de software orientada a la gestión, evaluación, auditoría y seguimiento transparente de convocatorias de becas académicas en la Universidad Tecnológica (UTEC).

La solución reemplaza circuitos manuales y dispersos mediante una arquitectura orientada a objetos modular, robusta y desacoplada en capas (`ui`, `servicio`, `seguridad`, `dao`, `factory`, `conexion`, `modelo` y `excepciones`), integrando persistencia transaccional sobre **PostgreSQL 16** normalizada en **Tercera Forma Normal (3FN)**.

---

## 2. Módulos Desarrollados en la Etapa 2 (Nivel Esperado: 3 Módulos Funcionales)

El sistema cuenta con **3 módulos asignados completamente desarrollados, funcionales e integrados entre sí**, superando el mínimo requerido y alcanzando el nivel esperado para la Etapa 2:

* **CU01 — Autenticación y Control de Acceso:**
   * Inicio de sesión interactivo por consola mediante correo institucional y contraseña.
   * Verificación de credenciales protegidas con hash/cifrado y validación de estado activo del usuario.
   * Bloqueo preventivo de seguridad tras registrar 3 intentos fallidos consecutivos de ingreso.
   * Detección automática del flag `req_cam_clave = TRUE` y redirección obligatoria al submenú de cambio de contraseña en el primer ingreso.
   * Cierre de sesión seguro y autorización dinámica de opciones de menú principal según el rol (`Administrador` vs. `Evaluador externo`).

* **CU03 — Gestión de Usuarios y Roles:**
   * Alta de usuarios (`Administrador` o `Evaluador externo`) con generación automática de contraseña temporal aleatoria de 8 caracteres.
   * Envío desacoplado de credenciales temporales a la bandeja simulada (`correos_simulados/bandeja_salida.txt`), sin exponer jamás contraseñas en consola ni en logs.
   * Validación integral de negocio: formato y longitud de nombres/apellidos (2 a 50 caracteres), algoritmo de validación de dígito verificador de cédula de identidad uruguaya, formato de correo, unicidad estricta de CI y correo institucional en base de datos.
   * **Flujo interactivo de confirmación tras error:** Ante excepciones de validación, el sistema consulta `¿Desea intentar nuevamente? (s/n):` permitiendo cancelar limpiamente la operación mediante `OperacionNoPermitidaException` y evitando bucles indefinidos en consola (resolución de Mantis #0044247 y #0044248).
   * Listado tabular formateado de usuarios registrados en el sistema.
   * Inactivación lógica (baja) y restablecimiento de contraseña temporal para usuarios activos.

* **CU07 — Consulta y Gestión de Postulaciones:**
   * Listado general y filtrado avanzado de postulaciones por convocatoria, rango de fechas (con validación de coherencia temporal) o postulante.
   * Consulta del detalle completo de una postulación: datos personales y académicos, tutores UTEC asignados, documentos adjuntos cargados y evaluadores externos vinculados.
   * Transición controlada de estados (`Registrada`, `En revisión`, `No elegible`, `En evaluación`, `Evaluada`, `Aprobada`, `Rechazada`, `Cancelada`), aplicando control de concurrencia optimista para evitar sobrescrituras si el estado cambió en otra sesión.
   * Modificación administrativa de datos operativos (departamento académico y sede regional) para postulaciones en estados válidos (`Registrada` o `En revisión`).

---

## 3. Patrones de Diseño Implementados

En estricto cumplimiento con la pauta docente, todos los patrones participan en funcionalidades reales del sistema y no como meros ejemplos aislados:

| Patrón | Tipo | Clases Participantes | Ubicación / Paquete | Problema que Resuelve en SECU |
| :--- | :--- | :--- | :--- | :--- |
| **Singleton** | Creacional | `ConexionBD` | `utec.secu.conexion` | Garantiza una única instancia y un único canal de conexión compartido a PostgreSQL para toda la sesión del programa, evitando la sobrecarga de abrir y cerrar conexiones físicas por cada consulta SQL. |
| **Factory Method** | Creacional | `PerfilUsuarioFactory`, `PerfilUsuarioDAO` (Interfaz), `AdministradorDAO`, `EvaluadorExternoDAO` | `utec.secu.factory` y `utec.secu.dao` | Desacopla la creación de los registros de perfil especializado (`administradores` o `eval_externos`) según el rol asignado al usuario durante el alta o modificación, sin acoplar `UsuarioDAO` a las implementaciones concretas de cada perfil. |
| **Proxy** | Estructural | `ProxyBase` (Abstracta), `SeguridadProxy`, `PostulacionProxy` | `utec.secu.seguridad` | Actúa como barrera intermedia de seguridad frente a los DAOs (`UsuarioDAO` y `PostulacionDAO`). Verifica sesión activa y privilegios de rol (`Administrador`) antes de delegar la operación. Si no se cumplen los permisos, lanza `AccesoDenegadoException` y la petición nunca llega a la base de datos. |
| **Facade (Fachada)** | Estructural *(Adicional)* | `UsuarioService`, `PostulacionService` | `utec.secu.servicio` | Proporciona una interfaz unificada y de alto nivel a la capa de interfaz de consola (`ui`), coordinando validaciones de negocio, seguridad (Proxies), persistencia (DAOs) y servicios auxiliares (Correo). |
| **DAO (Data Access Object)** | Arquitectura | `UsuarioDAO`, `PostulacionDAO`, `AdministradorDAO`, `EvaluadorExternoDAO` | `utec.secu.dao` | Encapsula y centraliza todas las sentencias SQL parametrizadas (`PreparedStatement`), aislando la persistencia relacional de la lógica de negocio y presentación. |

---

## 4. Seguridad y Cifrado de Contraseñas (Ámbito Académico)

En cumplimiento de las especificaciones de la cátedra de Programación (2026):

* **Clase responsable:** `utec.secu.seguridad.ServicioCifrado` (clase final con constructor privado, desacoplada de la UI y de los DAOs).
* **Algoritmo propio y reversible:** Implementa una función posicional dinámica sobre cada carácter del texto plano (`código + (índice + 1)`), permitiendo que el método `descifrar(textoCifrado)` recupere el valor original mediante la transformación inversa.
* **Aclaración sobre ámbito académico:** Este mecanismo se implementa **únicamente con fines académicos** para ejercitar y evaluar el desarrollo de algoritmos en Java sin librerías externas que resuelvan completamente el proceso. En un entorno de producción real, este esquema se reemplaza por funciones de derivación criptográficamente seguras como BCrypt o Argon2 con salt aleatorio.
* **Persistencia segura:** PostgreSQL almacena exclusivamente el valor cifrado en la columna `contrasenia` de la tabla `PROYECTO.usuarios`. En ningún caso se persiste texto plano.
* **Manejo en consola y correos simulados:** Las contraseñas temporales generadas se escriben en el archivo local `correos_simulados/bandeja_salida.txt` a través de `ServicioCorreo`. La carpeta `correos_simulados/` se encuentra excluida en `.gitignore` para no versionar credenciales temporales.

---

## 5. Estructura de Paquetes del Proyecto (26 Clases)

```
src/main/java/utec/secu/
├── conexion/
│   └── ConexionBD.java                         # Singleton: Conexión JDBC compartida a PostgreSQL
├── dao/
│   ├── AdministradorDAO.java                   # DAO específico para perfil Administrador
│   ├── EvaluadorExternoDAO.java                # DAO específico para perfil Evaluador Externo
│   ├── PerfilUsuarioDAO.java                   # Interfaz base para DAOs de perfiles
│   ├── PostulacionDAO.java                     # DAO transaccional para postulaciones y consultas
│   └── UsuarioDAO.java                         # DAO de usuarios, autenticación y credenciales
├── excepciones/
│   ├── AccesoDenegadoException.java            # Control de acceso y sesiones (lanzada por Proxies)
│   ├── DatoInvalidoException.java              # Validación de entradas y reglas de negocio
│   └── OperacionNoPermitidaException.java      # Transiciones inválidas o cancelaciones de flujo
├── factory/
│   └── PerfilUsuarioFactory.java               # Factory Method para instanciar DAOs de perfiles
├── modelo/
│   ├── EstadoPostulacion.java                  # Enum con estados y transiciones permitidas (CU07)
│   ├── Postulacion.java                        # Entidad del dominio de postulación
│   └── Usuario.java                            # Entidad del dominio de usuario
├── seguridad/
│   ├── PostulacionProxy.java                   # Proxy de autorización para PostulacionDAO
│   ├── ProxyBase.java                          # Clase abstracta con reglas comunes de sesión y rol
│   ├── SeguridadProxy.java                     # Proxy de autenticación y autorización para UsuarioDAO
│   └── ServicioCifrado.java                    # Cifrado algorítmico propio y reversible (académico)
├── servicio/
│   ├── PostulacionService.java                 # Facade de negocio para CU07 (fechas, estados, filtros)
│   ├── ServicioCorreo.java                     # Simulador de correo electrónico a archivo local
│   └── UsuarioService.java                     # Facade de negocio para CU01 y CU03 (validaciones, altas)
└── ui/
    ├── Main.java                               # Punto de entrada de la aplicación y ciclo general
    ├── MenuBase.java                           # Clase abstracta base para menús de consola
    ├── MenuInicio.java                         # Submenú de inicio de sesión y recuperación
    ├── MenuPostulaciones.java                  # Submenú interactivo para CU07 (postulaciones)
    ├── MenuPrincipal.java                      # Menú principal con opciones según rol autenticado
    └── MenuUsuarios.java                       # Submenú interactivo para CU03 (gestión de usuarios)
```

---

## 6. Requisitos y Configuración del Entorno

### Prerrequisitos
* **Java JDK:** Versión 17 o 21 instalada y configurada en el `PATH`.
* **Apache Maven:** Versión 3.8 o superior.
* **Docker & Docker Desktop:** Para levantar el contenedor de base de datos oficial.

---

### Configuración de la Base de Datos (PostgreSQL 16)

#### Opción 1: Docker Compose (Recomendado)
Desde la raíz del proyecto, ejecutar en la terminal:
```bash
docker compose up -d
```

**Parámetros de conexión preconfigurados:**
* **Host:** `localhost`
* **Puerto:** `5432`
* **Base de datos:** `secu_db`
* **Esquema de trabajo:** `PROYECTO`
* **Usuario:** `PROYECTO`
* **Contraseña:** `Proyecto2026!`
* **URL JDBC:** `jdbc:postgresql://localhost:5432/secu_db?currentSchema="PROYECTO"`

#### Opción 2: Carga Manual del Script SQL
Si se utiliza una instancia local de PostgreSQL sin Docker, ejecutar en DBeaver / pgAdmin sobre la base `secu_db`:
1. `sql/01-init-secu-consolidado.sql` (Crea el esquema `PROYECTO`, las 24 tablas en 3FN, restricciones y semillas iniciales).

---

## 7. Instrucciones de Compilación y Ejecución

### Desde la Terminal con Maven
1. **Compilar el proyecto:**
   ```bash
   mvn clean compile
   ```
2. **Ejecutar la aplicación de consola:**
   ```bash
   mvn exec:java -Dexec.mainClass="utec.secu.ui.Main"
   ```

### Desde el IDE (IntelliJ IDEA)
1. Abrir la carpeta raíz del proyecto en IntelliJ IDEA.
2. Aguardar a que Maven sincronice las dependencias del `pom.xml`.
3. Navegar a `src/main/java/utec/secu/ui/Main.java`.
4. Hacer clic derecho sobre la clase y seleccionar **Run 'Main.main()'**.

---

## 8. Credenciales Iniciales de Prueba

Para iniciar sesión y verificar los 3 módulos implementados, utilizar las siguientes cuentas provistas por los scripts de inicialización:

| Rol | Correo Electrónico | Contraseña Inicial | Comportamiento en Consola |
| :--- | :--- | :--- | :--- |
| **Administrador** | `admin@secu.edu.uy` | `Proyecto2026!` | Acceso completo a CU03 (Usuarios) y CU07 (Postulaciones). Ingreso directo sin cambio forzado (`req_cam_clave = FALSE`). |
| **Evaluador Externo** | *Usuario asignado en semillas* | *(Contraseña temporal)* | Acceso restringido al menú de evaluador. |

---

## 9. Flujo de Trabajo en Git

* **`main`:** Rama principal de versiones estables y entregas aprobadas.
* **`develop`:** Rama de integración continua del equipo.
* **Ramas de funcionalidad (`feature/*` o `refactor/*`):** Desarrollo aislado de módulos y ajustes (ej. `feature/estructura-etapa2`), integradas a `develop` mediante Merge Requests revisados por el equipo.
