import java.sql.Connection;
import java.sql.SQLException;

// Todo "perfil" (Administrador o EvaluadorExterno) sabe crear su propia fila,
// usando el mismo id_usuario que ya se generó en la tabla Usuario.
public interface PerfilUsuarioDAO {
    void crearPerfil(Connection con, long idUsuario) throws SQLException;
}