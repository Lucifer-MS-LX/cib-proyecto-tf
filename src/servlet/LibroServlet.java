package servlet;

import java.io.IOException;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import dao.DAOFactory;
import entidades.Categoria;
import entidades.Libro;
import entidades.Rol;
import interfaces.CategoriaInterface;
import interfaces.LibroInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.FlashUtil;
import util.ValidadorUtil;

/**
 * Controlador CRUD del Mantenimiento 2: Catalogo de libros.
 * Permisos: ADMINISTRADOR (completo); BIBLIOTECARIO (listar, registrar y editar; no puede inactivar/activar).
 */
public class LibroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/views/libros.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.consumirARequest(request);
        String type = ValidadorUtil.limpiar(request.getParameter("type"));
        if (type.isEmpty()) {
            type = "list";
        }

        switch (type) {
            case "edit" -> cargarEdicion(request, response);
            case "list" -> cargarListado(request, response);
            default -> cargarListado(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = ValidadorUtil.limpiar(request.getParameter("type"));
        switch (type) {
            case "save" -> guardar(request, response);
            case "update" -> actualizar(request, response);
            case "toggle" -> cambiarEstado(request, response);
            default -> response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
        }
    }

    private void cargarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = ValidadorUtil.limpiar(request.getParameter("q"));
        Integer categoriaId = ValidadorUtil.parsearEntero(request.getParameter("categoriaId"));
        String estado = ValidadorUtil.limpiar(request.getParameter("estado"));

        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        LibroInterface libroDao = factory.getLibro();
        CategoriaInterface categoriaDao = factory.getCategoria();

        List<Libro> listaLibros = libroDao.listar(q, categoriaId, estado);
        List<Categoria> categoriasActivas = categoriaDao.listarActivas();
        List<Categoria> categoriasFormulario = new ArrayList<>(categoriasActivas);

        // BUG-03: preservar la categoria original del libro en edicion aunque este inactiva
        Libro libroForm = (Libro) request.getAttribute("libroForm");
        boolean modoEdicion = Boolean.TRUE.equals(request.getAttribute("modoEdicion"));
        if (modoEdicion && libroForm != null && libroForm.getCategoriaId() > 0) {
            int catActualId = libroForm.getCategoriaId();
            boolean presente = categoriasFormulario.stream()
                    .anyMatch(c -> c.getIdCategoria() == catActualId);
            if (!presente) {
                Categoria catOriginal = categoriaDao.obtenerPorId(catActualId);
                if (catOriginal != null) {
                    categoriasFormulario.add(catOriginal);
                }
            }
        }

        request.setAttribute("listaLibros", listaLibros);
        request.setAttribute("categoriasActivas", categoriasActivas);
        request.setAttribute("categoriasFormulario", categoriasFormulario);
        request.setAttribute("filtroQ", q);
        request.setAttribute("filtroCategoriaId", categoriaId);
        request.setAttribute("filtroEstado", estado);
        request.setAttribute("moduloActivo", "libros");
        request.setAttribute("tituloPagina", "Mantenimiento de Libros");
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    private void cargarEdicion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = ValidadorUtil.parsearEntero(request.getParameter("id"));
        if (id == null || id <= 0) {
            FlashUtil.ponerError(request, "Identificador de libro invalido.");
            response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
            return;
        }

        LibroInterface libroDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLibro();
        Libro encontrado = libroDao.obtenerPorId(id);
        if (encontrado == null) {
            FlashUtil.ponerError(request, "El libro solicitado no existe.");
            response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
            return;
        }

        request.setAttribute("libroForm", encontrado);
        request.setAttribute("modoEdicion", true);
        request.setAttribute("ejemplaresPrestadosActuales", encontrado.getEjemplaresPrestados());
        request.setAttribute("stockDisponibleActual", encontrado.getStockDisponible());
        cargarListado(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Libro form = construirYValidarBasico(request, false, errores);

        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        LibroInterface libroDao = factory.getLibro();
        CategoriaInterface categoriaDao = factory.getCategoria();
        validarReglasNegocio(form, libroDao, categoriaDao, 0, 0, errores);

        if (!errores.isEmpty()) {
            request.setAttribute("errores", errores);
            request.setAttribute("libroForm", form);
            request.setAttribute("modoEdicion", false);
            cargarListado(request, response);
            return;
        }

        int filas = libroDao.registrar(form);
        if (filas > 0) {
            FlashUtil.ponerExito(request, "Libro '" + form.getTitulo() + "' registrado correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo registrar el libro.");
        }
        response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
    }

    private void actualizar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Libro form = construirYValidarBasico(request, true, errores);
        if (form.getIdLibro() <= 0) {
            FlashUtil.ponerError(request, "Identificador de libro invalido.");
            response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
            return;
        }

        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        LibroInterface libroDao = factory.getLibro();
        CategoriaInterface categoriaDao = factory.getCategoria();

        Libro actual = libroDao.obtenerPorId(form.getIdLibro());
        if (actual == null) {
            FlashUtil.ponerError(request, "El libro que intenta editar no existe.");
            response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
            return;
        }
        form.setStockDisponible(actual.getStockDisponible());
        form.setActivo(actual.isActivo());

        int prestadosActuales = actual.getEjemplaresPrestados();
        int disponiblesActuales = actual.getStockDisponible();

        validarReglasNegocio(form, libroDao, categoriaDao, form.getIdLibro(), actual.getCategoriaId(), errores);
        if (form.getStockTotal() < prestadosActuales) {
            errores.add("El stock total (" + form.getStockTotal()
                    + ") no puede ser menor que los ejemplares actualmente prestados (" + prestadosActuales + ").");
        }

        if (!errores.isEmpty()) {
            request.setAttribute("errores", errores);
            request.setAttribute("libroForm", form);
            request.setAttribute("modoEdicion", true);
            request.setAttribute("ejemplaresPrestadosActuales", prestadosActuales);
            request.setAttribute("stockDisponibleActual", disponiblesActuales);
            cargarListado(request, response);
            return;
        }

        int resultado = libroDao.editar(form);
        if (resultado == LibroInterface.CODIGO_ERROR_STOCK_INSUFICIENTE) {
            Libro refrescado = libroDao.obtenerPorId(form.getIdLibro());
            int prestadosRefrescados = (refrescado != null) ? refrescado.getEjemplaresPrestados() : prestadosActuales;
            int disponiblesRefrescados = (refrescado != null) ? refrescado.getStockDisponible() : disponiblesActuales;
            errores.add("El stock total (" + form.getStockTotal()
                    + ") no puede ser menor que los ejemplares actualmente prestados (" + prestadosRefrescados + ").");
            request.setAttribute("errores", errores);
            request.setAttribute("libroForm", form);
            request.setAttribute("modoEdicion", true);
            request.setAttribute("ejemplaresPrestadosActuales", prestadosRefrescados);
            request.setAttribute("stockDisponibleActual", disponiblesRefrescados);
            cargarListado(request, response);
            return;
        }

        if (resultado > 0) {
            FlashUtil.ponerExito(request, "Libro '" + form.getTitulo() + "' actualizado correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo actualizar el libro.");
        }
        response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String rol = (session != null) ? (String) session.getAttribute("rol") : null;
        if (!Rol.ADMINISTRADOR.equals(rol)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("mensajeError", "Solo el Administrador puede activar o inactivar libros.");
            request.getRequestDispatcher("/WEB-INF/views/acceso-denegado.jsp").forward(request, response);
            return;
        }

        Integer id = ValidadorUtil.parsearEntero(request.getParameter("id"));
        String accion = ValidadorUtil.limpiar(request.getParameter("nuevoEstado"));
        if (id == null || id <= 0 || (!"ACTIVO".equalsIgnoreCase(accion) && !"INACTIVO".equalsIgnoreCase(accion))) {
            FlashUtil.ponerError(request, "Parametros invalidos para cambiar el estado del libro.");
            response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
            return;
        }

        boolean activar = "ACTIVO".equalsIgnoreCase(accion);
        LibroInterface libroDao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLibro();
        int resultado = libroDao.cambiarEstado(id, activar);

        if (resultado == LibroInterface.CODIGO_ERROR_EJEMPLARES_PRESTADOS) {
            FlashUtil.ponerError(request,
                    "No se puede inactivar el libro porque mantiene ejemplares prestados pendientes de devolucion.");
        } else if (resultado > 0) {
            FlashUtil.ponerExito(request,
                    activar ? "Libro activado correctamente." : "Libro inactivado correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo cambiar el estado del libro.");
        }
        response.sendRedirect(request.getContextPath() + "/LibroServlet?type=list");
    }

    private Libro construirYValidarBasico(HttpServletRequest request, boolean incluirId, List<String> errores) {
        Libro l = new Libro();
        if (incluirId) {
            Integer id = ValidadorUtil.parsearEntero(request.getParameter("idLibro"));
            l.setIdLibro(id != null ? id : 0);
        }
        l.setIsbn(ValidadorUtil.limpiar(request.getParameter("isbn")).toUpperCase());
        l.setTitulo(ValidadorUtil.limpiar(request.getParameter("titulo")));
        l.setAutor(ValidadorUtil.limpiar(request.getParameter("autor")));
        l.setEditorial(ValidadorUtil.limpiar(request.getParameter("editorial")));

        String anioParam = ValidadorUtil.limpiar(request.getParameter("anioPublicacion"));
        if (!anioParam.isEmpty()) {
            Integer anio = ValidadorUtil.parsearEntero(anioParam);
            int maxAnio = Year.now().getValue() + 1;
            if (anio == null || anio < 1450 || anio > maxAnio) {
                errores.add("El año de publicacion debe estar entre 1450 y " + maxAnio + ".");
            } else {
                l.setAnioPublicacion(anio);
            }
        }

        Integer categoriaId = ValidadorUtil.parsearEntero(request.getParameter("categoriaId"));
        if (categoriaId == null || categoriaId <= 0) {
            errores.add("Debe seleccionar una categoria valida.");
        } else {
            l.setCategoriaId(categoriaId);
        }

        Integer stockTotal = ValidadorUtil.parsearEntero(request.getParameter("stockTotal"));
        if (stockTotal == null || stockTotal < 0 || stockTotal > 1000) {
            errores.add("El stock total debe ser un numero entero entre 0 y 1000.");
        } else {
            l.setStockTotal(stockTotal);
            l.setStockDisponible(stockTotal);
        }

        return l;
    }

    private void validarReglasNegocio(Libro form, LibroInterface libroDao, CategoriaInterface categoriaDao,
                                      int idExcluir, int categoriaOriginalId, List<String> errores) {
        if (!ValidadorUtil.esIsbnValido(form.getIsbn())) {
            errores.add("El ISBN debe tener 10 o 13 digitos validos (puede incluir guiones).");
        } else if (libroDao.existeIsbn(form.getIsbn(), idExcluir)) {
            errores.add("Ya existe un libro registrado con el ISBN '" + form.getIsbn() + "'.");
        }

        if (!ValidadorUtil.longitudValida(form.getTitulo(), 2, 180)) {
            errores.add("El titulo es obligatorio (2 a 180 caracteres).");
        }
        if (!ValidadorUtil.longitudValida(form.getAutor(), 2, 120)) {
            errores.add("El autor es obligatorio (2 a 120 caracteres).");
        }
        if (!ValidadorUtil.longitudValida(form.getEditorial(), 2, 100)) {
            errores.add("La editorial es obligatoria (2 a 100 caracteres).");
        }

        if (form.getCategoriaId() > 0) {
            Categoria cat = categoriaDao.obtenerPorId(form.getCategoriaId());
            if (cat == null) {
                errores.add("La categoria seleccionada no existe.");
            } else if (!cat.isActivo() && (idExcluir == 0 || cat.getIdCategoria() != categoriaOriginalId)) {
                errores.add("No se puede asignar el libro a una categoria inactiva.");
            }
        }
    }
}
