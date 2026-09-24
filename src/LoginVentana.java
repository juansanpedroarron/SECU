import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

/**
 * Ventana de inicio de sesión del sistema SECU.
 * Permite autenticar a los usuarios mediante su correo y contraseña
 * y redirigirlos a la funcionalidad correspondiente según su estado.
 */
public class LoginVentana extends JFrame implements ActionListener {

    private JTextField txtCorreo;
    private JPasswordField txtContrasenia;
    private JButton btnIngresar;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Crea e inicializa la ventana de inicio de sesión.
     * Configura los campos para el correo y la contraseña, así como
     * el botón utilizado para iniciar el proceso de autenticación.
     */
    public LoginVentana() {
        setTitle("SECU - Iniciar sesión");
        setSize(350, 180);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("Correo:"));
        txtCorreo = new JTextField();
        add(txtCorreo);

        add(new JLabel("Contraseña:"));
        txtContrasenia = new JPasswordField();
        add(txtContrasenia);

        add(new JLabel(""));
        btnIngresar = new JButton("Ingresar");
        btnIngresar.addActionListener(this);
        add(btnIngresar);
    }

    /**
     * Procesa el intento de inicio de sesión realizado por el usuario.
     * Valida que los campos obligatorios estén completos y delega
     * la autenticación al objeto {@link UsuarioDAO}.
     *
     * @param e Evento generado al interactuar con el botón de ingreso.
     */

    @Override
    public void actionPerformed(ActionEvent e) {
        String correo = txtCorreo.getText().trim();
        String contrasenia = new String(txtContrasenia.getPassword());

        if (correo.isEmpty() || contrasenia.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Completá el correo y la contraseña.");
            return;
        }

        try {
            // 2. Le pedimos al DAO que compruebe los datos
            Usuario usuario = usuarioDAO.autenticar(correo, contrasenia);

            // 3. Si devolvió un usuario, los datos son correctos
            if (usuario != null) {
                if (usuario.isRequiereCambioClave()) {
                    JOptionPane.showMessageDialog(this,
                            "Ingresaste con una contraseña temporal.\nDebes definir una contraseña nueva para continuar.");
                    new CambiarContraseniaVentana(usuario).setVisible(true);
                } else {
                    new MenuPrincipal(usuario).setVisible(true);
                }
                dispose(); // cierra la ventana de login

            } else {
                JOptionPane.showMessageDialog(this, "Credenciales inválidas o usuario inactivo.");
                txtContrasenia.setText("");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con la base de datos.\n¿Está Docker corriendo?");
        }
    }

    /**
     * Inicia la aplicación mostrando la ventana de inicio de sesión.
     *
     * @param args Argumentos recibidos desde la línea de comandos.
     */
    public static void main(String[] args) {
        new LoginVentana().setVisible(true);
    }
}

//"UsuarioDAO centraliza el acceso a la tabla Usuario. La interfaz gráfica no conoce SQL: le pide los datos al DAO y este usa el Singleton ConexionBD para conectarse a PostgreSQL."