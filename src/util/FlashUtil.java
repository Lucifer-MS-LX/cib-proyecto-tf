package util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Mensajes flash de un solo uso almacenados en HttpSession para acompanar
 * el patron Post-Redirect-Get (PRG) sin exponer textos por querystring.
 */
public final class FlashUtil {

    public static final String ATTR_EXITO = "flashExito";
    public static final String ATTR_ERROR = "flashError";

    private FlashUtil() {
    }

    public static void ponerExito(HttpServletRequest request, String mensaje) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(ATTR_EXITO, mensaje);
        }
    }

    public static void ponerError(HttpServletRequest request, String mensaje) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(ATTR_ERROR, mensaje);
        }
    }

    /**
     * Traslada los mensajes flash de la sesion al request y los elimina de la sesion.
     */
    public static void consumirARequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object exito = session.getAttribute(ATTR_EXITO);
        if (exito != null) {
            request.setAttribute(ATTR_EXITO, exito);
            session.removeAttribute(ATTR_EXITO);
        }
        Object error = session.getAttribute(ATTR_ERROR);
        if (error != null) {
            request.setAttribute(ATTR_ERROR, error);
            session.removeAttribute(ATTR_ERROR);
        }
    }
}
