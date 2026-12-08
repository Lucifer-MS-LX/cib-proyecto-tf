package listeners;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * Listener de ciclo de vida de la aplicacion web.
 * Inicializa contadores diferenciados para sesiones HTTP activas y
 * usuarios autenticados, junto con la fecha/hora de arranque del servidor.
 */
public class AppContextListener implements ServletContextListener {

    public static final String ATTR_SESIONES_HTTP_ACTIVAS = "sesionesHttpActivas";
    public static final String ATTR_SESIONES_AUTENTICADAS = "sesionesAutenticadas";
    public static final String ATTR_INICIO_APP = "inicioAplicacion";

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        String inicio = LocalDateTime.now().format(FORMATO_FECHA);
        ctx.setAttribute(ATTR_SESIONES_HTTP_ACTIVAS, new AtomicInteger(0));
        ctx.setAttribute(ATTR_SESIONES_AUTENTICADAS, ConcurrentHashMap.<String>newKeySet());
        ctx.setAttribute(ATTR_INICIO_APP, inicio);
        ctx.log("[AppContextListener] BiblioSystem iniciado correctamente el " + inicio);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        int httpActivas = obtenerSesionesHttpActivas(ctx);
        int autenticados = obtenerUsuariosAutenticados(ctx);
        ctx.log("[AppContextListener] BiblioSystem detenido. Sesiones HTTP=" + httpActivas
                + ", Usuarios autenticados=" + autenticados);
    }

    public static int obtenerSesionesHttpActivas(ServletContext ctx) {
        if (ctx == null) {
            return 0;
        }
        AtomicInteger contador = (AtomicInteger) ctx.getAttribute(ATTR_SESIONES_HTTP_ACTIVAS);
        return (contador != null) ? contador.get() : 0;
    }

    @SuppressWarnings("unchecked")
    public static int obtenerUsuariosAutenticados(ServletContext ctx) {
        if (ctx == null) {
            return 0;
        }
        Set<String> set = (Set<String>) ctx.getAttribute(ATTR_SESIONES_AUTENTICADAS);
        return (set != null) ? set.size() : 0;
    }

    public static String obtenerInicioAplicacion(ServletContext ctx) {
        if (ctx == null) {
            return "-";
        }
        Object valor = ctx.getAttribute(ATTR_INICIO_APP);
        return (valor != null) ? String.valueOf(valor) : "-";
    }
}
