//package utec.secu.dao; comento mientas no haya organización de carpetas

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Imports de clases propias (comentados mientras no haya organización de carpetas):
//import utec.secu.conexion.ConexionBD;
//import utec.secu.modelo.Usuario;
//import utec.secu.seguridad.ServicioCifrado;

/**
 * Patrón DAO (Data Access Object):
 * Objeto de acceso a datos responsable de la persistencia de la entidad {@link Usuario}
 * en la base de datos PostgreSQL.
 * <p>
 * Centraliza las operaciones CRUD, autenticación, restablecimiento de credenciales y
 * consultas sobre la tabla {@code usuarios} y sus tablas secundarias ({@code tele_usuarios},
 * {@code administradores}, {@code eval_externos}).
 * </p>
 *
 * @author Grupo 10 - ANGLO Deploy
 * @version 2.0
 * @see Usuario
 * @see ServicioCifrado
 * @see PerfilUsuarioFactory
 */
public class UsuarioDAO {

    /**
     * Autentica a un usuario verificando correo electrónico y contraseña.
     * Transforma la contraseña ingresada en texto plano a su hash SHA-256 mediante
     * {@link ServicioCifrado#hashPassword(String)} antes de ejecutar la consulta SQL.
     *
     * @param correo      Correo electrónico registrado del usuario.
     * @param contrasenia Contraseña ingresada en texto plano.
     * @return Objeto {@link Usuario} cargado con los datos de sesión si la autenticación es exitosa y el estado es 'Activo'; {@code null} en caso contrario.
     * @throws SQLException Si ocurre un error de comunicación o consulta con la base de datos PostgreSQL.
     */
    public Usuario autenticar(String correo, String contrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "SELECT ci, correo, nombre, apellido, rol, estado, req_cam_clave "
                + "FROM usuarios WHERE correo = ? AND contrasenia = ? AND estado = 'Activo'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setString(2, ServicioCifrado.hashPassword(contrasenia));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getString("ci"),
                            rs.getString("correo"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("rol"),
                            rs.getString("estado"),
                            rs.getBoolean("req_cam_clave")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Obtiene la lista completa de todos los usuarios registrados en el sistema,
     * ordenados alfabéticamente por apellido y nombre.
     *
     * @return Lista de objetos {@link Usuario} registrados en PostgreSQL.
     * @throws SQLException Si ocurre un error al ejecutar la consulta SQL.
     */
    public List<Usuario> listarTodos() throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "SELECT ci, correo, nombre, apellido, rol, estado, req_cam_clave "
                + "FROM usuarios ORDER BY apellido, nombre";
        List<Usuario> usuarios = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(new Usuario(
                        rs.getString("ci"),
                        rs.getString("correo"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("rol"),
                        rs.getString("estado"),
                        rs.getBoolean("req_cam_clave")
                ));
            }
        }
        return usuarios;
    }

    /**
     * Registra un nuevo usuario activo en el sistema (CU03).
     * Genera una contraseña temporal, la cifra mediante {@link ServicioCifrado}, inserta los datos
     * personales en {@code usuarios}, asigna el perfil correspondiente vía {@link PerfilUsuarioFactory}
     * y registra el teléfono en {@code tele_usuarios}.
     *
     * @param ci           Cédula de identidad única.
     * @param correo       Correo electrónico único.
     * @param nombre       Nombre del usuario.
     * @param apellido     Apellido del usuario.
     * @param nacionalidad Nacionalidad del usuario.
     * @param calle        Calle de residencia.
     * @param numDomicilio Número de puerta.
     * @param telefono     Número de teléfono de contacto (opcional).
     * @param rol          Rol asignado ("Administrador" o "Evaluador externo").
     * @return La contraseña temporal generada en texto plano para notificar al usuario.
     * @throws SQLException Si ocurre una violación de restricción de unicidad (CI/Correo) o falla SQL.
     */
    public String crear(String ci, String correo, String nombre, String apellido,
                        String nacionalidad, String calle, String numDomicilio,
                        String telefono, String rol) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String contraseniaTemporal = generarContraseniaTemporal();
        String contraseniaHash = ServicioCifrado.hashPassword(contraseniaTemporal);

        String sql = "INSERT INTO usuarios "
                + "(ci, correo, contrasenia, nombre, apellido, nacionalidad, calle, num_domicilio, rol, estado, req_cam_clave) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Activo', TRUE) RETURNING id_usuario";

        long idUsuario;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ci);
            ps.setString(2, correo);
            ps.setString(3, contraseniaHash);
            ps.setString(4, nombre);
            ps.setString(5, apellido);
            ps.setString(6, nacionalidad);
            ps.setString(7, calle);
            ps.setString(8, numDomicilio);
            ps.setString(9, rol);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                idUsuario = rs.getLong("id_usuario");
            }
        }

        // Creación del perfil especializado mediante Factory Method
        PerfilUsuarioDAO perfilDAO = PerfilUsuarioFactory.crear(rol);
        perfilDAO.crearPerfil(con, idUsuario);

        // Registro de teléfono en la tabla secundario si se proporcionó
        if (telefono != null && !telefono.isBlank()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO tele_usuarios (id_usuario, num_telefono) VALUES (?, ?)")) {
                ps.setLong(1, idUsuario);
                ps.setString(2, telefono);
                ps.executeUpdate();
            }
        }

        return contraseniaTemporal;
    }

    /**
     * Actualiza la contraseña de un usuario determinado y desmarca el indicador de cambio obligatorio.
     *
     * @param ci               Cédula de identidad del usuario a actualizar.
     * @param nuevaContrasenia Nueva contraseña en texto plano que será cifrada.
     * @return {@code true} si la contraseña fue actualizada correctamente; {@code false} si no se encontró la CI.
     * @throws SQLException Si ocurre un error en la ejecución del comando SQL UPDATE.
     */
    public boolean cambiarContrasenia(String ci, String nuevaContrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "UPDATE usuarios SET contrasenia = ?, req_cam_clave = FALSE WHERE ci = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ServicioCifrado.hashPassword(nuevaContrasenia));
            ps.setString(2, ci);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Busca un usuario activo en el sistema a partir de su correo electrónico.
     * Utilizado en el flujo de solicitud de recuperación de contraseña.
     *
     * @param correo Correo electrónico a consultar.
     * @return Objeto {@link Usuario} si existe y su estado es 'Activo'; {@code null} en caso contrario.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public Usuario buscarPorCorreoActivo(String correo) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "SELECT ci, correo, nombre, apellido, rol, estado, req_cam_clave "
                + "FROM usuarios WHERE correo = ? AND estado = 'Activo'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getString("ci"),
                            rs.getString("correo"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("rol"),
                            rs.getString("estado"),
                            rs.getBoolean("req_cam_clave")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Restablece la contraseña de un usuario especifico generando una nueva clave temporal
     * y marcando la cuenta para requerir cambio obligatorio en el siguiente ingreso.
     *
     * @param ci Cédula de identidad del usuario al que se le restablecerá la contraseña.
     * @return Contraseña temporal generada en texto plano.
     * @throws SQLException Si ocurre un error al actualizar el registro en PostgreSQL.
     */
    public String restablecerContrasenia(String ci) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String contraseniaTemporal = generarContraseniaTemporal();
        String hash = ServicioCifrado.hashPassword(contraseniaTemporal);

        String sql = "UPDATE usuarios SET contrasenia = ?, req_cam_clave = TRUE WHERE ci = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, ci);
            ps.executeUpdate();
        }
        return contraseniaTemporal;
    }

    /**
     * Obtiene los datos detallados de un usuario buscando por su cédula de identidad,
     * incluyendo domicilio y teléfono primario.
     *
     * @param ci Cédula de identidad a consultar.
     * @return Objeto {@link Usuario} completo con sus atributos de domicilio; {@code null} si no existe.
     * @throws SQLException Si ocurre un error en la consulta JDBC.
     */
    public Usuario buscarPorCi(String ci) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "SELECT u.ci, u.correo, u.nombre, u.apellido, u.rol, u.estado, u.req_cam_clave, "
                + "u.nacionalidad, u.calle, u.num_domicilio, "
                + "(SELECT t.num_telefono FROM tele_usuarios t WHERE t.id_usuario = u.id_usuario "
                + " ORDER BY t.id_telefono LIMIT 1) AS telefono "
                + "FROM usuarios u WHERE u.ci = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ci);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getString("ci"),
                            rs.getString("correo"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("rol"),
                            rs.getString("estado"),
                            rs.getBoolean("req_cam_clave"),
                            rs.getString("nacionalidad"),
                            rs.getString("calle"),
                            rs.getString("num_domicilio"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Modifica los datos personales, de contacto y el rol de un usuario registrado.
     * Si el rol cambia, se reconstruye su perfil especializado mediante {@link PerfilUsuarioFactory}.
     *
     * @param ci           Cédula de identidad del usuario a modificar.
     * @param correo       Nuevo correo electrónico.
     * @param nombre       Nuevo nombre.
     * @param apellido     Nuevo apellido.
     * @param nacionalidad Nueva nacionalidad.
     * @param calle        Nueva calle.
     * @param numDomicilio Nuevo número de puerta.
     * @param telefono     Nuevo teléfono de contacto.
     * @param rolNuevo     Nuevo rol asignado ("Administrador" o "Evaluador externo").
     * @return {@code true} si el usuario fue localizado y modificado; {@code false} en caso contrario.
     * @throws SQLException Si ocurre una falla en la transacción SQL o duplicación de correo.
     */
    public boolean modificar(String ci, String correo, String nombre, String apellido,
                             String nacionalidad, String calle, String numDomicilio,
                             String telefono, String rolNuevo) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        long idUsuario;
        String sqlBuscarId = "SELECT id_usuario FROM usuarios WHERE ci = ?";
        try (PreparedStatement ps = con.prepareStatement(sqlBuscarId)) {
            ps.setString(1, ci);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                idUsuario = rs.getLong("id_usuario");
            }
        }

        String sqlUpdate = "UPDATE usuarios SET correo = ?, nombre = ?, apellido = ?, "
                + "nacionalidad = ?, calle = ?, num_domicilio = ?, rol = ? WHERE ci = ?";
        try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
            ps.setString(1, correo);
            ps.setString(2, nombre);
            ps.setString(3, apellido);
            ps.setString(4, nacionalidad);
            ps.setString(5, calle);
            ps.setString(6, numDomicilio);
            ps.setString(7, rolNuevo);
            ps.setString(8, ci);
            ps.executeUpdate();
        }

        // Actualización de teléfono
        if (telefono != null && !telefono.isBlank()) {
            try (PreparedStatement psDel = con.prepareStatement("DELETE FROM tele_usuarios WHERE id_usuario = ?")) {
                psDel.setLong(1, idUsuario);
                psDel.executeUpdate();
            }
            try (PreparedStatement psIns = con.prepareStatement("INSERT INTO tele_usuarios (id_usuario, num_telefono) VALUES (?, ?)")) {
                psIns.setLong(1, idUsuario);
                psIns.setString(2, telefono);
                psIns.executeUpdate();
            }
        }

        // Reconfiguración del perfil de rol
        try (PreparedStatement psDelAdmin = con.prepareStatement("DELETE FROM administradores WHERE id_usuario = ?");
             PreparedStatement psDelEval = con.prepareStatement("DELETE FROM eval_externos WHERE id_usuario = ?")) {
            psDelAdmin.setLong(1, idUsuario);
            psDelAdmin.executeUpdate();
            psDelEval.setLong(1, idUsuario);
            psDelEval.executeUpdate();
        }

        PerfilUsuarioDAO perfilDAO = PerfilUsuarioFactory.crear(rolNuevo);
        perfilDAO.crearPerfil(con, idUsuario);

        return true;
    }

    /**
     * Realiza la baja lógica de un usuario cambiando su estado a 'Inactivo' en la base de datos.
     *
     * @param ci Cédula de identidad del usuario a inhabilitar.
     * @return {@code true} si se actualizó el estado a 'Inactivo'; {@code false} si no existía la CI.
     * @throws SQLException Si ocurre un error durante el UPDATE SQL.
     */
    public boolean inactivar(String ci) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "UPDATE usuarios SET estado = 'Inactivo' WHERE ci = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ci);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Genera una cadena alfanumérica aleatoria de 8 caracteres para utilizar como contraseña temporal.
     *
     * @return Cadena con la contraseña temporal en texto plano.
     */
    private String generarContraseniaTemporal() {
        String caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            int indice = (int) (Math.random() * caracteres.length());
            sb.append(caracteres.charAt(indice));
        }
        return sb.toString();
    }
}
