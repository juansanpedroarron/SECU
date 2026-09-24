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
     *
     * @param correo Correo electrónico registrado del usuario.
     * @param contrasenia Contraseña ingresada por el usuario.
     * @return Objeto {@link Usuario} autenticado si las credenciales son
     *         correctas y el usuario está activo; {@code null} en caso contrario.
     * @throws SQLException Si ocurre un error durante la conexión o consulta
     *                      a la base de datos.
     */
    public Usuario autenticar(String correo, String contrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String sql = "SELECT ci, correo, nombre, apellido, rol, estado, requiere_cambio_clave "
                + "FROM \"Usuario\" "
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
                            rs.getBoolean("requiere_cambio_clave") // <-- Carga la bandera booleana
                    );
                }
            }
        }
        return null;
    }

    /**
     * Obtiene todos los usuarios registrados, ordenados por apellido y nombre.
     *
     * @return Lista de usuarios registrados en la base de datos.
     * @throws SQLException Si ocurre un error durante la consulta a la base de datos.
     */
    public List<Usuario> listarTodos() throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String sql = "SELECT ci, correo, nombre, apellido, rol, estado, requiere_cambio_clave "
                + "FROM \"Usuario\" ORDER BY apellido, nombre";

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
                        rs.getBoolean("requiere_cambio_clave")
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
     *
     * @param ci                Cédula de identidad del usuario.
     * @param correo            Correo electrónico del usuario.
     * @param nombre            Nombre del usuario.
     * @param apellido          Apellido del usuario.
     * @param nacionalidad      Nacionalidad del usuario.
     * @param calle             Calle del domicilio del usuario.
     * @param numDomicilio      Número de domicilio del usuario.
     * @param rol               Rol que tendrá el usuario dentro del sistema.
     * @return Contraseña temporal generada para el nuevo usuario.
     * @throws SQLException Si ocurre un error al crear el usuario o su perfil
     *                      en la base de datos.
     */
    public String crear(String ci, String correo, String nombre, String apellido,
                        String nacionalidad, String calle, String numDomicilio,
                        String rol) throws SQLException {

        Connection con = ConexionBD.getInstancia().getConnection();

        // 1. Generamos la clave temporal de 8 caracteres
        String contraseniaTemporal = generarContraseniaTemporal();

        // 2. Ciframos la clave temporal a SHA-256 para persistirla
        String contraseniaHash = hashPassword(contraseniaTemporal);

        // 3. Insertamos el registro guardando el Hash y requiere_cambio_clave = TRUE por defecto
        String sql = "INSERT INTO \"Usuario\" "
                + "(ci, correo, contrasenia, nombre, apellido, nacionalidad, calle, numero_domicilio, rol, estado, requiere_cambio_clave) "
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

        // 4. Creación del perfil especializado según el rol (Administrador o EvaluadorExterno)
        PerfilUsuarioDAO perfilDAO = PerfilUsuarioFactory.crear(rol);
        perfilDAO.crearPerfil(con, idUsuario);

        return contraseniaTemporal;
    }

    /**
     * Actualiza la contraseña de un usuario y marca que ya no requiere
     * realizar un cambio obligatorio de contraseña.
     *
     * @param ci Cédula de identidad del usuario.
     * @param nuevaContrasenia Nueva contraseña que será almacenada mediante SHA-256.
     * @return {@code true} si se actualizó la contraseña de algún usuario;
     *         {@code false} si no se encontró un usuario con la cédula indicada.
     * @throws SQLException Si ocurre un error al actualizar la contraseña
     *                      en la base de datos.
     */
    public boolean cambiarContrasenia(String ci, String nuevaContrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "UPDATE \"Usuario\" SET contrasenia = ?, requiere_cambio_clave = FALSE WHERE ci = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hashPassword(nuevaContrasenia));
            ps.setString(2, ci);

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Genera una contraseña temporal aleatoria de ocho caracteres.
     *
     * @return Contraseña temporal generada.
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
     *
     * @param password Contraseña en texto plano que será convertida.
     * @return Representación hexadecimal del hash SHA-256.
     * @throws RuntimeException Si no está disponible el algoritmo SHA-256.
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