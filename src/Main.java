import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Aplicación por consola del sistema SECU.
 * Reemplaza a las ventanas de Swing: hace exactamente lo mismo,
 * pero mostrando texto y leyendo lo que escribe el usuario con Scanner.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public static void main(String[] args) {
        System.out.println("==============================");
        System.out.println("   SECU - Sistema de gestión   ");
        System.out.println("==============================");

        boolean seguirCorriendo = true;
        while (seguirCorriendo) {
            Usuario usuario = login();
            if (usuario != null) {
                // Si entró con una contraseña temporal, primero hay que cambiarla
                if (usuario.isRequiereCambioClave()) {
                    System.out.println("\nIngresaste con una contraseña temporal.");
                    System.out.println("Debés definir una contraseña nueva para continuar.");
                    forzarCambioClave(usuario);
                    usuario.setRequiereCambioClave(false);
                }
                menuPrincipal(usuario);
            }
            System.out.print("\n¿Volver a la pantalla de inicio de sesión? (s/n): ");
            seguirCorriendo = sc.nextLine().trim().equalsIgnoreCase("s");
        }

        System.out.println("\nHasta luego.");
    }

    // ---------------------------------------------------------------
    // LOGIN
    // ---------------------------------------------------------------

    private static Usuario login() {
        System.out.println("\n--- Iniciar sesión ---");
        System.out.println("1. Ingresar");
        System.out.println("2. Olvidé mi contraseña");
        System.out.print("Elegí una opción: ");
        String opcion = sc.nextLine().trim();

        if (opcion.equals("2")) {
            recuperarContrasenia();
            return null;
        }

        System.out.print("Correo: ");
        String correo = sc.nextLine().trim();
        System.out.print("Contraseña: ");
        String contrasenia = sc.nextLine();

        if (correo.isEmpty() || contrasenia.isEmpty()) {
            System.out.println("El correo y la contraseña son obligatorios.");
            return null;
        }

        try {
            Usuario usuario = usuarioDAO.autenticar(correo, contrasenia);
            if (usuario == null) {
                System.out.println("Credenciales inválidas o usuario inactivo.");
            }
            return usuario;
        } catch (SQLException ex) {
            System.out.println("No se pudo conectar con la base de datos. ¿Está Docker corriendo?");
            return null;
        }
    }

    // ---------------------------------------------------------------
    // RECUPERAR CONTRASEÑA ("Olvidé mi contraseña")
    // ---------------------------------------------------------------

    /**
     * Simula el flujo de "Olvidé mi contraseña": genera una nueva contraseña
     * temporal, la guarda con hash y marca que el usuario debe cambiarla en
     * su próximo ingreso (reutiliza el mismo mecanismo que "crear usuario").
     * La "envía" al correo registrado (simulado, se muestra en pantalla).
     */
    private static void recuperarContrasenia() {
        System.out.println("\n--- Recuperar contraseña ---");
        System.out.print("Correo electrónico: ");
        String correo = sc.nextLine().trim();

        try {
            Usuario usuario = usuarioDAO.buscarPorCorreoActivo(correo);

            // Mensaje genérico siempre, exista o no el correo, para no revelar
            // si un correo está registrado en el sistema.
            System.out.println("\nSi el correo corresponde a un usuario activo, se generó "
                    + "una nueva contraseña temporal y se envió al correo registrado.");

            if (usuario == null) {
                return;
            }

            String contraseniaTemporal = usuarioDAO.restablecerContrasenia(usuario.getCi());

            System.out.println("(Simulación de correo enviado a " + correo + ")");
            System.out.println("Tu nueva contraseña temporal es: " + contraseniaTemporal);
            System.out.println("Vas a tener que definir una contraseña nueva al iniciar sesión.");

        } catch (SQLException ex) {
            System.out.println("No se pudo procesar la solicitud: " + ex.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // CAMBIO DE CONTRASEÑA (obligatorio en el primer ingreso)
    // ---------------------------------------------------------------

    private static void forzarCambioClave(Usuario usuario) {
        while (true) {
            System.out.print("Nueva contraseña (mínimo 6 caracteres): ");
            String nueva = sc.nextLine();
            System.out.print("Confirmar contraseña: ");
            String confirmacion = sc.nextLine();

            if (nueva.length() < 6) {
                System.out.println("La contraseña debe tener al menos 6 caracteres.");
                continue;
            }
            if (!nueva.equals(confirmacion)) {
                System.out.println("Las contraseñas no coinciden.");
                continue;
            }

            try {
                usuarioDAO.cambiarContrasenia(usuario.getCi(), nueva);
                System.out.println("¡Contraseña actualizada con éxito!");
                return;
            } catch (SQLException ex) {
                System.out.println("Error al actualizar la contraseña: " + ex.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------
    // MENÚ PRINCIPAL (cambia según el rol)
    // ---------------------------------------------------------------

    private static void menuPrincipal(Usuario usuario) {
        boolean sesionActiva = true;
        while (sesionActiva) {
            System.out.println("\n--- Menú principal ---");
            System.out.println("Bienvenido/a, " + usuario.getNombre() + " " + usuario.getApellido()
                    + " (" + usuario.getRol() + ")");

            if (usuario.getRol().equals("Administrador")) {
                System.out.println("1. Gestión de usuarios");
                System.out.println("2. Gestión de postulaciones (próximamente)");
                System.out.println("3. Asignar evaluadores (próximamente)");
                System.out.println("4. Cambiar mi contraseña");
                System.out.println("5. Cerrar sesión");
                System.out.print("Elegí una opción: ");

                switch (sc.nextLine().trim()) {
                    case "1": gestionUsuarios(); break;
                    case "2": System.out.println("Módulo en desarrollo."); break;
                    case "3": System.out.println("Módulo en desarrollo."); break;
                    case "4": cambiarMiContrasenia(usuario); break;
                    case "5": sesionActiva = false; break;
                    default: System.out.println("Opción inválida.");
                }
            } else {
                System.out.println("1. Mis evaluaciones (próximamente)");
                System.out.println("2. Cambiar mi contraseña");
                System.out.println("3. Cerrar sesión");
                System.out.print("Elegí una opción: ");

                switch (sc.nextLine().trim()) {
                    case "1": System.out.println("Módulo en desarrollo."); break;
                    case "2": cambiarMiContrasenia(usuario); break;
                    case "3": sesionActiva = false; break;
                    default: System.out.println("Opción inválida.");
                }
            }
        }
    }

    // ---------------------------------------------------------------
    // GESTIÓN DE USUARIOS (CU03)
    // ---------------------------------------------------------------

    private static void gestionUsuarios() {
        boolean enSubmenu = true;
        while (enSubmenu) {
            System.out.println("\n--- Gestión de usuarios ---");
            System.out.println("1. Listar usuarios");
            System.out.println("2. Crear usuario");
            System.out.println("3. Modificar usuario");
            System.out.println("4. Restablecer contraseña de un usuario");
            System.out.println("5. Dar de baja usuario");
            System.out.println("6. Volver");
            System.out.print("Elegí una opción: ");

            switch (sc.nextLine().trim()) {
                case "1": listarUsuarios(); break;
                case "2": crearUsuario(); break;
                case "3": modificarUsuario(); break;
                case "4": restablecerContraseniaUsuario(); break;
                case "5": darDeBaja(); break;
                case "6": enSubmenu = false; break;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    private static void listarUsuarios() {
        try {
            List<Usuario> usuarios = usuarioDAO.listarTodos();

            if (usuarios.isEmpty()) {
                System.out.println("No hay usuarios registrados.");
                return;
            }

            System.out.println("\nCI           Nombre               Correo                    Rol                Estado");
            System.out.println("----------------------------------------------------------------------------------------");
            for (Usuario u : usuarios) {
                System.out.printf("%-12s %-20s %-25s %-18s %s%n",
                        u.getCi(),
                        u.getNombre() + " " + u.getApellido(),
                        u.getCorreo(),
                        u.getRol(),
                        u.getEstado());
            }
        } catch (SQLException ex) {
            System.out.println("No se pudo cargar la lista de usuarios. ¿Está Docker corriendo?");
        }
    }

    private static void crearUsuario() {
        System.out.println("\n--- Nuevo usuario ---");
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Apellido: ");
        String apellido = sc.nextLine().trim();
        System.out.print("Cédula: ");
        String ci = sc.nextLine().trim();
        System.out.print("Correo: ");
        String correo = sc.nextLine().trim();
        System.out.print("Teléfono (opcional): ");
        String telefono = sc.nextLine().trim();
        System.out.print("Nacionalidad: ");
        String nacionalidad = sc.nextLine().trim();
        System.out.print("Calle: ");
        String calle = sc.nextLine().trim();
        System.out.print("Número: ");
        String numDomicilio = sc.nextLine().trim();

        System.out.println("Rol: 1) Administrador   2) Evaluador externo");
        System.out.print("Elegí una opción: ");
        String opcionRol = sc.nextLine().trim();
        String rol = opcionRol.equals("2") ? "Evaluador externo" : "Administrador";

        if (nombre.isEmpty() || apellido.isEmpty() || ci.isEmpty() || correo.isEmpty()) {
            System.out.println("Nombre, apellido, cédula y correo son obligatorios.");
            return;
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            System.out.println("El correo electrónico no es válido.");
            return;
        }

        try {
            String contraseniaTemporal = usuarioDAO.crear(ci, correo, nombre, apellido,
                    nacionalidad, calle, numDomicilio, telefono, rol);

            System.out.println("\nUsuario creado correctamente.");
            System.out.println("Contraseña temporal (simula el correo enviado): " + contraseniaTemporal);

        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                System.out.println("Ya existe un usuario con ese correo o cédula.");
            } else {
                System.out.println("No se pudo crear el usuario: " + ex.getMessage());
            }
        }
    }

    private static void modificarUsuario() {
        listarUsuarios();
        System.out.print("\nCédula del usuario a modificar: ");
        String ci = sc.nextLine().trim();

        try {
            Usuario actual = usuarioDAO.buscarPorCi(ci);
            if (actual == null) {
                System.out.println("No se encontró un usuario con esa cédula.");
                return;
            }

            System.out.println("\nDatos actuales: " + actual.getNombre() + " " + actual.getApellido()
                    + " | " + actual.getCorreo() + " | Rol: " + actual.getRol());
            System.out.println("Dejá vacío (Enter) en cualquier campo para mantener el valor actual.");
            System.out.println("El nombre y el apellido solo pueden tener letras, espacios, apóstrofes o guiones.");

            System.out.print("Nuevo nombre [" + actual.getNombre() + "]: ");
            String nombre = sc.nextLine().trim();
            if (nombre.isEmpty()) nombre = actual.getNombre();

            System.out.print("Nuevo apellido [" + actual.getApellido() + "]: ");
            String apellido = sc.nextLine().trim();
            if (apellido.isEmpty()) apellido = actual.getApellido();

            System.out.print("Nuevo correo [" + actual.getCorreo() + "]: ");
            String correo = sc.nextLine().trim();
            if (correo.isEmpty()) correo = actual.getCorreo();

            System.out.print("Nacionalidad [" + actual.getNacionalidad() + "]: ");
            String nacionalidad = sc.nextLine().trim();
            if (nacionalidad.isEmpty()) nacionalidad = actual.getNacionalidad();

            System.out.print("Calle [" + actual.getCalle() + "]: ");
            String calle = sc.nextLine().trim();
            if (calle.isEmpty()) calle = actual.getCalle();

            System.out.print("Número [" + actual.getNumDomicilio() + "]: ");
            String numDomicilio = sc.nextLine().trim();
            if (numDomicilio.isEmpty()) numDomicilio = actual.getNumDomicilio();

            System.out.print("Teléfono [" + actual.getTelefono() + "]: ");
            String telefono = sc.nextLine().trim();

            System.out.println("Nuevo rol [" + actual.getRol() + "]: 1) Administrador   2) Evaluador externo");
            System.out.print("Elegí una opción (Enter para no cambiar): ");
            String opcionRol = sc.nextLine().trim();
            String rol;
            if (opcionRol.equals("1")) rol = "Administrador";
            else if (opcionRol.equals("2")) rol = "Evaluador externo";
            else rol = actual.getRol();

            if (!correo.contains("@") || !correo.contains(".")) {
                System.out.println("El correo electrónico no es válido.");
                return;
            }

            boolean exito = usuarioDAO.modificar(ci, correo, nombre, apellido,
                    nacionalidad, calle, numDomicilio, telefono, rol);

            System.out.println(exito ? "Usuario modificado correctamente."
                    : "No se pudo modificar el usuario.");

        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                System.out.println("Ya existe otro usuario con ese correo.");
            } else {
                System.out.println("Error al modificar el usuario: " + ex.getMessage());
            }
        }
    }

    /**
     * El Administrador solicita restablecer la contraseña de un usuario activo
     * (distinto de "Olvidé mi contraseña", que lo hace el propio usuario).
     * Reutiliza el mismo método del DAO que usa esa otra funcionalidad.
     */
    private static void restablecerContraseniaUsuario() {
        listarUsuarios();
        System.out.print("\nCédula del usuario al que restablecer la contraseña: ");
        String ci = sc.nextLine().trim();

        try {
            Usuario usuario = usuarioDAO.buscarPorCi(ci);
            if (usuario == null) {
                System.out.println("No se encontró un usuario con esa cédula.");
                return;
            }
            // Solo se generan o restablecen credenciales para usuarios activos (CU03)
            if (!usuario.getEstado().equals("Activo")) {
                System.out.println("Solo se puede restablecer la contraseña de un usuario activo.");
                return;
            }

            String contraseniaTemporal = usuarioDAO.restablecerContrasenia(ci);

            System.out.println("Contraseña restablecida correctamente.");
            System.out.println("(Simulación de correo enviado a " + usuario.getCorreo() + ")");
            System.out.println("Nueva contraseña temporal: " + contraseniaTemporal);

        } catch (SQLException ex) {
            System.out.println("No se pudo restablecer la contraseña: " + ex.getMessage());
        }
    }

    private static void darDeBaja() {
        listarUsuarios();
        System.out.print("\nCédula del usuario a dar de baja: ");
        String ci = sc.nextLine().trim();

        System.out.print("¿Confirmás la baja del usuario con CI " + ci + "? (s/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("s")) {
            System.out.println("Operación cancelada.");
            return;
        }

        try {
            boolean exito = usuarioDAO.inactivar(ci);
            if (exito) {
                System.out.println("Usuario dado de baja correctamente.");
            } else {
                System.out.println("No se encontró un usuario con esa cédula.");
            }
        } catch (SQLException ex) {
            System.out.println("No se pudo dar de baja al usuario: " + ex.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // CAMBIO DE CONTRASEÑA CON SESIÓN INICIADA (CU01)
    // ---------------------------------------------------------------

    private static void cambiarMiContrasenia(Usuario usuario) {
        System.out.println("\n--- Cambiar mi contraseña ---");
        System.out.print("Contraseña actual: ");
        String actual = sc.nextLine();

        try {
            // Reutilizamos autenticar() para verificar que la contraseña actual es correcta
            Usuario verificacion = usuarioDAO.autenticar(usuario.getCorreo(), actual);
            if (verificacion == null) {
                System.out.println("La contraseña actual no es correcta.");
                return;
            }
        } catch (SQLException ex) {
            System.out.println("No se pudo verificar la contraseña actual: " + ex.getMessage());
            return;
        }

        System.out.print("Nueva contraseña (mínimo 6 caracteres): ");
        String nueva = sc.nextLine();
        System.out.print("Confirmar contraseña: ");
        String confirmacion = sc.nextLine();

        if (nueva.length() < 6) {
            System.out.println("La contraseña debe tener al menos 6 caracteres.");
            return;
        }
        if (!nueva.equals(confirmacion)) {
            System.out.println("Las contraseñas no coinciden.");
            return;
        }

        try {
            usuarioDAO.cambiarContrasenia(usuario.getCi(), nueva);
            System.out.println("¡Contraseña actualizada con éxito!");
        } catch (SQLException ex) {
            System.out.println("Error al actualizar la contraseña: " + ex.getMessage());
        }
    }
}