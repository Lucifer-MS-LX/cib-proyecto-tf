package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import dao.DAOFactory;
import entidades.ReporteLibroPrestadoDTO;
import entidades.ReportePrestamoPeriodoDTO;
import entidades.Usuario;
import interfaces.ReporteInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.CsvUtil;
import util.ValidadorUtil;

/**
 * Controlador de los dos casos de uso de reporte consolidados (exclusivo ADMINISTRADOR):
 * - type=periodo     / periodoCsv -> Reporte 1: Prestamos por periodo.
 * - type=libros      / librosCsv  -> Reporte 2: Libros mas prestados.
 */
public class ReporteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA_PERIODO = "/WEB-INF/views/reporte-prestamos-periodo.jsp";
    private static final String VISTA_LIBROS = "/WEB-INF/views/reporte-libros-prestados.jsp";
    private static final DateTimeFormatter FORMATO_EMISION = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final int DIAS_POR_DEFECTO = 30;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = ValidadorUtil.limpiar(request.getParameter("type"));
        if (type.isEmpty()) {
            type = "periodo";
        }

        switch (type) {
            case "periodoCsv" -> exportarPeriodoCsv(request, response);
            case "libros" -> mostrarLibrosMasPrestados(request, response);
            case "librosCsv" -> exportarLibrosCsv(request, response);
            case "periodo" -> mostrarPrestamosPorPeriodo(request, response);
            default -> mostrarPrestamosPorPeriodo(request, response);
        }
    }

    private void mostrarPrestamosPorPeriodo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        LocalDate[] rango = resolverRangoFechas(request, errores);
        LocalDate desde = rango[0];
        LocalDate hasta = rango[1];

        List<ReportePrestamoPeriodoDTO> filas = new ArrayList<>();
        int sumPrestamos = 0;
        int sumEjemplares = 0;
        int sumActivos = 0;
        int sumParciales = 0;
        int sumDevueltos = 0;
        int sumAnulados = 0;
        int sumVencidos = 0;

        if (errores.isEmpty()) {
            ReporteInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getReporte();
            filas = dao.generarPrestamosPorPeriodo(desde, hasta);
            for (ReportePrestamoPeriodoDTO f : filas) {
                sumPrestamos += f.getTotalPrestamos();
                sumEjemplares += f.getTotalEjemplares();
                sumActivos += f.getActivos();
                sumParciales += f.getParciales();
                sumDevueltos += f.getDevueltos();
                sumAnulados += f.getAnulados();
                sumVencidos += f.getVencidos();
            }
        } else {
            request.setAttribute("errores", errores);
        }

        request.setAttribute("filasReporte", filas);
        request.setAttribute("sumPrestamos", sumPrestamos);
        request.setAttribute("sumEjemplares", sumEjemplares);
        request.setAttribute("sumActivos", sumActivos);
        request.setAttribute("sumParciales", sumParciales);
        request.setAttribute("sumDevueltos", sumDevueltos);
        request.setAttribute("sumAnulados", sumAnulados);
        request.setAttribute("sumVencidos", sumVencidos);
        poblarMetadatosReporte(request, desde, hasta, "reporte-periodo", "Reporte: Prestamos por Periodo");
        request.getRequestDispatcher(VISTA_PERIODO).forward(request, response);
    }

    private void exportarPeriodoCsv(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        LocalDate[] rango = resolverRangoFechas(request, errores);
        if (!errores.isEmpty()) {
            mostrarPrestamosPorPeriodo(request, response);
            return;
        }
        LocalDate desde = rango[0];
        LocalDate hasta = rango[1];

        ReporteInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getReporte();
        List<ReportePrestamoPeriodoDTO> filas = dao.generarPrestamosPorPeriodo(desde, hasta);

        String nombreArchivo = "reporte_prestamos_periodo_" + desde + "_a_" + hasta + ".csv";
        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");

        PrintWriter out = response.getWriter();
        out.write('\uFEFF'); // BOM UTF-8 para tildes correctas en Excel
        out.write(CsvUtil.fila("Fecha Prestamo", "Total Prestamos", "Total Ejemplares",
                "Activos", "Parciales", "Devueltos", "Anulados", "Vencidos (calculado)"));

        int totP = 0, totE = 0, totA = 0, totPa = 0, totD = 0, totAn = 0, totV = 0;
        for (ReportePrestamoPeriodoDTO f : filas) {
            out.write(CsvUtil.fila(
                    f.getFechaPrestamo(),
                    f.getTotalPrestamos(),
                    f.getTotalEjemplares(),
                    f.getActivos(),
                    f.getParciales(),
                    f.getDevueltos(),
                    f.getAnulados(),
                    f.getVencidos()
            ));
            totP += f.getTotalPrestamos();
            totE += f.getTotalEjemplares();
            totA += f.getActivos();
            totPa += f.getParciales();
            totD += f.getDevueltos();
            totAn += f.getAnulados();
            totV += f.getVencidos();
        }
        out.write(CsvUtil.fila("TOTAL PERIODO", totP, totE, totA, totPa, totD, totAn, totV));
        out.flush();
    }

    private void mostrarLibrosMasPrestados(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        LocalDate[] rango = resolverRangoFechas(request, errores);
        LocalDate desde = rango[0];
        LocalDate hasta = rango[1];

        List<ReporteLibroPrestadoDTO> filas = new ArrayList<>();
        int sumEjemplares = 0;
        int sumActuales = 0;
        int sumDevueltos = 0;

        if (errores.isEmpty()) {
            ReporteInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getReporte();
            filas = dao.generarLibrosMasPrestados(desde, hasta);
            for (ReporteLibroPrestadoDTO f : filas) {
                sumEjemplares += f.getTotalEjemplaresPrestados();
                sumActuales += f.getActualmentePrestados();
                sumDevueltos += f.getDevueltos();
            }
        } else {
            request.setAttribute("errores", errores);
        }

        request.setAttribute("filasReporte", filas);
        request.setAttribute("sumTitulos", filas.size());
        request.setAttribute("sumEjemplares", sumEjemplares);
        request.setAttribute("sumActuales", sumActuales);
        request.setAttribute("sumDevueltos", sumDevueltos);
        poblarMetadatosReporte(request, desde, hasta, "reporte-libros", "Reporte: Libros Mas Prestados");
        request.getRequestDispatcher(VISTA_LIBROS).forward(request, response);
    }

    private void exportarLibrosCsv(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        LocalDate[] rango = resolverRangoFechas(request, errores);
        if (!errores.isEmpty()) {
            mostrarLibrosMasPrestados(request, response);
            return;
        }
        LocalDate desde = rango[0];
        LocalDate hasta = rango[1];

        ReporteInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getReporte();
        List<ReporteLibroPrestadoDTO> filas = dao.generarLibrosMasPrestados(desde, hasta);

        String nombreArchivo = "reporte_libros_mas_prestados_" + desde + "_a_" + hasta + ".csv";
        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");

        PrintWriter out = response.getWriter();
        out.write('\uFEFF');
        out.write(CsvUtil.fila("Ranking", "ISBN", "Titulo", "Autor", "Categoria",
                "Ejemplares Prestados", "Actualmente Prestados", "Devueltos"));

        int totEj = 0, totAct = 0, totDev = 0;
        for (int i = 0; i < filas.size(); i++) {
            ReporteLibroPrestadoDTO f = filas.get(i);
            out.write(CsvUtil.fila(
                    i + 1,
                    f.getIsbn(),
                    f.getTitulo(),
                    f.getAutor(),
                    f.getCategoriaNombre(),
                    f.getTotalEjemplaresPrestados(),
                    f.getActualmentePrestados(),
                    f.getDevueltos()
            ));
            totEj += f.getTotalEjemplaresPrestados();
            totAct += f.getActualmentePrestados();
            totDev += f.getDevueltos();
        }
        out.write(CsvUtil.fila("", "", "TOTAL PERIODO", "", "", totEj, totAct, totDev));
        out.flush();
    }

    private LocalDate[] resolverRangoFechas(HttpServletRequest request, List<String> errores) {
        LocalDate hoy = LocalDate.now();
        LocalDate defaultDesde = hoy.minusDays(DIAS_POR_DEFECTO);

        String desdeParam = ValidadorUtil.limpiar(request.getParameter("desde"));
        String hastaParam = ValidadorUtil.limpiar(request.getParameter("hasta"));

        LocalDate desde = defaultDesde;
        LocalDate hasta = hoy;

        if (!desdeParam.isEmpty()) {
            try {
                desde = LocalDate.parse(desdeParam);
            } catch (DateTimeParseException e) {
                errores.add("El formato de la fecha 'Desde' no es valido.");
            }
        }
        if (!hastaParam.isEmpty()) {
            try {
                hasta = LocalDate.parse(hastaParam);
            } catch (DateTimeParseException e) {
                errores.add("El formato de la fecha 'Hasta' no es valido.");
            }
        }
        if (errores.isEmpty() && desde.isAfter(hasta)) {
            errores.add("La fecha 'Desde' (" + desde + ") no puede ser posterior a la fecha 'Hasta' (" + hasta + ").");
        }
        return new LocalDate[]{desde, hasta};
    }

    private void poblarMetadatosReporte(HttpServletRequest request, LocalDate desde, LocalDate hasta,
                                        String moduloActivo, String tituloPagina) {
        HttpSession session = request.getSession(false);
        Usuario u = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
        String emisor = (u != null) ? u.getNombreCompleto() + " (" + u.getEmail() + ")" : "-";

        request.setAttribute("fechaDesde", desde.toString());
        request.setAttribute("fechaHasta", hasta.toString());
        request.setAttribute("fechaEmision", LocalDateTime.now().format(FORMATO_EMISION));
        request.setAttribute("usuarioEmisor", emisor);
        request.setAttribute("moduloActivo", moduloActivo);
        request.setAttribute("tituloPagina", tituloPagina);
    }
}
