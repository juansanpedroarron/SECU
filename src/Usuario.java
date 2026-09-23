// Guarda los datos de un usuario para pasarlos de una clase a otra
public class Usuario {

    private String ci;
    private String correo;
    private String nombre;
    private String apellido;
    private String rol;
    private String estado;

    public Usuario(String ci, String correo, String nombre, String apellido, String rol, String estado) {
        this.ci = ci;
        this.correo = correo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
        this.estado = estado;
    }

    public String getCi() {
        return ci;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getRol() {
        return rol;
    }

    public String getEstado() {
        return estado;
    }
}