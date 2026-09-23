import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Patrón DAO: esta clase es la única que hace consultas a la tabla Usuario.
// Las ventanas no tocan la base de datos, le piden los datos a esta clase.
public class UsuarioDAO {

    // Devuelve el Usuario si el correo y la contraseña son correctos y está activo.
    // Si no, devuelve null.
    public Usuario autenticar(String correo, String contrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String sql = "SELECT ci, correo, nombre, apellido, rol, estado FROM \"Usuario\" "
                + "WHERE correo = ? AND contrasenia = ? AND estado = 'Activo'";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, correo);
        ps.setString(2, contrasenia);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Usuario(
                    rs.getString("ci"),
                    rs.getString("correo"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("rol"),
                    rs.getString("estado"));
        }
        return null;
    }

    // Devuelve todos los usuarios de la base de datos como una lista de objetos Usuario.
    // Quien la use (la ventana) decide cómo mostrarla; el DAO no arma nada visual.
    public List<Usuario> listarTodos() throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String sql = "SELECT ci, correo, nombre, apellido, rol, estado "
                + "FROM \"Usuario\" ORDER BY apellido, nombre";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        List<Usuario> usuarios = new ArrayList<>();
        while (rs.next()) {
            usuarios.add(new Usuario(
                    rs.getString("ci"),
                    rs.getString("correo"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("rol"),
                    rs.getString("estado")));
        }
        return usuarios;
    }

    // Crea un usuario nuevo: inserta en Usuario y, según el rol, crea también
    // su perfil en Administrador o EvaluadorExterno (usando el Factory Method).
    // Devuelve la contraseña temporal generada.
    public String crear(String ci, String correo, String nombre, String apellido,
                        String nacionalidad, String calle, String numDomicilio,
                        String rol) throws SQLException {

        Connection con = ConexionBD.getInstancia().getConnection();
        String contraseniaTemporal = generarContraseniaTemporal();

        // 1. Insertar en Usuario y obtener el id_usuario generado
        String sql = "INSERT INTO \"Usuario\" "
                + "(ci, correo, contrasenia, nombre, apellido, nacionalidad, calle, numero_domicilio, rol, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Activo') RETURNING id_usuario";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, ci);
        ps.setString(2, correo);
        ps.setString(3, contraseniaTemporal);
        ps.setString(4, nombre);
        ps.setString(5, apellido);
        ps.setString(6, nacionalidad);
        ps.setString(7, calle);
        ps.setString(8, numDomicilio);
        ps.setString(9, rol);

        ResultSet rs = ps.executeQuery();
        rs.next();
        long idUsuario = rs.getLong("id_usuario");

        // 2. Según el rol, la fábrica decide qué perfil crear (Administrador o EvaluadorExterno)
        PerfilUsuarioDAO perfilDAO = PerfilUsuarioFactory.crear(rol);
        perfilDAO.crearPerfil(con, idUsuario);

        return contraseniaTemporal;
    }

    // Genera una contraseña temporal simple, de 8 caracteres (letras y números)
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