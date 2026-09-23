import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// Crea la fila en la tabla Administrador para un usuario ya creado
public class AdministradorDAO implements PerfilUsuarioDAO {

    public void crearPerfil(Connection con, long idUsuario) throws SQLException {
        String sql = "INSERT INTO \"Administrador\" (id_administrador) VALUES (?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setLong(1, idUsuario);
        ps.executeUpdate();
    }
}