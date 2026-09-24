import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Ventana para registrar nuevos usuarios en el sistema.
 * Permite ingresar los datos personales, de contacto y el rol del usuario.
 */
public class CrearUsuarioVentana extends JFrame {

    private JTextField txtNombre, txtApellido, txtCi, txtCorreo,
            txtNacionalidad, txtCalle, txtNumDomicilio;
    private JComboBox<String> comboRol;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private GestionUsuariosVentana ventanaLista; // para refrescar la tabla al terminar

    /**
     * Construye la ventana para crear un nuevo usuario.
     *
     * @param ventanaLista → Ventana de gestión de usuarios que se actualizará
     *                     después de crear correctamente el usuario.
     */
    public CrearUsuarioVentana(GestionUsuariosVentana ventanaLista) {
        this.ventanaLista = ventanaLista;

        setTitle("SECU - Nuevo usuario");
        setSize(400, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(9, 2, 8, 8));

        add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        add(txtNombre);

        add(new JLabel("Apellido:"));
        txtApellido = new JTextField();
        add(txtApellido);

        add(new JLabel("Cédula:"));
        txtCi = new JTextField();
        add(txtCi);

        add(new JLabel("Correo:"));
        txtCorreo = new JTextField();
        add(txtCorreo);

        add(new JLabel("Nacionalidad:"));
        txtNacionalidad = new JTextField();
        add(txtNacionalidad);

        add(new JLabel("Calle:"));
        txtCalle = new JTextField();
        add(txtCalle);

        add(new JLabel("Número:"));
        txtNumDomicilio = new JTextField();
        add(txtNumDomicilio);

        add(new JLabel("Rol:"));
        comboRol = new JComboBox<>(new String[]{"Administrador", "Evaluador externo"});
        add(comboRol);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardar());
        add(btnGuardar);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        add(btnCancelar);
    }

    /**
     * Valida los datos ingresados y solicita la creación del usuario.
     * Si el registro se crea correctamente, actualiza la tabla de usuarios
     * y cierra la ventana.
     */
    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String ci = txtCi.getText().trim();
        String correo = txtCorreo.getText().trim();
        String nacionalidad = txtNacionalidad.getText().trim();
        String calle = txtCalle.getText().trim();
        String numDomicilio = txtNumDomicilio.getText().trim();
        String rol = (String) comboRol.getSelectedItem();

        // Validaciones mínimas
        if (nombre.isEmpty() || apellido.isEmpty() || ci.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre, apellido, cédula y correo son obligatorios.");
            return;
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            JOptionPane.showMessageDialog(this, "El correo electrónico no es válido.");
            return;
        }

        try {
            String contraseniaTemporal = usuarioDAO.crear(ci, correo, nombre, apellido,
                    nacionalidad, calle, numDomicilio, rol);

            // Simulamos el envío por correo mostrándola en pantalla
            JOptionPane.showMessageDialog(this,
                    "Usuario creado correctamente.\n\n"
                            + "Contraseña temporal (simula el correo enviado):\n" + contraseniaTemporal);

            ventanaLista.actualizarTabla();
            dispose();

        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                JOptionPane.showMessageDialog(this, "Ya existe un usuario con ese correo o cédula.");
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo crear el usuario.\n" + ex.getMessage());
            }
        }
    }
}