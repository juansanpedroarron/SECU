// Guarda los datos de un usuario para pasarlos de una clase a otra
public class Usuario {
    private int idUsuario;
    private String ci;
    private String correo;
    private String nombre;
    private String apellido;
    private String rol;
    private String estado;
    private boolean requiereCambioClave;

    // Constructor completo con ID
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

    // Constructor sin ID (por si lo instancian antes de guardar en BD)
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

    // Getters y Setters
    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCi() {
        return ci;
    }

    public void setCi(String ci) {
        this.ci = ci;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isRequiereCambioClave() {
        return requiereCambioClave;
    }

    public void setRequiereCambioClave(boolean requiereCambioClave) {
        this.requiereCambioClave = requiereCambioClave;
    }
}