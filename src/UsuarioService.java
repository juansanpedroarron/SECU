// comento mientas no haya organización de carpetas
// package utec.secu.servicio;

import java.sql.SQLException;
import java.util.List;

// Imports de clases propias comentados mientras no haya organización de carpetas
// import utec.secu.excepciones.AccesoDenegadoException;
// import utec.secu.modelo.Usuario;
// import utec.secu.seguridad.SeguridadProxy;

/**
 * Patrón FACADE (Fachada)
 * Proporciona una interfaz unificada y simplificada para la capa de presentación (consola),
 * ocultando la  coordinación entre el control de seguridad ({@link SeguridadProxy})
 * y la persistencia en Postgre.
 * <p>
 * Centraliza las reglas de negocio de la gestión de usuarios del sistema SECU.
 * </p>

 * @author Grupo 10 - ANGLO Deploy
 * @version 1.0
 */
public class UsuarioService {

    /** Fachada de seguridad que valida sesiones y roles antes de invocar la persistencia. */
    private final SeguridadProxy seguridadProxy;

    /**
     * Constructor por defecto. Inicializa referencia a la capa de seguridad.
     */
    public UsuarioService() {
        this.seguridadProxy = new SeguridadProxy();
    }

    // =========================================================================
    // 1. AUTENTICACIÓN Y SESIÓN
    // =========================================================================

    /**
     * Autentica a un usuario en el sistema verificando sus credenciales.
     *
     * @param correo      Correo electrónico del usuario.
     * @param contrasenia Contraseña ingresada en texto plano.
     * @return Objeto {@link Usuario} autenticado y activo; o {@code null} si las credenciales son inválidas.
     * @throws SQLException Si ocurre un error de comunicación con la base de datos.
     */
    public Usuario autenticar(String correo, String contrasenia) throws SQLException {
        return seguridadProxy.autenticar(correo, contrasenia);
    }

    /**
     * Localiza un usuario activo por su correo electrónico para iniciar el proceso de recuperación.
     *
     * @param correo Correo electrónico a buscar.
     * @return Objeto {@link Usuario} si existe y está activo; {@code null} en caso contrario.
     * @throws SQLException Si ocurre un error en la consulta SQL.
     */
    public Usuario buscarPorCorreoActivo(String correo) throws SQLException {
        return seguridadProxy.buscarPorCorreoActivo(correo);
    }

    /**
     * Realiza el cambio de contraseña de un usuario validando autorizaciones.
     *
     * @param usuarioSesion    Usuario autenticado que solicita el cambio.
     * @param ciTarget         Cédula de identidad del usuario objetivo.
     * @param nuevaContrasenia Nueva contraseña a registrar.
     * @return {@code true} si se actualizó correctamente; {@code false} en caso contrario.
     * @throws SQLException            Si ocurre un error al actualizar la base de datos.
     * @throws AccesoDenegadoException Si el usuario en sesión no posee permisos suficientes.
     */
    public boolean cambiarContrasenia(Usuario usuarioSesion, String ciTarget, String nuevaContrasenia) throws SQLException {
        return seguridadProxy.cambiarContrasenia(usuarioSesion, ciTarget, nuevaContrasenia);
    }

    // =========================================================================
    // 2. GESTIÓN DE USUARIOS (CU03)
    // =========================================================================

    /**
     * Registra un nuevo usuario en el sistema.
     *
     * @param usuarioSesion Usuario autenticado que solicita la creación (debe ser Administrador).
     * @param ci            Cédula de identidad.
     * @param correo        Correo electrónico.
     * @param nombre        Nombre del usuario.
     * @param apellido      Apellido del usuario.
     * @param nacionalidad  Nacionalidad.
     * @param calle         Calle de residencia.
     * @param numDomicilio  Número de puerta.
     * @param telefono      Teléfono de contacto.
     * @param rol           Rol asignado ("Administrador" o "Evaluador externo").
     * @return Contraseña temporal generada en texto plano.
     * @throws SQLException            Si ocurre duplicación de cédula/correo o falla SQL.
     * @throws AccesoDenegadoException Si el solicitante no es Administrador.
     */
    public String crearUsuario(Usuario usuarioSesion, String ci, String correo, String nombre,
                               String apellido, String nacionalidad, String calle,
                               String numDomicilio, String telefono, String rol) throws SQLException {
        return seguridadProxy.crearUsuario(usuarioSesion, ci, correo, nombre, apellido, nacionalidad, calle, numDomicilio, telefono, rol);
    }

    /**
     * Modifica la información personal y el rol de un usuario existente.
     *
     * @param usuarioSesion Usuario autenticado que solicita la modificación (debe ser Administrador).
     * @param ci            Cédula de identidad del usuario a modificar.
     * @param correo        Nuevo correo.
     * @param nombre        Nuevo nombre.
     * @param apellido      Nuevo apellido.
     * @param nacionalidad  Nueva nacionalidad.
     * @param calle         Nueva calle.
     * @param numDomicilio  Nuevo número de puerta.
     * @param telefono      Nuevo teléfono.
     * @param rolNuevo      Nuevo rol asignado.
     * @return {@code true} si fue modificado; {@code false} si no se encontró el usuario.
     * @throws SQLException            Si ocurre una falla en la transacción SQL.
     * @throws AccesoDenegadoException Si el solicitante no es Administrador.
     */
    public boolean modificarUsuario(Usuario usuarioSesion, String ci, String correo, String nombre,
                                    String apellido, String nacionalidad, String calle,
                                    String numDomicilio, String telefono, String rolNuevo) throws SQLException {
        return seguridadProxy.modificarUsuario(usuarioSesion, ci, correo, nombre, apellido, nacionalidad, calle, numDomicilio, telefono, rolNuevo);
    }

    /**
     * Realiza la baja lógica de un usuario (cambia su estado a 'Inactivo').
     *
     * @param usuarioSesion Usuario autenticado que solicita la baja (debe ser Administrador).
     * @param ci            Cédula del usuario a dar de baja.
     * @return {@code true} si fue inactivado; {@code false} en caso contrario.
     * @throws SQLException            Si ocurre un error en la sentencia SQL.
     * @throws AccesoDenegadoException Si el solicitante no es Administrador.
     */
    public boolean darDeBajaUsuario(Usuario usuarioSesion, String ci) throws SQLException {
        return seguridadProxy.dardeBajaUsuario(usuarioSesion, ci);
    }

    /**
     * Restablece la contraseña de un usuario mediante la generación de una clave temporal.
     *
     * @param usuarioSesion Usuario autenticado que realiza la solicitud.
     * @param ci            Cédula del usuario objetivo.
     * @return Nueva contraseña temporal generada.
     * @throws SQLException            Si ocurre un error al actualizar la base de datos.
     * @throws AccesoDenegadoException Si el solicitante no posee los permisos requeridos.
     */
    public String restablecerContrasenia(Usuario usuarioSesion, String ci) throws SQLException {
        return seguridadProxy.restablecerContrasenia(usuarioSesion, ci);
    }

    /**
     * Obtiene el listado completo de usuarios registrados.
     *
     * @param usuarioSesion Usuario autenticado que realiza la consulta (debe ser Administrador).
     * @return Lista de objetos {@link Usuario}.
     * @throws SQLException            Si ocurre un error en la consulta SQL.
     * @throws AccesoDenegadoException Si el solicitante no es Administrador.
     */
    public List<Usuario> listarTodosLosUsuarios(Usuario usuarioSesion) throws SQLException {
        return seguridadProxy.listarTodosLosUsuarios(usuarioSesion);
    }

    /**
     * Busca los datos de un usuario por su cédula de identidad.
     *
     * @param usuarioSesion Usuario autenticado que realiza la búsqueda.
     * @param ci            Cédula a consultar.
     * @return Objeto {@link Usuario} localizado, o {@code null} si no existe.
     * @throws SQLException            Si ocurre un error durante la consulta SQL.
     * @throws AccesoDenegadoException Si el solicitante no es Administrador.
     */
    public Usuario buscarPorCi(Usuario usuarioSesion, String ci) throws SQLException {
        return seguridadProxy.buscarPorCi(usuarioSesion, ci);
    }
}
