// comento mientras no haya organización de carpetas
// package utec.secu.seguridad;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Clase de servicio responsable del cifrado y hashing SHA-256 de contraseñas.
 * Desacopla la seguridad algorítmica de los DAO y la interfaz de consola.
 *
 * @author Grupo 10 - ANGLO Deploy
 * @version 1.0
 */
public class ServicioCifrado {

    private static final String ALGORITMO_HASH = "SHA-256";

    private ServicioCifrado() {
        throw new UnsupportedOperationException("Clase de utilidades; no instanciable.");
    }

    public static String hashPassword(String textoPlano) {
        if (textoPlano == null || textoPlano.isBlank()) {
            throw new IllegalArgumentException("El texto a cifrar no puede ser nulo ni estar vacío.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO_HASH);
            byte[] hashBytes = digest.digest(textoPlano.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Error crítico: Algoritmo " + ALGORITMO_HASH + " no disponible en la JVM.", e);
        }
    }

    public static boolean verificarPassword(String textoPlano, String hashEsperado) {
        if (textoPlano == null || hashEsperado == null) {
            return false;
        }
        String hashGenerado = hashPassword(textoPlano);
        return hashGenerado.equalsIgnoreCase(hashEsperado);
    }
}