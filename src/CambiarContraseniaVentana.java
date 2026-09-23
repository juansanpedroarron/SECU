import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class CambiarContraseniaVentana extends JFrame {
    private JPasswordField txtNuevaClave;
    private JPasswordField txtConfirmarClave;
    private Usuario usuario;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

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