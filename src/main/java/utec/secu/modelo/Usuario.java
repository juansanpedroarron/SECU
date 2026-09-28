package utec.secu.modelo;

/**
 * Representa los datos de un usuario del sistema SECU.
 * Se utiliza para transportar la información del usuario entre las distintas
 * capas de la aplicación.
 */
public class Usuario {
    private int idUsuario;
    private String ci;
    private String correo;
    private String nombre;
    private String apellido;
    private String rol;
    private String estado;
    private boolean requiereCambioClave;
    private String nacionalidad;
    private String calle;
    private String numDomicilio;
    private String telefono;

    /**
     * Crea un usuario con todos sus datos, incluyendo su identificador.
     *
     * @param idUsuario            Identificador del usuario en la base de datos.
     * @param ci                   Cédula de identidad del usuario.
     * @param correo               Correo electrónico del usuario.
     * @param nombre               Nombre del usuario.
     * @param apellido             Apellido del usuario.
     * @param rol                  Rol asignado al usuario.
     * @param estado               Estado actual del usuario.
     * @param requiereCambioClave  Indica si el usuario debe cambiar su contraseña.
     */
    public Usuario(int idUsuario, String ci, String correo, String nombre, String apellido,
                   String rol, String estado, boolean requiereCambioClave) {
        this.idUsuario = idUsuario;
        this.ci = ci;
        this.correo = correo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
        this.estado = estado;
        this.requiereCambioClave = requiereCambioClave;
    }

    /**
     * Crea un usuario sin identificador.
     * Se utiliza cuando el usuario todavía no ha sido registrado en la base de datos.
     *
     * @param ci                   Cédula de identidad del usuario.
     * @param correo               Correo electrónico del usuario.
     * @param nombre               Nombre del usuario.
     * @param apellido             Apellido del usuario.
     * @param rol                  Rol asignado al usuario.
     * @param estado               Estado actual del usuario.
     * @param requiereCambioClave  Indica si el usuario debe cambiar su contraseña.
     */
    public Usuario(String ci, String correo, String nombre, String apellido,
                   String rol, String estado, boolean requiereCambioClave) {
        this.ci = ci;
        this.correo = correo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
        this.estado = estado;
        this.requiereCambioClave = requiereCambioClave;
    }

    /**
     * Crea un usuario con sus datos de contacto, para usarlo en la pantalla
     * de modificar (donde hace falta mostrar/editar nacionalidad, calle y número).
     */
    public Usuario(String ci, String correo, String nombre, String apellido,
                   String rol, String estado, boolean requiereCambioClave,
                   String nacionalidad, String calle, String numDomicilio, String telefono) {
        this.ci = ci;
        this.correo = correo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
        this.estado = estado;
        this.requiereCambioClave = requiereCambioClave;
        this.nacionalidad = nacionalidad;
        this.calle = calle;
        this.numDomicilio = numDomicilio;
        this.telefono = telefono;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public String getCalle() {
        return calle;
    }

    public String getNumDomicilio() {
        return numDomicilio;
    }

    /**
     * Obtiene el identificador del usuario.
     *
     * @return Identificador del usuario.
     */
    public int getIdUsuario() {
        return idUsuario;
    }

    /**
     * Establece el identificador del usuario.
     *
     * @param idUsuario Nuevo identificador del usuario.
     */
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    /**
     * Obtiene la cédula de identidad del usuario.
     *
     * @return Cédula de identidad del usuario.
     */
    public String getCi() {
        return ci;
    }

    /**
     * Establece la cédula de identidad del usuario.
     *
     * @param ci Registra la cédula de identidad del usuario.
     */
    public void setCi(String ci) {
        this.ci = ci;
    }

    /**
     * Obtiene el correo electrónico del usuario.
     *
     * @return Correo electrónico del usuario.
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Establece el correo electrónico del usuario.
     *
     * @param correo Registra correo electrónico del usuario.
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Obtiene el nombre del usuario.
     *
     * @return Nombre del usuario.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del usuario.
     *
     * @param nombre Registra nombre del usuario.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el apellido del usuario.
     *
     * @return Apellido del usuario.
     */
    public String getApellido() {
        return apellido;
    }

    /**
     * Establece el apellido del usuario.
     *
     * @param apellido Registra apellido del usuario.
     */
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /**
     * Obtiene el rol asignado al usuario.
     *
     * @return Rol del usuario.
     */
    public String getRol() {
        return rol;
    }

    /**
     * Establece el rol del usuario.
     *
     * @param rol Nuevo rol asignado al usuario.
     */
    public void setRol(String rol) {
        this.rol = rol;
    }

    /**
     * Obtiene el estado actual del usuario.
     *
     * @return Estado del usuario.
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el estado del usuario.
     *
     * @param estado Nuevo estado del usuario.
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Indica si el usuario debe cambiar su contraseña.
     *
     * @return {@code true} si el usuario debe cambiar su contraseña;
     *         {@code false} en caso contrario.
     */
    public boolean isRequiereCambioClave() {
        return requiereCambioClave;
    }

    /**
     * Establece si el usuario debe cambiar su contraseña.
     *
     * @param requiereCambioClave {@code true} si el usuario debe cambiar
     *                            su contraseña; {@code false} en caso contrario.
     */
    public void setRequiereCambioClave(boolean requiereCambioClave) {
        this.requiereCambioClave = requiereCambioClave;
    }
}