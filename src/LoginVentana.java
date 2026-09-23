import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class LoginVentana extends JFrame implements ActionListener {

    private JTextField txtCorreo;
    private JPasswordField txtContrasenia;
    private JButton btnIngresar;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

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

    // Se ejecuta cuando se hace clic en "Ingresar"
    public void actionPerformed(ActionEvent e) {
        String correo = txtCorreo.getText().trim();
        String contrasenia = new String(txtContrasenia.getPassword());

        // 1. Los dos campos son obligatorios
        if (correo.isEmpty() || contrasenia.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completá el correo y la contraseña.");
            return;
        }

        try {
            // 2. Le pedimos al DAO que compruebe los datos
            Usuario usuario = usuarioDAO.autenticar(correo, contrasenia);

            // 3. Si devolvió un usuario, los datos son correctos
            if (usuario != null) {
                // Si la tabla requiere cambio de contraseña esta en verdadero (clave temporal generada por el sistema)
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

    // Desde acá arranca el programa
    public static void main(String[] args) {
        new LoginVentana().setVisible(true);
    }
}

//"UsuarioDAO centraliza el acceso a la tabla Usuario. La interfaz gráfica no conoce SQL: le pide los datos al DAO y este usa el Singleton ConexionBD para conectarse a PostgreSQL."