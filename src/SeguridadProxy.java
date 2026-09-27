// comento mienteas no haya organización de carpetas
// package utec.secu.seguridad;

import java.sql.SQLException;
import java.util.List;

// Imports de clases propias comentados mientras no haya organización de carpetas
// import utec.secu.dao.UsuarioDAO;
// import utec.secu.excepciones.AccesoDenegadoException;
// import utec.secu.modelo.Usuario;

/**
 * Patrón PROXY
 * Intercepta las llamadas dirigidas a la capa de acceso a datos (UsuarioDAO).
 * Centraliza la verificación de sesión activa, el estado del usuario y el control de
 * acceso basado en roles antes de delegar la ejecución real a PostgreSQL.
 *
 * @author Grupo 10 - ANGLO Deploy
 * @version 2.0
 */
public class SeguridadProxy {

    private final UsuarioDAO usuarioDAO;

    public SeguridadProxy() {
        this.usuarioDAO = new UsuarioDAO();
    }

    // =========================================================================
    // 1. AUTENTICACIÓN Y SESIÓN
    // =========================================================================

    public Usuario autenticar(String correo, String contrasenia) throws SQLException {
        if (correo == null || correo.isBlank() || contrasenia == null || contrasenia.isBlank()) {
            throw new IllegalArgumentException("El correo y la contraseña son campos obligatorios.");
        }
        return usuarioDAO.autenticar(correo, contrasenia);
    }

    public Usuario buscarPorCorreoActivo(String correo) throws SQLException {
        if (correo == null || correo.isBlank()) {
            return null;
        }
        return usuarioDAO.buscarPorCorreoActivo(correo);
    }

    public boolean cambiarContrasenia(Usuario usuarioSesion, String ciTarget, String nuevaContrasenia) throws SQLException {
        validarSesionActiva(usuarioSesion);
        if (!usuarioSesion.getCi().equals(ciTarget) && !esAdmin(usuarioSesion)) {
            throw new AccesoDenegadoException("Acceso denegado: No tiene permisos para modificar credenciales ajenas.");
        }
        return usuarioDAO.cambiarContrasenia(ciTarget, nuevaContrasenia);
    }

    // =========================================================================
    // 2. GESTIÓN DE USUARIOS (CU03)
    // =========================================================================

    public String crearUsuario(Usuario usuarioSesion, String ci, String correo, String nombre,
                               String apellido, String nacionalidad, String calle,
                               String numDomicilio, String telefono, String rol) throws SQLException {
        validarPermisoAdmin(usuarioSesion, "crear usuarios");
        return usuarioDAO.crear(ci, correo, nombre, apellido, nacionalidad, calle, numDomicilio, telefono, rol);
    }

    public boolean modificarUsuario(Usuario usuarioSesion, String ci, String correo, String nombre,
                                    String apellido, String nacionalidad, String calle,
                                    String numDomicilio, String telefono, String rolNuevo) throws SQLException {
        validarPermisoAdmin(usuarioSesion, "modificar usuarios");
        return usuarioDAO.modificar(ci, correo, nombre, apellido, nacionalidad, calle, numDomicilio, telefono, rolNuevo);
    }

    public boolean dardeBajaUsuario(Usuario usuarioSesion, String ci) throws SQLException {
        validarPermisoAdmin(usuarioSesion, "dar de baja usuarios");
        return usuarioDAO.inactivar(ci);
    }

    public String restablecerContrasenia(Usuario usuarioSesion, String ci) throws SQLException {
        validarPermisoAdmin(usuarioSesion, "restablecer contraseñas de usuarios");
        return usuarioDAO.restablecerContrasenia(ci);
    }

    public List<Usuario> listarTodosLosUsuarios(Usuario usuarioSesion) throws SQLException {
        validarPermisoAdmin(usuarioSesion, "consultar el listado completo de usuarios");
        return usuarioDAO.listarTodos();
    }

    public Usuario buscarPorCi(Usuario usuarioSesion, String ci) throws SQLException {
        validarPermisoAdmin(usuarioSesion, "buscar usuarios por cédula");
        return usuarioDAO.buscarPorCi(ci);
    }

    // =========================================================================
    // VALIDACIONES INTERNAS
    // =========================================================================

    private void validarSesionActiva(Usuario usuario) {
        if (usuario == null) {
            throw new AccesoDenegadoException("Acceso denegado: Debe iniciar sesión previamente.");
        }
        if (!"Activo".equalsIgnoreCase(usuario.getEstado())) {
            throw new AccesoDenegadoException("Acceso denegado: El usuario de sesión no se encuentra activo.");
        }
    }

    private void validarPermisoAdmin(Usuario usuario, String operacion) {
        validarSesionActiva(usuario);
        if (!esAdmin(usuario)) {
            throw new AccesoDenegadoException("Acceso denegado: Se requieren permisos de Administrador para " + operacion + ".");
        }
    }

    private boolean esAdmin(Usuario usuario) {
        return usuario != null && "Administrador".equalsIgnoreCase(usuario.getRol());
    }
}