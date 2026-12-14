package servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import dao.DAOFactory;
import entidades.Categoria;
import entidades.Libro;
import entidades.Prestamo;
import interfaces.CategoriaInterface;
import interfaces.ConsultaInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.ValidadorUtil;

/**
 * Controlador de los dos casos de uso de consulta independientes (solo lectura):
 * - type=catalogo  -> Consulta 1: Catalogo y disponibilidad de libros.
 * - type=prestamos -> Consulta 2: Historial de prestamos y devoluciones.
 */
public class ConsultaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_CATALOGO = "/WEB-INF/views/consulta-catalogo.jsp";
    private static final String VISTA_PRESTAMOS = "/WEB-INF/views/consulta-prestamos.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = ValidadorUtil.limpiar(request.getParameter("type"));
        if (type.isEmpty()) {
            type = "catalogo";
        }

        switch (type) {
            case "prestamos" -> consultarPrestamos(request, response);
            case "catalogo" -> consultarCatalogo(request, response);
            default -> consultarCatalogo(request, response);
        }
    }

    private void consultarCatalogo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String titulo = ValidadorUtil.limpiar(request.getParameter("titulo"));
        String autor = ValidadorUtil.limpiar(request.getParameter("autor"));
        String isbn = ValidadorUtil.limpiar(request.getParameter("isbn"));
        Integer categoriaId = ValidadorUtil.parsearEntero(request.getParameter("categoriaId"));
        String disponibilidad = ValidadorUtil.limpiar(request.getParameter("disponibilidad"));

        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        ConsultaInterface consultaDao = factory.getConsulta();
        CategoriaInterface categoriaDao = factory.getCategoria();

        List<Libro> resultados = consultaDao.consultarCatalogo(titulo, autor, isbn, categoriaId, disponibilidad);
        List<Categoria> categorias = categoriaDao.listar(null, null);

        int totalEjemplares = 0;
        int totalDisponibles = 0;
        for (Libro l : resultados) {
            totalEjemplares += l.getStockTotal();
            totalDisponibles += l.getStockDisponible();
        }

        request.setAttribute("listaLibros", resultados);
        request.setAttribute("categorias", categorias);
        request.setAttribute("totalEjemplares", totalEjemplares);
        request.setAttribute("totalDisponibles", totalDisponibles);
        request.setAttribute("filtroTitulo", titulo);
        request.setAttribute("filtroAutor", autor);
        request.setAttribute("filtroIsbn", isbn);
        request.setAttribute("filtroCategoriaId", categoriaId);
        request.setAttribute("filtroDisponibilidad", disponibilidad);
        request.setAttribute("moduloActivo", "consulta-catalogo");
        request.setAttribute("tituloPagina", "Consulta de Catalogo y Disponibilidad");
        request.getRequestDispatcher(VISTA_CATALOGO).forward(request, response);
    }

    private void consultarPrestamos(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = ValidadorUtil.limpiar(request.getParameter("codigo"));
        String lector = ValidadorUtil.limpiar(request.getParameter("lector"));
        String desdeParam = ValidadorUtil.limpiar(request.getParameter("desde"));
        String hastaParam = ValidadorUtil.limpiar(request.getParameter("hasta"));
        String estado = ValidadorUtil.limpiar(request.getParameter("estado")).toUpperCase();

        List<String> errores = new ArrayList<>();
        LocalDate fechaDesde = null;
        LocalDate fechaHasta = null;

        if (!desdeParam.isEmpty()) {
            try {
                fechaDesde = LocalDate.parse(desdeParam);
            } catch (DateTimeParseException e) {
                errores.add("El formato de la fecha 'Desde' no es valido.");
            }
        }
        if (!hastaParam.isEmpty()) {
            try {
                fechaHasta = LocalDate.parse(hastaParam);
            } catch (DateTimeParseException e) {
                errores.add("El formato de la fecha 'Hasta' no es valido.");
            }
        }
        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            errores.add("La fecha 'Desde' no puede ser posterior a la fecha 'Hasta'.");
        }

        List<Prestamo> resultados = new ArrayList<>();
        if (errores.isEmpty()) {
            ConsultaInterface consultaDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getConsulta();
            resultados = consultaDao.consultarHistorialPrestamos(codigo, lector, fechaDesde, fechaHasta, estado);
        } else {
            request.setAttribute("errores", errores);
        }

        request.setAttribute("listaPrestamos", resultados);
        request.setAttribute("filtroCodigo", codigo);
        request.setAttribute("filtroLector", lector);
        request.setAttribute("filtroDesde", desdeParam);
        request.setAttribute("filtroHasta", hastaParam);
        request.setAttribute("filtroEstado", estado);
        request.setAttribute("moduloActivo", "consulta-prestamos");
        request.setAttribute("tituloPagina", "Consulta de Historial de Prestamos");
        request.getRequestDispatcher(VISTA_PRESTAMOS).forward(request, response);
    }
}
