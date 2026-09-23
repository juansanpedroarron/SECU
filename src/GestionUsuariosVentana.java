import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class GestionUsuariosVentana extends JFrame {

    private JTable tablaUsuarios;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public GestionUsuariosVentana() {
        setTitle("SECU - Gestión de usuarios");
        setSize(600, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        tablaUsuarios = new JTable();
        add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        cargarUsuarios();
    }

    // Trae los usuarios desde la base de datos y los muestra en la tabla
    private void cargarUsuarios() {
        try {
            tablaUsuarios.setModel(usuarioDAO.listarTodos());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cargar la lista de usuarios.\n¿Está Docker corriendo?");
        }
    }
}