package utec.secu.conexion;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Patrón SINGLETON: existe una sola instancia de esta clase en todo el programa.
//"ConexionBD es Singleton porque garantiza una única instancia y una única conexión compartida a PostgreSQL,
// en vez de abrir una conexión por cada consulta."
public class ConexionBD {

    // Archivo con los datos de conexión (está en src/main/resources): así las credenciales no quedan
    // escritas en el código fuente
    static final String ARCHIVO = "application.properties";

    // La única instancia de la clase (empieza vacía)
    private static ConexionBD instancia;

    // La conexión a la base de datos que se comparte en todo el programa
    private Connection conexion;

    // Datos de conexión leídos del archivo (se leen una sola vez, al abrir la primera conexión)
    private String url;
    private String usuario;
    private String contrasena;

    /**
     * Constructor privado que impide crear instancias directamente desde otras clases.
     */
    private ConexionBD() {
    }

    /**
     * Obtiene la única instancia de {@code ConexionBD}.
     *
     * @return Instancia única de {@code ConexionBD}.
     */
    public static ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /**
     * Obtiene la conexión activa con la base de datos.
     * Si no existe una conexión o la actual no responde (está cerrada o se cortó, por ejemplo
     * porque se reinició Docker), establece una nueva con los datos de {@code application.properties}.
     *
     * @return Conexión activa con la base de datos PostgreSQL.
     * @throws SQLException Si ocurre un error al establecer o verificar la conexión.
     * @throws IllegalStateException Si falta {@code application.properties} o alguno de sus datos.
     */
    public Connection getConnection() throws SQLException {
        if (url == null) {
            cargarConfiguracion();
        }
        if (conexion == null || !conexion.isValid(2)) {   // espera hasta 2 segundos la respuesta
            conexion = DriverManager.getConnection(url, usuario, contrasena);
        }
        return conexion;
    }

    /**
     * Lee de {@code application.properties} el host, el puerto, la base, el esquema, el usuario y la
     * contraseña, y arma la URL JDBC. Si el archivo no está o le falta un dato, es un error de instalación
     * (no de la base): se corta con un mensaje que dice qué falta.
     *
     * @throws IllegalStateException Si el archivo no se encuentra, no se puede leer o le falta un dato.
     */
    private void cargarConfiguracion() {
        Properties datos = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró " + ARCHIVO + " (va en src/main/resources).");
            }
            datos.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO + ".", ex);
        }
        String host = dato(datos, "db.host");
        String puerto = dato(datos, "db.puerto");
        String base = dato(datos, "db.nombre");
        String esquema = dato(datos, "db.esquema");
        // %22 = comillas dobles, necesarias porque el esquema está en mayúsculas
        url = "jdbc:postgresql://" + host + ":" + puerto + "/" + base + "?currentSchema=%22" + esquema + "%22";
        usuario = dato(datos, "db.usuario");
        contrasena = dato(datos, "db.contrasena");
    }

    /**
     * Devuelve un dato obligatorio del archivo, sin espacios al principio ni al final.
     *
     * @param datos Contenido de {@code application.properties}.
     * @param clave Nombre del dato (por ejemplo, {@code db.usuario}).
     * @return Valor del dato.
     * @throws IllegalStateException Si el dato no está o está vacío.
     */
    private static String dato(Properties datos, String clave) {
        String valor = datos.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta " + clave + " en " + ARCHIVO + ".");
        }
        return valor.strip();
    }
}
