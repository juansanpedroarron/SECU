// Guarda los datos de un usuario para pasarlos de una clase a otra
public class Usuario {

    private String nombre;
    private String apellido;
    private String rol;

    public Usuario(String nombre, String apellido, String rol) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.rol = rol;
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
}