// Patrón FACTORY METHOD: según el rol, esta clase decide qué DAO de perfil crear.
// Quien la usa no necesita saber si existe AdministradorDAO o EvaluadorExternoDAO,
// solo pide "el perfil que corresponda a este rol".
public class PerfilUsuarioFactory {

    public static PerfilUsuarioDAO crear(String rol) {
        if (rol.equals("Administrador")) {
            return new AdministradorDAO();
        } else if (rol.equals("Evaluador externo")) {
            return new EvaluadorExternoDAO();
        } else {
            throw new IllegalArgumentException("Rol desconocido: " + rol);
        }
    }
}