import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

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

    // Arma un modelo de tabla con todos los usuarios, para mostrarlo en un JTable
    public DefaultTableModel listarTodos() throws SQLException {
        Connection con = ConexionBD.getInstancia().getConnection();

        String sql = "SELECT ci, nombre, apellido, correo, rol, estado "
                + "FROM \"Usuario\" ORDER BY apellido, nombre";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        String[] columnas = {"CI", "Nombre", "Apellido", "Correo", "Rol", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);

        while (rs.next()) {
            Object[] fila = {
                    rs.getString("ci"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("correo"),
                    rs.getString("rol"),
                    rs.getString("estado")
            };
            modelo.addRow(fila);
        }
        return modelo;
    }
}