import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        try (Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexión exitosa a " + con.getCatalog()
                    + " (esquema " + con.getSchema() + ")");
        } catch (SQLException e) {
            System.err.println("Error al conectar: " + e.getMessage());
        }
    }
}