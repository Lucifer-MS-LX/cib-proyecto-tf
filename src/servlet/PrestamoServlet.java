package servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dao.DAOFactory;
import entidades.Lector;
import entidades.Libro;
import entidades.Prestamo;
import entidades.PrestamoDetalle;
import entidades.Usuario;
import interfaces.LectorInterface;
import interfaces.LibroInterface;
import interfaces.PrestamoInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.FlashUtil;
import util.JsonUtil;
import util.NegocioException;
import util.ValidadorUtil;

/**
 * Controlador del caso de uso transaccional maestro-detalle: Registro de Prestamos y Devoluciones.
 * Incluye endpoints AJAX JSON para busqueda dinamica de lectores elegibles y libros disponibles.
 * Acceso habilitado para ADMINISTRADOR y BIBLIOTECARIO (validado en AuthFilter).
 *
 * Despacho por parametro "type":
 * - GET:  new (por defecto), comprobante, devoluciones, buscarLectoresAjax, buscarLibrosAjax
 * - POST: addItem, removeItem, clear, confirm, returnItems (todos con CSRF y PRG)
 */
public class PrestamoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/views/prestamos.jsp";
    private static final String VISTA_DEVOLUCIONES = "/WEB-INF/views/devoluciones.jsp";
    private static final String SESSION_BORRADOR = "prestamoBorrador";
    private static final int DIAS_PLAZO_SUGERIDO = 7;
    private static final int MAX_BUSQUEDA_AJAX = 100;
    private static final int LIMITE_RESULTADOS_AJAX = 12;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = ValidadorUtil.limpiar(request.getParameter("type"));
        if (type.isEmpty()) {
            type = "new";
        }

        if ("buscarLectoresAjax".equals(type)) {
            responderLectoresAjax(request, response);
            return;
        }
        if ("buscarLibrosAjax".equals(type)) {
            responderLibrosAjax(request, response);
            return;
        }

        FlashUtil.consumirARequest(request);

        switch (type) {
            case "comprobante" -> cargarComprobante(request, response);
            case "devoluciones" -> cargarDevoluciones(request, response);
            case "new" -> cargarVista(request, response);
            default -> cargarVista(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = ValidadorUtil.limpiar(request.getParameter("type"));
        switch (type) {
            case "addItem" -> agregarLibroADetalle(request, response);
            case "removeItem" -> quitarLibroDeDetalle(request, response);
            case "clear" -> limpiarBorrador(request, response);
            case "confirm" -> confirmarPrestamo(request, response);
            case "returnItems" -> registrarDevolucion(request, response);
            default -> response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
        }
    }

    private void cargarComprobante(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = ValidadorUtil.parsearEntero(request.getParameter("id"));
        if (id == null || id <= 0) {
            FlashUtil.ponerError(request, "Identificador de prestamo invalido.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }

        PrestamoInterface prestamoDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getPrestamo();
        Prestamo comprobante = prestamoDao.obtenerPorId(id);
        if (comprobante == null) {
            FlashUtil.ponerError(request, "El prestamo solicitado no existe.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }

        request.setAttribute("prestamoComprobante", comprobante);
        cargarVista(request, response);
    }

    private void cargarVista(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        LectorInterface lectorDao = factory.getLector();
        LibroInterface libroDao = factory.getLibro();
        PrestamoInterface prestamoDao = factory.getPrestamo();

        List<Lector> lectoresActivos = lectorDao.listar(null, Lector.ESTADO_ACTIVO);
        List<Libro> librosDisponibles = libroDao.listar(null, null, "DISPONIBLE");
        List<Prestamo> prestamosRecientes = prestamoDao.listarRecientes(10);

        Prestamo borrador = (Prestamo) request.getAttribute("prestamoForm");
        if (borrador == null) {
            borrador = obtenerOCrearBorrador(request.getSession(true));
        }

        LocalDate hoy = LocalDate.now();
        request.setAttribute("prestamoForm", borrador);
        request.setAttribute("lectoresActivos", lectoresActivos);
        request.setAttribute("librosDisponibles", librosDisponibles);
        request.setAttribute("prestamosRecientes", prestamosRecientes);
        request.setAttribute("fechaHoy", hoy);
        request.setAttribute("fechaMinVencimiento", hoy.plusDays(1));
        request.setAttribute("maxEjemplares", PrestamoInterface.MAX_EJEMPLARES_POR_PRESTAMO);
        request.setAttribute("moduloActivo", "prestamos");
        request.setAttribute("tituloPagina", "Registro de Prestamos");
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    private void agregarLibroADetalle(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(true);
        Prestamo borrador = obtenerOCrearBorrador(session);
        sincronizarCabeceraBorrador(request, borrador);

        Integer libroId = ValidadorUtil.parsearEntero(request.getParameter("libroId"));
        Integer cantidad = ValidadorUtil.parsearEntero(request.getParameter("cantidad"));

        if (libroId == null || libroId <= 0) {
            FlashUtil.ponerError(request, "Debe seleccionar un libro valido para agregar al detalle.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }
        if (cantidad == null || cantidad != 1) {
            FlashUtil.ponerError(request, "Solo se permite 1 ejemplar por titulo en cada prestamo.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }

        List<PrestamoDetalle> detalles = new ArrayList<>(borrador.getDetalles());
        if (detalles.size() >= PrestamoInterface.MAX_EJEMPLARES_POR_PRESTAMO) {
            FlashUtil.ponerError(request, "Se alcanzo el maximo de "
                    + PrestamoInterface.MAX_EJEMPLARES_POR_PRESTAMO + " ejemplares por prestamo.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }

        for (PrestamoDetalle existente : detalles) {
            if (existente.getLibroId() == libroId) {
                FlashUtil.ponerError(request, "El libro seleccionado ya figura en el detalle del prestamo.");
                response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
                return;
            }
        }

        LibroInterface libroDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLibro();
        Libro libro = libroDao.obtenerPorId(libroId);
        if (libro == null) {
            FlashUtil.ponerError(request, "El libro seleccionado no existe en el catalogo.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }
        if (!libro.isActivo()) {
            FlashUtil.ponerError(request, "El libro '" + libro.getTitulo() + "' se encuentra inactivo.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }
        if (libro.getStockDisponible() < 1) {
            FlashUtil.ponerError(request, "El libro '" + libro.getTitulo() + "' no cuenta con stock disponible.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }

        PrestamoDetalle detalle = new PrestamoDetalle();
        detalle.setLibroId(libro.getIdLibro());
        detalle.setCantidad(1);
        detalle.setEstadoDetalle(PrestamoDetalle.ESTADO_PRESTADO);
        detalle.setLibroIsbn(libro.getIsbn());
        detalle.setLibroTitulo(libro.getTitulo());
        detalle.setLibroAutor(libro.getAutor());

        detalles.add(detalle);
        borrador.setDetalles(detalles);
        borrador.setTotalEjemplares(detalles.size());
        session.setAttribute(SESSION_BORRADOR, borrador);

        FlashUtil.ponerExito(request, "Libro '" + libro.getTitulo() + "' agregado al detalle.");
        response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
    }

    private void quitarLibroDeDetalle(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(true);
        Prestamo borrador = obtenerOCrearBorrador(session);
        sincronizarCabeceraBorrador(request, borrador);

        Integer libroId = ValidadorUtil.parsearEntero(request.getParameter("libroId"));
        if (libroId == null || libroId <= 0) {
            FlashUtil.ponerError(request, "Identificador de libro invalido.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
            return;
        }

        List<PrestamoDetalle> detalles = new ArrayList<>(borrador.getDetalles());
        boolean eliminado = detalles.removeIf(d -> d.getLibroId() == libroId);
        borrador.setDetalles(detalles);
        borrador.setTotalEjemplares(detalles.size());
        session.setAttribute(SESSION_BORRADOR, borrador);

        if (eliminado) {
            FlashUtil.ponerExito(request, "Libro retirado del detalle del prestamo.");
        } else {
            FlashUtil.ponerError(request, "El libro indicado no se encontraba en el detalle.");
        }
        response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
    }

    private void limpiarBorrador(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SESSION_BORRADOR);
        }
        FlashUtil.ponerExito(request, "Borrador de prestamo limpiado.");
        response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=new");
    }

    private void confirmarPrestamo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Usuario operador = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
        if (operador == null) {
            response.sendRedirect(request.getContextPath() + "/LoginServlet");
            return;
        }

        Prestamo borrador = obtenerOCrearBorrador(session);
        List<String> errores = new ArrayList<>();

        LocalDate fechaPrestamo = LocalDate.now();
        borrador.setFechaPrestamo(fechaPrestamo);
        borrador.setUsuarioId(operador.getIdUsuario());

        Integer lectorId = ValidadorUtil.parsearEntero(request.getParameter("lectorId"));
        if (lectorId == null || lectorId <= 0) {
            borrador.setLectorId(0);
            errores.add("Debe seleccionar un lector valido.");
        } else {
            borrador.setLectorId(lectorId);
        }

        String fechaVencParam = ValidadorUtil.limpiar(request.getParameter("fechaVencimiento"));
        if (fechaVencParam.isEmpty()) {
            borrador.setFechaVencimiento(null);
            errores.add("La fecha de vencimiento es obligatoria.");
        } else {
            try {
                LocalDate fechaVencimiento = LocalDate.parse(fechaVencParam);
                borrador.setFechaVencimiento(fechaVencimiento);
                if (!fechaVencimiento.isAfter(fechaPrestamo)) {
                    errores.add("La fecha de vencimiento debe ser posterior a la fecha de prestamo ("
                            + fechaPrestamo + ").");
                }
            } catch (DateTimeParseException e) {
                borrador.setFechaVencimiento(null);
                errores.add("El formato de la fecha de vencimiento no es valido.");
            }
        }

        String observacion = ValidadorUtil.limpiar(request.getParameter("observacion"));
        if (observacion.length() > 255) {
            errores.add("La observacion no puede superar los 255 caracteres.");
        }
        borrador.setObservacion(observacion.isEmpty() ? null : observacion);

        // Construir y revalidar lineas de detalle en servidor (desde formulario o borrador en sesion)
        List<PrestamoDetalle> detallesAValidar = extraerDetallesConfirmacion(request, borrador, errores);

        if (detallesAValidar.isEmpty()) {
            errores.add("Debe agregar al menos 1 libro al detalle antes de confirmar el prestamo.");
        } else if (detallesAValidar.size() > PrestamoInterface.MAX_EJEMPLARES_POR_PRESTAMO) {
            errores.add("Solo se permiten como maximo " + PrestamoInterface.MAX_EJEMPLARES_POR_PRESTAMO
                    + " ejemplares por prestamo.");
        }

        Set<Integer> idsUnicos = new HashSet<>();
        for (PrestamoDetalle det : detallesAValidar) {
            if (det.getLibroId() <= 0) {
                errores.add("Existe un identificador de libro invalido en el detalle.");
            } else if (!idsUnicos.add(det.getLibroId())) {
                errores.add("No se puede repetir el mismo libro en el detalle del prestamo.");
            }
            if (det.getCantidad() != 1) {
                errores.add("La cantidad por cada titulo debe ser exactamente 1 ejemplar.");
            }
        }

        if (!errores.isEmpty()) {
            session.setAttribute(SESSION_BORRADOR, borrador);
            request.setAttribute("errores", errores);
            request.setAttribute("prestamoForm", borrador);
            cargarVista(request, response);
            return;
        }

        Prestamo prestamoConfirmar = new Prestamo();
        prestamoConfirmar.setLectorId(borrador.getLectorId());
        prestamoConfirmar.setUsuarioId(operador.getIdUsuario());
        prestamoConfirmar.setFechaPrestamo(fechaPrestamo);
        prestamoConfirmar.setFechaVencimiento(borrador.getFechaVencimiento());
        prestamoConfirmar.setObservacion(borrador.getObservacion());
        prestamoConfirmar.setDetalles(detallesAValidar);
        prestamoConfirmar.setTotalEjemplares(detallesAValidar.size());

        PrestamoInterface prestamoDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getPrestamo();
        synchronized (session.getId().intern()) {
            try {
                int idGenerado = prestamoDao.registrarPrestamo(prestamoConfirmar);
                session.removeAttribute(SESSION_BORRADOR);
                FlashUtil.ponerExito(request, "Prestamo " + prestamoConfirmar.getCodigoPrestamo()
                        + " registrado correctamente (" + prestamoConfirmar.getTotalEjemplares() + " ejemplar(es)).");
                response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=comprobante&id=" + idGenerado);
            } catch (NegocioException e) {
                session.setAttribute(SESSION_BORRADOR, borrador);
                errores.add(e.getMessage());
                request.setAttribute("errores", errores);
                request.setAttribute("prestamoForm", borrador);
                cargarVista(request, response);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Fase A: Devoluciones parciales y completas
    // -------------------------------------------------------------------------

    private void cargarDevoluciones(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = ValidadorUtil.limpiar(request.getParameter("q"));
        Integer idSeleccionado = ValidadorUtil.parsearEntero(request.getParameter("id"));

        PrestamoInterface prestamoDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getPrestamo();
        List<Prestamo> prestamosAbiertos = prestamoDao.listarAbiertos(q);

        Prestamo seleccionado = null;
        if (idSeleccionado != null && idSeleccionado > 0) {
            seleccionado = prestamoDao.obtenerPorId(idSeleccionado);
            if (seleccionado == null) {
                request.setAttribute(FlashUtil.ATTR_ERROR, "El prestamo solicitado no existe.");
            }
        }

        request.setAttribute("prestamosAbiertos", prestamosAbiertos);
        request.setAttribute("prestamoSeleccionado", seleccionado);
        request.setAttribute("filtroQ", q);
        request.setAttribute("moduloActivo", "devoluciones");
        request.setAttribute("tituloPagina", "Registro de Devoluciones");
        request.getRequestDispatcher(VISTA_DEVOLUCIONES).forward(request, response);
    }

    private void registrarDevolucion(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Integer idPrestamo = ValidadorUtil.parsearEntero(request.getParameter("idPrestamo"));
        if (idPrestamo == null || idPrestamo <= 0) {
            FlashUtil.ponerError(request, "Identificador de prestamo invalido para devolucion.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=devoluciones");
            return;
        }

        String[] detallesParam = request.getParameterValues("detalleId");
        if (detallesParam == null || detallesParam.length == 0) {
            FlashUtil.ponerError(request, "Debe marcar al menos un ejemplar pendiente para devolver.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=devoluciones&id=" + idPrestamo);
            return;
        }

        List<Integer> idsDetalle = new ArrayList<>();
        Set<Integer> vistos = new HashSet<>();
        for (String val : detallesParam) {
            Integer idDet = ValidadorUtil.parsearEntero(val);
            if (idDet == null || idDet <= 0) {
                FlashUtil.ponerError(request, "Uno de los identificadores de detalle seleccionados no es valido.");
                response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=devoluciones&id=" + idPrestamo);
                return;
            }
            if (vistos.add(idDet)) {
                idsDetalle.add(idDet);
            }
        }

        String observacion = ValidadorUtil.limpiar(request.getParameter("observacionDevolucion"));
        if (observacion.length() > 200) {
            FlashUtil.ponerError(request, "La observacion de devolucion no puede superar los 200 caracteres.");
            response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=devoluciones&id=" + idPrestamo);
            return;
        }

        PrestamoInterface prestamoDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getPrestamo();
        try {
            Prestamo actualizado = prestamoDao.registrarDevolucion(idPrestamo, idsDetalle, observacion);
            String estadoFinal = (actualizado != null) ? actualizado.getEstado() : Prestamo.ESTADO_DEVUELTO;
            String codigo = (actualizado != null) ? actualizado.getCodigoPrestamo() : ("#" + idPrestamo);
            FlashUtil.ponerExito(request, "Devolucion registrada para " + codigo
                    + " (" + idsDetalle.size() + " ejemplar(es)). Estado actual: " + estadoFinal + ".");
        } catch (NegocioException e) {
            FlashUtil.ponerError(request, e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/PrestamoServlet?type=devoluciones&id=" + idPrestamo);
    }

    // -------------------------------------------------------------------------
    // Fase B: Endpoints AJAX JSON (lectores elegibles y libros disponibles)
    // -------------------------------------------------------------------------

    private void responderLectoresAjax(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String q = ValidadorUtil.limpiar(request.getParameter("q"));
        if (q.length() > MAX_BUSQUEDA_AJAX) {
            escribirJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    JsonUtil.error("El criterio de busqueda supera el limite permitido (" + MAX_BUSQUEDA_AJAX + " caracteres)."));
            return;
        }

        PrestamoInterface prestamoDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getPrestamo();
        List<Lector> lectores = prestamoDao.buscarLectoresElegibles(q, LIMITE_RESULTADOS_AJAX);

        StringBuilder json = new StringBuilder("{\"ok\":true,\"data\":[");
        for (int i = 0; i < lectores.size(); i++) {
            Lector l = lectores.get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append('{')
                    .append("\"id\":").append(l.getIdLector()).append(',')
                    .append("\"codigo\":").append(JsonUtil.str(l.getCodigoLector())).append(',')
                    .append("\"dni\":").append(JsonUtil.str(l.getDni())).append(',')
                    .append("\"nombreCompleto\":").append(JsonUtil.str(l.getNombreCompleto())).append(',')
                    .append("\"email\":").append(JsonUtil.str(l.getEmail())).append(',')
                    .append("\"estado\":").append(JsonUtil.str(l.getEstado()))
                    .append('}');
        }
        json.append("]}");
        escribirJson(response, HttpServletResponse.SC_OK, json.toString());
    }

    private void responderLibrosAjax(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String q = ValidadorUtil.limpiar(request.getParameter("q"));
        if (q.length() > MAX_BUSQUEDA_AJAX) {
            escribirJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    JsonUtil.error("El criterio de busqueda supera el limite permitido (" + MAX_BUSQUEDA_AJAX + " caracteres)."));
            return;
        }

        LibroInterface libroDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLibro();
        List<Libro> libros = libroDao.listar(q, null, "DISPONIBLE");
        int max = Math.min(libros.size(), LIMITE_RESULTADOS_AJAX);

        StringBuilder json = new StringBuilder("{\"ok\":true,\"data\":[");
        for (int i = 0; i < max; i++) {
            Libro lib = libros.get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append('{')
                    .append("\"id\":").append(lib.getIdLibro()).append(',')
                    .append("\"isbn\":").append(JsonUtil.str(lib.getIsbn())).append(',')
                    .append("\"titulo\":").append(JsonUtil.str(lib.getTitulo())).append(',')
                    .append("\"autor\":").append(JsonUtil.str(lib.getAutor())).append(',')
                    .append("\"categoria\":").append(JsonUtil.str(lib.getCategoriaNombre())).append(',')
                    .append("\"stockDisponible\":").append(lib.getStockDisponible()).append(',')
                    .append("\"stockTotal\":").append(lib.getStockTotal())
                    .append('}');
        }
        json.append("]}");
        escribirJson(response, HttpServletResponse.SC_OK, json.toString());
    }

    private void escribirJson(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    private List<PrestamoDetalle> extraerDetallesConfirmacion(HttpServletRequest request, Prestamo borrador,
                                                              List<String> errores) {
        String[] libroIdsParam = request.getParameterValues("libroId");
        String[] cantidadesParam = request.getParameterValues("cantidad");

        if (libroIdsParam == null || libroIdsParam.length == 0) {
            return new ArrayList<>(borrador.getDetalles());
        }

        List<PrestamoDetalle> lista = new ArrayList<>();
        for (int i = 0; i < libroIdsParam.length; i++) {
            Integer libroId = ValidadorUtil.parsearEntero(libroIdsParam[i]);
            Integer cantidad = (cantidadesParam != null && i < cantidadesParam.length)
                    ? ValidadorUtil.parsearEntero(cantidadesParam[i])
                    : 1;

            if (libroId == null || libroId <= 0) {
                errores.add("El libro en la fila #" + (i + 1) + " tiene un identificador invalido.");
                continue;
            }
            if (cantidad == null || cantidad != 1) {
                errores.add("La cantidad del libro en la fila #" + (i + 1) + " debe ser exactamente 1.");
            }

            PrestamoDetalle det = new PrestamoDetalle();
            det.setLibroId(libroId);
            det.setCantidad(cantidad != null ? cantidad : 0);
            det.setEstadoDetalle(PrestamoDetalle.ESTADO_PRESTADO);
            lista.add(det);
        }
        return lista;
    }

    private Prestamo obtenerOCrearBorrador(HttpSession session) {
        Prestamo borrador = (Prestamo) session.getAttribute(SESSION_BORRADOR);
        if (borrador == null) {
            borrador = new Prestamo();
            LocalDate hoy = LocalDate.now();
            borrador.setFechaPrestamo(hoy);
            borrador.setFechaVencimiento(hoy.plusDays(DIAS_PLAZO_SUGERIDO));
            session.setAttribute(SESSION_BORRADOR, borrador);
        }
        if (borrador.getFechaPrestamo() == null) {
            borrador.setFechaPrestamo(LocalDate.now());
        }
        return borrador;
    }

    private void sincronizarCabeceraBorrador(HttpServletRequest request, Prestamo borrador) {
        String lectorParam = request.getParameter("draftLectorId");
        if (lectorParam != null) {
            Integer lectorId = ValidadorUtil.parsearEntero(lectorParam);
            borrador.setLectorId(lectorId != null && lectorId > 0 ? lectorId : 0);
        }

        String fechaVencParam = request.getParameter("draftFechaVencimiento");
        if (fechaVencParam != null && !fechaVencParam.trim().isEmpty()) {
            try {
                borrador.setFechaVencimiento(LocalDate.parse(fechaVencParam.trim()));
            } catch (DateTimeParseException ignored) {
                // Conservar valor previo si llega una fecha no parseable
            }
        }

        String obsParam = request.getParameter("draftObservacion");
        if (obsParam != null) {
            String limpia = obsParam.trim();
            borrador.setObservacion(limpia.isEmpty() ? null : limpia);
        }
    }
}
