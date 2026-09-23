import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MenuPrincipal extends JFrame implements ActionListener {

    private JButton btnCerrarSesion;

    public MenuPrincipal(Usuario usuario) {
        setTitle("SECU - Menú principal");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(0, 1, 10, 10));

        add(new JLabel("Bienvenido/a, " + usuario.getNombre() + " " + usuario.getApellido()
                + " (" + usuario.getRol() + ")", SwingConstants.CENTER));

        // Las opciones cambian según el rol
        if (usuario.getRol().equals("Administrador")) {
            JButton btnGestionUsuarios = new JButton("Gestión de usuarios");
            btnGestionUsuarios.addActionListener(e -> new GestionUsuariosVentana().setVisible(true));
            add(btnGestionUsuarios);

            add(new JButton("Gestión de postulaciones"));
            add(new JButton("Asignar evaluadores"));
        } else {
            add(new JButton("Mis evaluaciones"));
        }

        btnCerrarSesion = new JButton("Cerrar sesión");
        btnCerrarSesion.addActionListener(this);
        add(btnCerrarSesion);
    }

    // Se ejecuta al hacer clic en "Cerrar sesión"
    public void actionPerformed(ActionEvent e) {
        new LoginVentana().setVisible(true);
        dispose();
    }
}