package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilidad criptografica para hashing y verificacion de contraseñas locales
 * mediante PBKDF2WithHmacSHA256 con salt aleatorio individual y comparacion
 * en tiempo constante (estandar JDK 21 LTS, sin dependencias externas).
 *
 * Formato almacenado:
 * pbkdf2_sha256$<iteraciones>$<saltBase64>$<hashBase64>
 */
public final class PasswordUtil {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIJO = "pbkdf2_sha256";
    private static final int ITERACIONES = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Genera un hash PBKDF2WithHmacSHA256 con salt aleatorio individual.
     */
    public static String generarHash(String passwordPlano) {
        if (passwordPlano == null || passwordPlano.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede ser nula ni vacia.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = derivar(passwordPlano.toCharArray(), salt, ITERACIONES, HASH_BITS);
        return PREFIJO + "$" + ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifica una contraseña en texto plano contra un hash almacenado usando
     * comparacion en tiempo constante.
     */
    public static boolean verificar(String passwordPlano, String hashAlmacenado) {
        if (passwordPlano == null || passwordPlano.isEmpty() || hashAlmacenado == null || hashAlmacenado.isEmpty()) {
            return false;
        }
        String[] partes = hashAlmacenado.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])) {
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(partes[1]);
            if (iteraciones <= 0) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[3]);
            if (salt.length == 0 || hashEsperado.length == 0) {
                return false;
            }
            byte[] hashCalculado = derivar(passwordPlano.toCharArray(), salt, iteraciones, hashEsperado.length * 8);
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(char[] password, byte[] salt, int iteraciones, int bits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iteraciones, bits);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo derivar el hash PBKDF2.", e);
        } finally {
            spec.clearPassword();
        }
    }

    /**
     * Utilidad CLI para generar hashes PBKDF2 durante la preparacion de datos semilla.
     * Uso: java -cp WEB-INF/classes util.PasswordUtil <password1> [password2 ...]
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: java -cp WEB-INF/classes util.PasswordUtil <password1> [password2 ...]");
            return;
        }
        for (int i = 0; i < args.length; i++) {
            String hash = generarHash(args[i]);
            boolean ok = verificar(args[i], hash);
            System.out.println("[" + (i + 1) + "] verificado=" + ok + " | " + hash);
        }
    }
}
