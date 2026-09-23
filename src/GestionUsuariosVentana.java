import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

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

    // Trae la lista de usuarios (List<Usuario>) desde el DAO y arma la tabla visual con ella.
    // Es público para que CrearUsuarioVentana pueda llamarlo después de crear un usuario.
    public void actualizarTabla() {
        try {
            List<Usuario> usuarios = usuarioDAO.listarTodos();

            String[] columnas = {"CI", "Nombre", "Apellido", "Correo", "Rol", "Estado"};
            DefaultTableModel modelo = new DefaultTableModel(columnas, 0);

            for (Usuario u : usuarios) {
                Object[] fila = {
                        u.getCi(), u.getNombre(), u.getApellido(),
                        u.getCorreo(), u.getRol(), u.getEstado()
                };
                modelo.addRow(fila);
            }

            tablaUsuarios.setModel(modelo);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cargar la lista de usuarios.\n¿Está Docker corriendo?");
        }
    }
}