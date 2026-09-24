import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Ventana principal del sistema SECU.
 * Muestra las opciones disponibles para el usuario según el rol
 * con el que inició sesión y permite cerrar la sesión actual.
 */
public class MenuPrincipal extends JFrame implements ActionListener {

    private JButton btnCerrarSesion;

    /**
     * Crea e inicializa el menú principal para un usuario autenticado.
     * Las opciones disponibles se determinan según el rol del usuario.
     *
     * @param usuario Usuario autenticado que accede al menú principal.
     */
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

    /**
     * Cierra la sesión actual y muestra nuevamente la ventana de inicio de sesión.
     *
     * @param e Evento generado al interactuar con el botón de cierre de sesión.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        new LoginVentana().setVisible(true);
        dispose();
    }
}