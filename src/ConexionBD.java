import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String HOST = "localhost";
    private static final String PUERTO = "5432";
    private static final String BASE_DE_DATOS = "secu_db";
    private static final String ESQUEMA = "PROYECTO";
    private static final String USUARIO = "PROYECTO";
    private static final String CONTRASENA = "Proyecto2026!";

    // %22 = comillas dobles, necesarias porque el esquema está en mayúsculas
    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PUERTO + "/"
            + BASE_DE_DATOS + "?currentSchema=%22" + ESQUEMA + "%22";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}