package filtros;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import entidades.Rol;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.CsrfUtil;

/**
 * Filtro transversal de seguridad en servidor para BiblioSystem:
 * 1. Bloquea el acceso HTTP directo a codigo fuente, credenciales, scripts SQL y archivos Git.
 * 2. Verifica sesion autenticada y maneja sesiones expiradas (302 web / 401 AJAX).
 * 3. Valida permisos por ruta y accion segun rol (ADMINISTRADOR / BIBLIOTECARIO).
 * 4. Valida token CSRF sincronizador en todas las peticiones POST autenticadas.
 * 5. Desactiva cache del navegador en recursos privados tras cierre de sesion.
 */
public class AuthFilter implements Filter {

    private static final Set<String> PREFIJOS_BLOQUEADOS = Set.of(
            "/src/", "/docs/", "/.git/", "/.idea/", "/.settings/", "/.smarttomcat/", "/out/", "/build/"
    );

    private static final Set<String> RUTAS_EXACTAS_BLOQUEADAS = Set.of(
            "/database.sql", "/readme.md", "/.gitignore", "/.git", "/src", "/docs", "/.idea", "/db.properties"
    );

    private static final Set<String> EXTENSIONES_BLOQUEADAS = Set.of(
            ".java", ".class", ".sql", ".properties", ".example", ".md", ".gitignore", ".iml", ".log"
    );

    private static final Map<String, Set<String>> PERMISOS_POR_RUTA = Map.of(
            "/DashboardServlet", Set.of(Rol.ADMINISTRADOR, Rol.BIBLIOTECARIO),
            "/CategoriaServlet", Set.of(Rol.ADMINISTRADOR),
            "/LibroServlet", Set.of(Rol.ADMINISTRADOR, Rol.BIBLIOTECARIO),
            "/LectorServlet", Set.of(Rol.ADMINISTRADOR, Rol.BIBLIOTECARIO),
            "/PrestamoServlet", Set.of(Rol.ADMINISTRADOR, Rol.BIBLIOTECARIO),
            "/ConsultaServlet", Set.of(Rol.ADMINISTRADOR, Rol.BIBLIOTECARIO),
            "/ReporteServlet", Set.of(Rol.ADMINISTRADOR)
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String ruta = obtenerRutaNormalizada(request);

        // 1. Bloqueo estricto de archivos sensibles (codigo fuente, SQL, propiedades, Git)
        if (esRecursoSensibleBloqueado(ruta)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // 2. Recursos publicos permitidos sin autenticacion
        if (esRutaPublica(ruta)) {
            chain.doFilter(request, response);
            return;
        }

        // 3. Verificacion de sesion autenticada
        HttpSession session = request.getSession(false);
        Object usuario = (session != null) ? session.getAttribute("usuario") : null;
        if (usuario == null) {
            boolean sesionExpirada = request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid();
            if (esAjax(request)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json; charset=UTF-8");
                response.getWriter().write("{\"ok\":false,\"error\":\"Sesion no valida o expirada.\"}");
            } else {
                String destino = request.getContextPath() + "/LoginServlet" + (sesionExpirada ? "?expired=1" : "");
                response.sendRedirect(destino);
            }
            return;
        }

        // 4. Autorizacion por ruta y por accion en servidor
        String rol = (String) session.getAttribute("rol");
        if (!tienePermiso(ruta, request.getParameter("type"), rol)) {
            responderProhibido(request, response, "No cuenta con permisos para ejecutar esta operacion.");
            return;
        }

        // 5. Proteccion CSRF en toda peticion POST autenticada
        if ("POST".equalsIgnoreCase(request.getMethod()) && !CsrfUtil.esValido(request)) {
            responderProhibido(request, response, "Solicitud rechazada: token de seguridad CSRF invalido o expirado.");
            return;
        }

        // 6. Evitar cache de paginas privadas al retroceder en el navegador tras logout
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }

    private String obtenerRutaNormalizada(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String ruta = (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath))
                ? uri.substring(contextPath.length())
                : uri;
        if (ruta == null || ruta.isEmpty()) {
            return "/";
        }
        return ruta;
    }

    private boolean esRecursoSensibleBloqueado(String ruta) {
        String lower = ruta.toLowerCase(Locale.ROOT);
        if (RUTAS_EXACTAS_BLOQUEADAS.contains(lower)) {
            return true;
        }
        for (String prefijo : PREFIJOS_BLOQUEADOS) {
            if (lower.startsWith(prefijo)) {
                return true;
            }
        }
        for (String ext : EXTENSIONES_BLOQUEADAS) {
            if (lower.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private boolean esRutaPublica(String ruta) {
        return "/".equals(ruta)
                || "/index.jsp".equals(ruta)
                || "/LoginServlet".equals(ruta)
                || ruta.startsWith("/assets/");
    }

    private boolean tienePermiso(String ruta, String type, String rol) {
        if (rol == null || rol.isEmpty()) {
            return false;
        }
        Set<String> rolesPermitidos = PERMISOS_POR_RUTA.get(ruta);
        if (rolesPermitidos != null && !rolesPermitidos.contains(rol)) {
            return false;
        }
        // Restriccion por accion: Bibliotecario no puede activar ni inactivar libros
        if ("/LibroServlet".equals(ruta)
                && "toggle".equalsIgnoreCase(type)
                && !Rol.ADMINISTRADOR.equals(rol)) {
            return false;
        }
        return true;
    }

    private void responderProhibido(HttpServletRequest request, HttpServletResponse response, String mensaje)
            throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        if (esAjax(request)) {
            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write("{\"ok\":false,\"error\":\"" + mensaje.replace("\"", "'") + "\"}");
        } else {
            request.setAttribute("mensajeError", mensaje);
            request.getRequestDispatcher("/WEB-INF/views/acceso-denegado.jsp").forward(request, response);
        }
    }

    private boolean esAjax(HttpServletRequest request) {
        String xrw = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(xrw)
                || (accept != null && accept.toLowerCase(Locale.ROOT).contains("application/json"));
    }
}
