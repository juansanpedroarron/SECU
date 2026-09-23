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