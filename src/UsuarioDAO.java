import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Patrón DAO: esta clase es la única que hace consultas a la tabla Usuario.
// Las ventanas no tocan la base de datos, le piden los datos a esta clase.
public class UsuarioDAO {

    // Devuelve el Usuario si el correo y la contraseña son correctos y está activo.
    // Si no, devuelve null.
    public Usuario autenticar(String correo, String contrasenia) throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String sql = "SELECT nombre, apellido, rol FROM \"Usuario\" "
                + "WHERE correo = ? AND contrasenia = ? AND estado = 'Activo'";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, correo);
        ps.setString(2, contrasenia);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Usuario(rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("rol"));
        }
        return null;
    }
}