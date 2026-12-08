package servlet;

import java.io.IOException;
import java.util.List;

import dao.DAOFactory;
import entidades.DashboardKpiDTO;
import entidades.Libro;
import entidades.Prestamo;
import entidades.Rol;
import interfaces.DashboardInterface;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import listeners.AppContextListener;
import util.FlashUtil;

/**
 * Controlador del Dashboard administrativo/operativo.
 * Obtiene KPIs y listados reales desde MySQL 8 mediante DAOFactory y
 * expone metricas diferenciadas de sesiones HTTP y usuarios autenticados al Administrador.
 */
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_HOME = "/WEB-INF/views/home.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.consumirARequest(request);

        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        DashboardInterface dashboardDao = factory.getDashboard();

        DashboardKpiDTO kpis = dashboardDao.obtenerKpis();
        List<Libro> librosStockCritico = dashboardDao.listarLibrosStockCritico(5);
        List<Prestamo> prestamosRecientes = dashboardDao.listarPrestamosRecientes(5);

        request.setAttribute("kpis", kpis);
        request.setAttribute("librosStockCritico", librosStockCritico);
        request.setAttribute("prestamosRecientes", prestamosRecientes);

        HttpSession session = request.getSession(false);
        String rol = (session != null) ? (String) session.getAttribute("rol") : null;
        if (Rol.ADMINISTRADOR.equals(rol)) {
            ServletContext ctx = getServletContext();
            request.setAttribute("sesionesHttpActivas", AppContextListener.obtenerSesionesHttpActivas(ctx));
            request.setAttribute("usuariosAutenticados", AppContextListener.obtenerUsuariosAutenticados(ctx));
            request.setAttribute("inicioAplicacion", AppContextListener.obtenerInicioAplicacion(ctx));
        }

        request.setAttribute("moduloActivo", "dashboard");
        request.setAttribute("tituloPagina", "Panel Principal");
        request.getRequestDispatcher(VISTA_HOME).forward(request, response);
    }
}
