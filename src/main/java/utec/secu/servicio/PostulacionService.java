package utec.secu.servicio;

import utec.secu.dao.PostulacionDAO.Filtro;
import utec.secu.excepciones.DatoInvalidoException;
import utec.secu.excepciones.OperacionNoPermitidaException;
import utec.secu.modelo.EstadoPostulacion;
import utec.secu.modelo.Postulacion;
import utec.secu.modelo.Usuario;
import utec.secu.seguridad.PostulacionProxy;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Map;

/**
 * Patrón FACADE para CU07: Gestión y revisión de postulaciones.
 * <p>
 * Es el único punto de entrada del menú a las postulaciones. Aplica las reglas de
 * negocio (formato y orden de fechas, estados editables, transiciones permitidas,
 * datos válidos) antes de delegar en {@link PostulacionProxy}, que controla el acceso.
 * </p>
 *
 * @author Grupo 10 - ANGLO Deploy
 * @version 1.0
 */
public class PostulacionService {

    public static final String MSG_NO_ENCONTRADA = "No se encontró una postulación con ese identificador.";
    public static final String MSG_RANGO = "El rango de fechas no es válido: la fecha de inicio debe ser "
            + "anterior o igual a la de fin.";
    public static final String MSG_FECHA = "La fecha no es válida: usá el formato dd/mm/aaaa.";
    public static final String MSG_ESTADO_FINAL = "La postulación está en un estado final y no admite cambios.";
    public static final String MSG_NO_MODIFICABLE = "Solo se pueden modificar postulaciones Registradas o En revisión.";
    public static final String MSG_MESES = "La Cantidad de meses no es válida: debe ser un número entero mayor que 0.";
    public static final String MSG_TUTOR_INEXISTENTE = "No existe un tutor UTEC registrado con ese correo.";
    public static final String MSG_TUTOR_ES_COTUTOR = "Ese tutor ya es co-tutor de esta postulación.";

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final PostulacionProxy proxy;

    public PostulacionService() {
        this.proxy = new PostulacionProxy();
    }

    // =========================================================================
    // 1. BÚSQUEDA Y CONSULTA
    // =========================================================================

    /**
     * Busca postulaciones por un filtro de texto (búsqueda parcial, sin distinguir mayúsculas).
     *
     * @throws DatoInvalidoException Si el valor está vacío.
     */
    public List<Postulacion> buscar(Usuario sesion, Filtro filtro, String valor) throws SQLException {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) {
            throw new DatoInvalidoException("Ingresá un valor para buscar.");
        }
        return proxy.buscar(sesion, filtro, texto);
    }

    /** Busca las postulaciones que están en un estado. */
    public List<Postulacion> buscarPorEstado(Usuario sesion, EstadoPostulacion estado) throws SQLException {
        return proxy.buscar(sesion, Filtro.ESTADO, estado.getValorBD());
    }

    /**
     * Busca por fecha de solicitud, con ambos extremos incluidos.
     *
     * @throws DatoInvalidoException Si la fecha de inicio es posterior a la de fin.
     */
    public List<Postulacion> buscarPorRango(Usuario sesion, LocalDate inicio, LocalDate fin) throws SQLException {
        validarRango(inicio, fin);
        return proxy.buscarPorRango(sesion, inicio, fin);
    }

    public List<Postulacion> listarTodas(Usuario sesion) throws SQLException {
        return proxy.listarTodas(sesion);
    }

    /**
     * Obtiene el detalle completo de una postulación.
     *
     * @throws DatoInvalidoException Si no existe una postulación con ese identificador.
     */
    public Postulacion obtenerDetalle(Usuario sesion, long id) throws SQLException {
        Postulacion p = proxy.buscarPorId(sesion, id);
        if (p == null) {
            throw new DatoInvalidoException(MSG_NO_ENCONTRADA);
        }
        return p;
    }

    // =========================================================================
    // 2. MODIFICACIÓN DE DATOS
    // =========================================================================

    /**
     * Obtiene una postulación para modificarla.
     *
     * @throws OperacionNoPermitidaException Si no está Registrada ni En revisión.
     */
    public Postulacion obtenerParaModificar(Usuario sesion, long id) throws SQLException {
        Postulacion p = obtenerDetalle(sesion, id);
        if (!p.getEstado().admiteModificarDatos()) {
            throw new OperacionNoPermitidaException(MSG_NO_MODIFICABLE);
        }
        return p;
    }

    public Map<Integer, String> listarDepartamentos(Usuario sesion) throws SQLException {
        return proxy.listarDepartamentos(sesion);
    }

    public Map<Integer, String> listarSedes(Usuario sesion) throws SQLException {
        return proxy.listarSedes(sesion);
    }

    /**
     * Busca el tutor que pasará a ser el tutor principal.
     *
     * @return Identificador del tutor.
     * @throws DatoInvalidoException Si no existe o ya es el co-tutor de la postulación.
     */
    public long resolverTutorPrincipal(Usuario sesion, Postulacion p, String correo) throws SQLException {
        Long id = proxy.buscarTutorPorCorreo(sesion, correo.trim());
        if (id == null) {
            throw new DatoInvalidoException(MSG_TUTOR_INEXISTENTE);
        }
        if (id.equals(p.getIdCoTutor())) {
            throw new DatoInvalidoException(MSG_TUTOR_ES_COTUTOR);
        }
        return id;
    }

    /**
     * Guarda los datos editados y, si se indica, el nuevo tutor principal.
     *
     * @param idTutorPrincipal Nuevo tutor principal, o {@code null} si no cambia.
     * @throws DatoInvalidoException         Si algún dato no es válido.
     * @throws OperacionNoPermitidaException Si la postulación dejó de ser modificable.
     */
    public void guardarCambios(Usuario sesion, Postulacion p, Long idTutorPrincipal) throws SQLException {
        validarTexto("Nombre del proyecto", p.getNomProyecto(), 150);
        validarTexto("Línea de investigación", p.getLinInvestigacion(), 100);
        validarTexto("Grupo de investigación", p.getGruInvestigacion(), 100);
        if (p.getCanMeses() <= 0) {
            throw new DatoInvalidoException(MSG_MESES);
        }
        if (!proxy.actualizarDatos(sesion, p, idTutorPrincipal)) {
            throw new OperacionNoPermitidaException(MSG_NO_MODIFICABLE);
        }
    }

    // =========================================================================
    // 3. CAMBIO DE ESTADO
    // =========================================================================

    /**
     * Obtiene una postulación para cambiar su estado.
     *
     * @throws OperacionNoPermitidaException Si está en un estado final.
     */
    public Postulacion obtenerParaCambiarEstado(Usuario sesion, long id) throws SQLException {
        Postulacion p = obtenerDetalle(sesion, id);
        if (p.getEstado().esFinal()) {
            throw new OperacionNoPermitidaException(MSG_ESTADO_FINAL);
        }
        return p;
    }

    /**
     * Cambia el estado de una postulación a uno de los permitidos desde su estado actual.
     * "En evaluación" y "Evaluada" nunca se aceptan: los asigna el sistema.
     *
     * @throws OperacionNoPermitidaException Si el estado es final, la transición no está
     *                                       permitida o el estado cambió en otra sesión.
     */
    public void cambiarEstado(Usuario sesion, long id, EstadoPostulacion nuevo) throws SQLException {
        Postulacion p = obtenerParaCambiarEstado(sesion, id);
        EstadoPostulacion actual = p.getEstado();
        if (!actual.transicionesManuales().contains(nuevo)) {
            throw new OperacionNoPermitidaException("Opción inválida.");
        }
        if (!proxy.cambiarEstado(sesion, id, actual, nuevo)) {
            throw new OperacionNoPermitidaException(
                    "El estado de la postulación cambió mientras se editaba. Volvé a intentarlo.");
        }
    }

    // =========================================================================
    // VALIDACIONES DE DATOS (también las usa el menú al pedir cada dato)
    // =========================================================================

    /** @throws DatoInvalidoException Si el texto no es una fecha válida dd/mm/aaaa. */
    public static LocalDate parsearFecha(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new DatoInvalidoException(MSG_FECHA);
        }
    }

    /** @throws DatoInvalidoException Si la fecha de inicio es posterior a la de fin. */
    public static void validarRango(LocalDate inicio, LocalDate fin) {
        if (inicio.isAfter(fin)) {
            throw new DatoInvalidoException(MSG_RANGO);
        }
    }

    /** @throws DatoInvalidoException Si el texto no es un identificador numérico. */
    public static long parsearId(String texto) {
        try {
            return Long.parseLong(texto.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            throw new DatoInvalidoException(MSG_NO_ENCONTRADA);
        }
    }

    /** @throws DatoInvalidoException Si no es un entero mayor que 0. */
    public static int validarMeses(String texto) {
        try {
            int meses = Integer.parseInt(texto.trim());
            if (meses > 0) {
                return meses;
            }
        } catch (NumberFormatException | NullPointerException ex) {
            // se informa abajo con el mismo mensaje
        }
        throw new DatoInvalidoException(MSG_MESES);
    }

    /** @throws DatoInvalidoException Si el texto está vacío o supera el máximo. */
    public static String validarTexto(String campo, String valor, int maximo) {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty() || texto.length() > maximo) {
            throw new DatoInvalidoException(campo + " no es válido: debe tener entre 1 y " + maximo + " caracteres.");
        }
        return texto;
    }
}
