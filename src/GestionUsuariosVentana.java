import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Ventana de gestión de usuarios del sistema SECU.
 * Permite visualizar los usuarios registrados y abrir la ventana
 * para crear nuevos usuarios.
 */
public class GestionUsuariosVentana extends JFrame {

    private JTable tablaUsuarios;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Crea e inicializa la ventana de gestión de usuarios.
     * Configura la tabla, el botón para crear usuarios y la carga inicial
     * de los usuarios registrados.
     */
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

    /**
     * Actualiza la tabla con la información de los usuarios registrados.
     * Consulta los datos mediante {@link UsuarioDAO} y reconstruye el modelo
     * de la tabla para reflejar la información obtenida.
     *
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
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