import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Ventana que permite al usuario definir una nueva contraseña durante su primer ingreso.
 * Valida la contraseña ingresada y actualiza las credenciales del usuario en la base de datos.
 */
public class CambiarContraseniaVentana extends JFrame {
    private JPasswordField txtNuevaClave;
    private JPasswordField txtConfirmarClave;
    private Usuario usuario;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Construye la ventana para cambiar la contraseña del usuario.
     *
     * @param usuario → Usuario que está realizando el cambio de contraseña.
     */
    public CambiarContraseniaVentana(Usuario usuario) {
        this.usuario = usuario;

        setTitle("SECU - Primer ingreso: Definir contraseña");
        setSize(400, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel(" Usuario:"));
        add(new JLabel(usuario.getNombre() + " " + usuario.getApellido()));

        add(new JLabel(" Nueva contraseña:"));
        txtNuevaClave = new JPasswordField();
        add(txtNuevaClave);

        add(new JLabel(" Confirmar contraseña:"));
        txtConfirmarClave = new JPasswordField();
        add(txtConfirmarClave);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardar());
        add(btnGuardar);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> {
            new LoginVentana().setVisible(true);
            dispose();
        });
        add(btnCancelar);
    }

    /**
     * Valida la nueva contraseña y solicita su actualización en la base de datos.
     * Si la actualización es exitosa, dirige al usuario al menú principal.
     *
     * @throws SQLException Si ocurre un error durante la actualización de la contraseña.
     */
    private void guardar() {
        String nuevaClave = new String(txtNuevaClave.getPassword()).trim();
        String confirmacion = new String(txtConfirmarClave.getPassword()).trim();

        if (nuevaClave.isEmpty() || confirmacion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor completa ambos campos.");
            return;
        }

        if (nuevaClave.length() < 6) {
            JOptionPane.showMessageDialog(this, "La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        if (!nuevaClave.equals(confirmacion)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.");
            return;
        }

        try {
            boolean exito = usuarioDAO.cambiarContrasenia(usuario.getCi(), nuevaClave);

            if (exito) {
                JOptionPane.showMessageDialog(this, "¡Contraseña actualizada con éxito!\nAccediendo al sistema...");
                new MenuPrincipal(usuario).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar la contraseña.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de base de datos: " + ex.getMessage());
        }
    }
}