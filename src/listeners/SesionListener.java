package listeners;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionIdListener;
import jakarta.servlet.http.HttpSessionListener;

/**
 * Listener de sesiones HTTP que diferencia con precision:
 * 1) Sesiones HTTP activas (creadas por el contenedor Tomcat, autenticadas o no).
 * 2) Usuarios autenticados (sesiones que poseen el atributo "usuario" valido).
 *
 * Implementa HttpSessionIdListener para mantener consistencia al invocar
 * request.changeSessionId() durante la autenticacion.
 * En los logs solo se escribe una huella SHA-256 truncada para nunca exponer JSESSIONID.
 */
public class SesionListener implements HttpSessionListener, HttpSessionAttributeListener, HttpSessionIdListener {

    public static final String ATTR_USUARIO = "usuario";

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        ServletContext ctx = session.getServletContext();
        AtomicInteger contador = (AtomicInteger) ctx.getAttribute(AppContextListener.ATTR_SESIONES_HTTP_ACTIVAS);
        if (contador != null) {
            int total = contador.incrementAndGet();
            ctx.log("[SesionListener] Sesion HTTP creada (" + huellaSesion(session.getId())
                    + "). Sesiones HTTP activas=" + total
                    + ", Usuarios autenticados=" + AppContextListener.obtenerUsuariosAutenticados(ctx));
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        ServletContext ctx = session.getServletContext();
        AtomicInteger contador = (AtomicInteger) ctx.getAttribute(AppContextListener.ATTR_SESIONES_HTTP_ACTIVAS);
        int totalHttp = (contador != null) ? contador.updateAndGet(v -> Math.max(0, v - 1)) : 0;

        Set<String> autenticadas = obtenerSetAutenticadas(ctx);
        if (autenticadas != null) {
            autenticadas.remove(session.getId());
        }

        ctx.log("[SesionListener] Sesion HTTP destruida (" + huellaSesion(session.getId())
                + "). Sesiones HTTP activas=" + totalHttp
                + ", Usuarios autenticados=" + AppContextListener.obtenerUsuariosAutenticados(ctx));
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if (ATTR_USUARIO.equals(event.getName()) && event.getValue() != null) {
            HttpSession session = event.getSession();
            ServletContext ctx = session.getServletContext();
            Set<String> autenticadas = obtenerSetAutenticadas(ctx);
            if (autenticadas != null) {
                autenticadas.add(session.getId());
                ctx.log("[SesionListener] Usuario autenticado en sesion " + huellaSesion(session.getId())
                        + ". Usuarios autenticados=" + autenticadas.size());
            }
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if (ATTR_USUARIO.equals(event.getName())) {
            HttpSession session = event.getSession();
            ServletContext ctx = session.getServletContext();
            Set<String> autenticadas = obtenerSetAutenticadas(ctx);
            if (autenticadas != null) {
                autenticadas.remove(session.getId());
                ctx.log("[SesionListener] Usuario desvinculado de sesion " + huellaSesion(session.getId())
                        + ". Usuarios autenticados=" + autenticadas.size());
            }
        }
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent event) {
        if (ATTR_USUARIO.equals(event.getName())) {
            HttpSession session = event.getSession();
            ServletContext ctx = session.getServletContext();
            Set<String> autenticadas = obtenerSetAutenticadas(ctx);
            if (autenticadas != null) {
                if (session.getAttribute(ATTR_USUARIO) != null) {
                    autenticadas.add(session.getId());
                } else {
                    autenticadas.remove(session.getId());
                }
            }
        }
    }

    @Override
    public void sessionIdChanged(HttpSessionEvent event, String oldSessionId) {
        HttpSession session = event.getSession();
        ServletContext ctx = session.getServletContext();
        Set<String> autenticadas = obtenerSetAutenticadas(ctx);
        if (autenticadas != null && autenticadas.remove(oldSessionId)) {
            autenticadas.add(session.getId());
            ctx.log("[SesionListener] ID de sesion rotado (" + huellaSesion(oldSessionId)
                    + " -> " + huellaSesion(session.getId()) + ").");
        }
    }

    @SuppressWarnings("unchecked")
    private Set<String> obtenerSetAutenticadas(ServletContext ctx) {
        if (ctx == null) {
            return null;
        }
        return (Set<String>) ctx.getAttribute(AppContextListener.ATTR_SESIONES_AUTENTICADAS);
    }

    /**
     * Devuelve una huella no reversible de 8 caracteres hexadecimales para trazabilidad
     * en logs del servidor sin exponer el identificador real JSESSIONID.
     */
    private String huellaSesion(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            return "sid#desconocida";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(sessionId.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder("sid#");
            for (int i = 0; i < 4; i++) {
                hex.append(String.format("%02x", digest[i]));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return "sid#redactada";
        }
    }
}
