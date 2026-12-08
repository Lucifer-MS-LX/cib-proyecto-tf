package servlet;

import java.io.IOException;

import dao.DAOFactory;
import entidades.Usuario;
import interfaces.LoginInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.CsrfUtil;
import util.FlashUtil;
import util.PasswordUtil;
import util.ValidadorUtil;

/**
 * Controlador de autenticacion (login y logout exclusivamente por POST).
 */
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_LOGIN = "/WEB-INF/views/login.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession existente = request.getSession(false);
        if (existente != null && existente.getAttribute("usuario") != null) {
            response.sendRedirect(request.getContextPath() + "/DashboardServlet");
            return;
        }

        HttpSession session = request.getSession(true);
        CsrfUtil.obtenerOGenerar(session);

        if ("1".equals(request.getParameter("expired"))) {
            request.setAttribute("mensajeInfo", "Su sesion expiro por inactividad. Inicie sesion nuevamente.");
        } else if ("logout".equals(request.getParameter("msg"))) {
            request.setAttribute("mensajeExito", "Ha cerrado sesion correctamente.");
        }

        request.getRequestDispatcher(VISTA_LOGIN).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = ValidadorUtil.limpiar(request.getParameter("type"));
        if ("logout".equalsIgnoreCase(type)) {
            procesarLogout(request, response);
            return;
        }
        procesarLogin(request, response);
    }

    private void procesarLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = ValidadorUtil.limpiar(request.getParameter("email"));
        String password = request.getParameter("password");

        if (!CsrfUtil.esValido(request)) {
            HttpSession session = request.getSession(true);
            CsrfUtil.rotar(session);
            request.setAttribute("emailIngresado", email);
            request.setAttribute("mensajeError", "La sesion del formulario expiro. Intente iniciar sesion nuevamente.");
            request.getRequestDispatcher(VISTA_LOGIN).forward(request, response);
            return;
        }

        if (ValidadorUtil.estaVacio(email) || password == null || password.isEmpty()) {
            request.setAttribute("emailIngresado", email);
            request.setAttribute("mensajeError", "Ingrese su correo electronico y contraseña.");
            request.getRequestDispatcher(VISTA_LOGIN).forward(request, response);
            return;
        }

        if (!ValidadorUtil.esEmailValido(email)) {
            request.setAttribute("emailIngresado", email);
            request.setAttribute("mensajeError", "El formato del correo electronico no es valido.");
            request.getRequestDispatcher(VISTA_LOGIN).forward(request, response);
            return;
        }

        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        LoginInterface loginDao = factory.getLogin();
        Usuario usuario = loginDao.buscarPorEmail(email);

        boolean autenticado = usuario != null
                && usuario.isActivo()
                && PasswordUtil.verificar(password, usuario.getPasswordHash());

        if (!autenticado) {
            request.setAttribute("emailIngresado", email);
            request.setAttribute("mensajeError", "Credenciales incorrectas o cuenta inactiva.");
            request.getRequestDispatcher(VISTA_LOGIN).forward(request, response);
            return;
        }

        loginDao.actualizarUltimoAcceso(usuario.getIdUsuario());
        usuario.limpiarCredenciales();

        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("usuario", usuario);
        session.setAttribute("rol", usuario.getRolNombre());
        CsrfUtil.rotar(session);

        FlashUtil.ponerExito(request, "Bienvenido(a), " + usuario.getNombreCompleto() + ".");
        response.sendRedirect(request.getContextPath() + "/DashboardServlet");
    }

    private void procesarLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            if (!CsrfUtil.esValido(request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("mensajeError", "Token de seguridad CSRF invalido al cerrar sesion.");
                request.getRequestDispatcher("/WEB-INF/views/acceso-denegado.jsp").forward(request, response);
                return;
            }
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/LoginServlet?msg=logout");
    }
}
