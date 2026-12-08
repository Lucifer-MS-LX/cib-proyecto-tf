package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Generacion y validacion de token CSRF sincronizador por HttpSession.
 */
public final class CsrfUtil {

    public static final String SESSION_ATTR = "csrfToken";
    public static final String PARAM_NAME = "csrfToken";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {
    }

    public static String obtenerOGenerar(HttpSession session) {
        String token = (String) session.getAttribute(SESSION_ATTR);
        if (token == null || token.isEmpty()) {
            token = generarNuevoToken();
            session.setAttribute(SESSION_ATTR, token);
        }
        return token;
    }

    public static String rotar(HttpSession session) {
        String token = generarNuevoToken();
        session.setAttribute(SESSION_ATTR, token);
        return token;
    }

    public static boolean esValido(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String esperado = (String) session.getAttribute(SESSION_ATTR);
        String recibido = request.getHeader(HEADER_NAME);
        if (recibido == null || recibido.isEmpty()) {
            recibido = request.getParameter(PARAM_NAME);
        }
        if (esperado == null || esperado.isEmpty() || recibido == null || recibido.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                recibido.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String generarNuevoToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
