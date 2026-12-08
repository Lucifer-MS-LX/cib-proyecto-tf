package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dao.DAOFactory;
import entidades.Categoria;
import interfaces.CategoriaInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.FlashUtil;
import util.ValidadorUtil;

/**
 * Controlador CRUD del Mantenimiento 1: Categorias bibliograficas (exclusivo ADMINISTRADOR).
 * Despacho por parametro "type": list, edit (GET); save, update, toggle (POST con PRG).
 */
public class CategoriaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/views/categorias.jsp";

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
            default -> response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
        }
    }

    private void cargarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = ValidadorUtil.limpiar(request.getParameter("q"));
        String estado = ValidadorUtil.limpiar(request.getParameter("estado"));

        CategoriaInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getCategoria();
        List<Categoria> lista = dao.listar(q, estado);

        request.setAttribute("listaCategorias", lista);
        request.setAttribute("filtroQ", q);
        request.setAttribute("filtroEstado", estado);
        request.setAttribute("moduloActivo", "categorias");
        request.setAttribute("tituloPagina", "Mantenimiento de Categorias");
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    private void cargarEdicion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = ValidadorUtil.parsearEntero(request.getParameter("id"));
        if (id == null || id <= 0) {
            FlashUtil.ponerError(request, "Identificador de categoria invalido.");
            response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
            return;
        }

        CategoriaInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getCategoria();
        Categoria encontrada = dao.obtenerPorId(id);
        if (encontrada == null) {
            FlashUtil.ponerError(request, "La categoria solicitada no existe.");
            response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
            return;
        }

        request.setAttribute("categoriaForm", encontrada);
        request.setAttribute("modoEdicion", true);
        cargarListado(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Categoria form = construirDesdeRequest(request, false);
        CategoriaInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getCategoria();
        List<String> errores = validar(form, dao, 0);

        if (!errores.isEmpty()) {
            request.setAttribute("errores", errores);
            request.setAttribute("categoriaForm", form);
            request.setAttribute("modoEdicion", false);
            cargarListado(request, response);
            return;
        }

        int filas = dao.registrar(form);
        if (filas > 0) {
            FlashUtil.ponerExito(request, "Categoria '" + form.getNombre() + "' registrada correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo registrar la categoria. Verifique los datos.");
        }
        response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
    }

    private void actualizar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Categoria form = construirDesdeRequest(request, true);
        if (form.getIdCategoria() <= 0) {
            FlashUtil.ponerError(request, "Identificador de categoria invalido.");
            response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
            return;
        }

        CategoriaInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getCategoria();
        List<String> errores = validar(form, dao, form.getIdCategoria());

        if (!errores.isEmpty()) {
            request.setAttribute("errores", errores);
            request.setAttribute("categoriaForm", form);
            request.setAttribute("modoEdicion", true);
            cargarListado(request, response);
            return;
        }

        int filas = dao.editar(form);
        if (filas > 0) {
            FlashUtil.ponerExito(request, "Categoria '" + form.getNombre() + "' actualizada correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo actualizar la categoria.");
        }
        response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Integer id = ValidadorUtil.parsearEntero(request.getParameter("id"));
        String accion = ValidadorUtil.limpiar(request.getParameter("nuevoEstado"));

        if (id == null || id <= 0 || (!"ACTIVO".equalsIgnoreCase(accion) && !"INACTIVO".equalsIgnoreCase(accion))) {
            FlashUtil.ponerError(request, "Parametros invalidos para cambiar el estado de la categoria.");
            response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
            return;
        }

        boolean activar = "ACTIVO".equalsIgnoreCase(accion);
        CategoriaInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getCategoria();
        int resultado = dao.cambiarEstado(id, activar);

        if (resultado == -2) {
            FlashUtil.ponerError(request,
                    "No se puede inactivar la categoria porque tiene libros activos asociados. "
                    + "Reasigne o inactive primero esos libros.");
        } else if (resultado > 0) {
            FlashUtil.ponerExito(request,
                    activar ? "Categoria activada correctamente." : "Categoria inactivada correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo cambiar el estado de la categoria.");
        }
        response.sendRedirect(request.getContextPath() + "/CategoriaServlet?type=list");
    }

    private Categoria construirDesdeRequest(HttpServletRequest request, boolean incluirId) {
        Categoria c = new Categoria();
        if (incluirId) {
            Integer id = ValidadorUtil.parsearEntero(request.getParameter("idCategoria"));
            c.setIdCategoria(id != null ? id : 0);
        }
        c.setCodigo(ValidadorUtil.limpiar(request.getParameter("codigo")).toUpperCase());
        c.setNombre(ValidadorUtil.limpiar(request.getParameter("nombre")));
        String desc = ValidadorUtil.limpiar(request.getParameter("descripcion"));
        c.setDescripcion(desc.isEmpty() ? null : desc);
        c.setActivo(true);
        return c;
    }

    private List<String> validar(Categoria form, CategoriaInterface dao, int idExcluir) {
        List<String> errores = new ArrayList<>();

        if (!ValidadorUtil.esCodigoValido(form.getCodigo())) {
            errores.add("El codigo es obligatorio (2 a 20 caracteres alfanumericos, guion o guion bajo).");
        } else if (dao.existeCodigo(form.getCodigo(), idExcluir)) {
            errores.add("Ya existe una categoria con el codigo '" + form.getCodigo() + "'.");
        }

        if (!ValidadorUtil.longitudValida(form.getNombre(), 3, 80)) {
            errores.add("El nombre de la categoria es obligatorio (3 a 80 caracteres).");
        } else if (dao.existeNombre(form.getNombre(), idExcluir)) {
            errores.add("Ya existe una categoria con el nombre '" + form.getNombre() + "'.");
        }

        if (form.getDescripcion() != null && form.getDescripcion().length() > 255) {
            errores.add("La descripcion no puede superar los 255 caracteres.");
        }
        return errores;
    }
}
