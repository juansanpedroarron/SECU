import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;

// Patrón DAO: esta clase centraliza todas las consultas a la tabla "Usuario"
public class UsuarioDAO {

    // Devuelve el Usuario si el correo y la contraseña son correctos y el estado es 'Activo'.
    // Si la autenticación falla, devuelve null.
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

    // Devuelve todos los usuarios registrados ordenados por apellido y nombre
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

    // Crea un nuevo usuario: inserta en Usuario con requiere_cambio_clave = TRUE
    // y crea su perfil correspondiente (Administrador o EvaluadorExterno) vía Factory.
    // Devuelve la contraseña temporal en texto plano para notificársela al usuario.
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

        // Devolvemos la clave en texto plano para que el sistema la muestre en la alerta
        return contraseniaTemporal;
    }

    // Actualiza la contraseña convirtiéndola a SHA-256 y apaga la bandera (requiere_cambio_clave = FALSE)
    public boolean cambiarContrasenia(String ci, String nuevaContrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();
        String sql = "UPDATE \"Usuario\" SET contrasenia = ?, requiere_cambio_clave = FALSE WHERE ci = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hashPassword(nuevaContrasenia));
            ps.setString(2, ci);

            return ps.executeUpdate() > 0;
        }
    }

    // Genera una contraseña temporal aleatoria de 8 caracteres
    private String generarContraseniaTemporal() {
        String caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            int indice = (int) (Math.random() * caracteres.length());
            sb.append(caracteres.charAt(indice));
        }
        return sb.toString();
    }

    // Convierte una cadena en texto plano a su representación Hash SHA-256 (64 caracteres)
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