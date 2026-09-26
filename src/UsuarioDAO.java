import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;

/**
 * Patrón DAO:
 * Clase de acceso a datos (DAO) para la entidad Usuario.
 * Centraliza las operaciones de persistencia, autenticación y actualización
 * de usuarios contra la base de datos PostgreSQL.
 */
public class UsuarioDAO {

    /**
     * Autentica a un usuario verificando su correo y contraseña.
     * La contraseña recibida se convierte a SHA-256 antes de compararla
     * con el valor almacenado en la base de datos.
     */
    public Usuario autenticar(String correo, String contrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String sql = "SELECT ci, correo, nombre, apellido, rol, estado, req_cam_clave "
                + "FROM usuarios "
                + "WHERE correo = ? AND contrasenia = ? AND estado = 'Activo'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);

            // Convertimos la contraseña ingresada en texto plano a Hash SHA-256
            String contraseniaHash = hashPassword(contrasenia);
            ps.setString(2, contraseniaHash);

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
     * Obtiene todos los usuarios registrados, ordenados por apellido y nombre.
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
     * Crea un nuevo usuario y genera una contraseña temporal.
     * La contraseña se almacena mediante su hash SHA-256 y el usuario queda
     * marcado para realizar un cambio de contraseña en su primer acceso.
     * Además, crea el perfil especializado correspondiente al rol indicado.
     */
    public String crear(String ci, String correo, String nombre, String apellido,
                        String nacionalidad, String calle, String numDomicilio,
                        String telefono, String rol) throws SQLException {

        Connection con = ConexionBD.getInstancia().getConnection();

        // 1. Generamos la clave temporal de 8 caracteres
        String contraseniaTemporal = generarContraseniaTemporal();

        // 2. Ciframos la clave temporal a SHA-256 para persistirla
        String contraseniaHash = hashPassword(contraseniaTemporal);

        // 3. Insertamos el registro guardando el Hash y req_cam_clave = TRUE por defecto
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

        // 4. Creación del perfil especializado según el rol (Administrador o Evaluador externo)
        PerfilUsuarioDAO perfilDAO = PerfilUsuarioFactory.crear(rol);
        perfilDAO.crearPerfil(con, idUsuario);

        // 5. El teléfono es opcional ("cuando corresponda", según CU03)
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
     * Actualiza la contraseña de un usuario y marca que ya no requiere
     * realizar un cambio obligatorio de contraseña.
     */
    public boolean cambiarContrasenia(String ci, String nuevaContrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "UPDATE usuarios SET contrasenia = ?, req_cam_clave = FALSE WHERE ci = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hashPassword(nuevaContrasenia));
            ps.setString(2, ci);

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Busca un usuario activo por su correo. Se usa para la recuperación de
     * contraseña: no requiere la contraseña, solo confirma que el correo
     * corresponde a un usuario activo.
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
                            rs.getBoolean("req_cam_clave"));
                }
            }
        }
        return null;
    }

    /**
     * Restablece la contraseña de un usuario: genera una nueva contraseña
     * temporal, la guarda con hash y marca que debe cambiarla en su próximo
     * ingreso. Se usa tanto para "Olvidé mi contraseña" (CU01) como para que
     * un Administrador restablezca la contraseña de un usuario (CU03).
     *
     * @return la contraseña temporal generada, para "enviarla" al usuario.
     */
    public String restablecerContrasenia(String ci) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String contraseniaTemporal = generarContraseniaTemporal();
        String hash = hashPassword(contraseniaTemporal);

        String sql = "UPDATE usuarios SET contrasenia = ?, req_cam_clave = TRUE WHERE ci = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, ci);
            ps.executeUpdate();
        }

        return contraseniaTemporal;
    }

    /**
     * Busca un usuario por su cédula. Devuelve null si no existe.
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
                            rs.getString("telefono"));
                }
            }
        }
        return null;
    }

    /**
     * Modifica los datos de un usuario existente. Si el rol cambia, también
     * mueve su perfil especializado (Administrador / Evaluador externo),
     * usando el mismo Factory Method que se usa al crear un usuario.
     *
     * @return true si se encontró y modificó el usuario; false si no existía.
     */
    public boolean modificar(String ci, String correo, String nombre, String apellido,
                             String nacionalidad, String calle, String numDomicilio,
                             String telefono, String rolNuevo) throws SQLException {

        Connection con = ConexionBD.getInstancia().getConnection();

        // 1. Buscar el id_usuario correspondiente a esa cédula
        long idUsuario;
        String sqlBuscarId = "SELECT id_usuario FROM usuarios WHERE ci = ?";
        try (PreparedStatement ps = con.prepareStatement(sqlBuscarId)) {
            ps.setString(1, ci);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false; // no existe un usuario con esa cédula
                }
                idUsuario = rs.getLong("id_usuario");
            }
        }

        // 2. Actualizar los datos personales y el rol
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

        // 3. Actualizar el teléfono: se borra el que tenía y se carga el nuevo
        // (solo si se proporcionó uno; si no, se mantiene el que ya tenía).
        if (telefono != null && !telefono.isBlank()) {
            try (PreparedStatement psDel = con.prepareStatement(
                    "DELETE FROM tele_usuarios WHERE id_usuario = ?")) {
                psDel.setLong(1, idUsuario);
                psDel.executeUpdate();
            }
            try (PreparedStatement psIns = con.prepareStatement(
                    "INSERT INTO tele_usuarios (id_usuario, num_telefono) VALUES (?, ?)")) {
                psIns.setLong(1, idUsuario);
                psIns.setString(2, telefono);
                psIns.executeUpdate();
            }
        }

        // 4. Quitar el perfil anterior (si tenía uno) y crear el que corresponde
        // al rol actual. Borrar en ambas tablas es seguro: en la que no
        // corresponde simplemente no hay ninguna fila para borrar.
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
     * Cambia el estado de un usuario a Inactivo (la baja no borra el registro).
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
     * Genera una contraseña temporal aleatoria de ocho caracteres.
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

    /**
     * Convierte una contraseña en texto plano a su representación
     * hexadecimal mediante el algoritmo SHA-256.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error al cifrar la contraseña con SHA-256", e);
        }
    }
}