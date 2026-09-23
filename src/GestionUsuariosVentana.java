import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class GestionUsuariosVentana extends JFrame {

    private JTable tablaUsuarios;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public GestionUsuariosVentana() {
        setTitle("SECU - Gestión de usuarios");
        setSize(650, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        tablaUsuarios = new JTable();
        add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        JButton btnNuevo = new JButton("Nuevo usuario");
        btnNuevo.addActionListener(e -> new CrearUsuarioVentana(this).setVisible(true));
        add(btnNuevo, BorderLayout.SOUTH);

        actualizarTabla();
    }

    // Trae los usuarios desde la base de datos y los muestra en la tabla.
    // Es público para que CrearUsuarioVentana pueda llamarlo después de crear un usuario.
    public void actualizarTabla() {
        try {
            tablaUsuarios.setModel(usuarioDAO.listarTodos());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cargar la lista de usuarios.\n¿Está Docker corriendo?");
        }
    }
}