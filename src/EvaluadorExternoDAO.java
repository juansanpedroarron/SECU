import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// Crea la fila en la tabla EvaluadorExterno para un usuario ya creado
public class EvaluadorExternoDAO implements PerfilUsuarioDAO {

    public void crearPerfil(Connection con, long idUsuario) throws SQLException {
        String sql = "INSERT INTO \"EvaluadorExterno\" (id_evaluador_ex) VALUES (?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setLong(1, idUsuario);
        ps.executeUpdate();
    }
}