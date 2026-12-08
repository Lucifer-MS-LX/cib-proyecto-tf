package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dao.DAOFactory;
import entidades.Lector;
import interfaces.LectorInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.FlashUtil;
import util.ValidadorUtil;

/**
 * Controlador CRUD del Mantenimiento 3: Lectores de la biblioteca.
 * Acceso habilitado para ADMINISTRADOR y BIBLIOTECARIO.
 */
public class LectorServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/views/lectores.jsp";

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
            case "status" -> cambiarEstado(request, response);
            default -> response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
        }
    }

    private void cargarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = ValidadorUtil.limpiar(request.getParameter("q"));
        String estado = ValidadorUtil.limpiar(request.getParameter("estado"));

        LectorInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLector();
        List<Lector> lista = dao.listar(q, estado);

        request.setAttribute("listaLectores", lista);
        request.setAttribute("codigoSugerido", dao.generarSiguienteCodigo());
        request.setAttribute("filtroQ", q);
        request.setAttribute("filtroEstado", estado);
        request.setAttribute("moduloActivo", "lectores");
        request.setAttribute("tituloPagina", "Mantenimiento de Lectores");
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    private void cargarEdicion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = ValidadorUtil.parsearEntero(request.getParameter("id"));
        if (id == null || id <= 0) {
            FlashUtil.ponerError(request, "Identificador de lector invalido.");
            response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
            return;
        }

        LectorInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLector();
        Lector encontrado = dao.obtenerPorId(id);
        if (encontrado == null) {
            FlashUtil.ponerError(request, "El lector solicitado no existe.");
            response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
            return;
        }

        request.setAttribute("lectorForm", encontrado);
        request.setAttribute("modoEdicion", true);
        cargarListado(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Lector form = construirDesdeRequest(request, false);
        LectorInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLector();
        if (ValidadorUtil.estaVacio(form.getCodigoLector())) {
            form.setCodigoLector(dao.generarSiguienteCodigo());
        }
        List<String> errores = validar(form, dao, 0);

        if (!errores.isEmpty()) {
            request.setAttribute("errores", errores);
            request.setAttribute("lectorForm", form);
            request.setAttribute("modoEdicion", false);
            cargarListado(request, response);
            return;
        }

        int filas = dao.registrar(form);
        if (filas > 0) {
            FlashUtil.ponerExito(request, "Lector '" + form.getNombreCompleto() + "' registrado correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo registrar el lector.");
        }
        response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
    }

    private void actualizar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Lector form = construirDesdeRequest(request, true);
        if (form.getIdLector() <= 0) {
            FlashUtil.ponerError(request, "Identificador de lector invalido.");
            response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
            return;
        }

        LectorInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLector();
        List<String> errores = validar(form, dao, form.getIdLector());

        if (!errores.isEmpty()) {
            request.setAttribute("errores", errores);
            request.setAttribute("lectorForm", form);
            request.setAttribute("modoEdicion", true);
            cargarListado(request, response);
            return;
        }

        int filas = dao.editar(form);
        if (filas > 0) {
            FlashUtil.ponerExito(request, "Lector '" + form.getNombreCompleto() + "' actualizado correctamente.");
        } else {
            FlashUtil.ponerError(request, "No se pudo actualizar el lector.");
        }
        response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Integer id = ValidadorUtil.parsearEntero(request.getParameter("id"));
        String nuevoEstado = ValidadorUtil.limpiar(request.getParameter("nuevoEstado")).toUpperCase();

        boolean estadoValido = Lector.ESTADO_ACTIVO.equals(nuevoEstado)
                || Lector.ESTADO_SUSPENDIDO.equals(nuevoEstado)
                || Lector.ESTADO_INACTIVO.equals(nuevoEstado);

        if (id == null || id <= 0 || !estadoValido) {
            FlashUtil.ponerError(request, "Parametros invalidos para cambiar el estado del lector.");
            response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
            return;
        }

        LectorInterface dao = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getLector();
        int resultado = dao.cambiarEstado(id, nuevoEstado);

        if (resultado == LectorInterface.CODIGO_ERROR_PRESTAMOS_ABIERTOS) {
            FlashUtil.ponerError(request,
                    "No se puede inactivar al lector porque tiene prestamos abiertos pendientes de devolucion. "
                    + "Puede suspenderlo temporalmente hasta regularizar su devolucion.");
        } else if (resultado > 0) {
            FlashUtil.ponerExito(request, "Estado del lector actualizado a " + nuevoEstado + ".");
        } else {
            FlashUtil.ponerError(request, "No se pudo actualizar el estado del lector.");
        }
        response.sendRedirect(request.getContextPath() + "/LectorServlet?type=list");
    }

    private Lector construirDesdeRequest(HttpServletRequest request, boolean incluirId) {
        Lector l = new Lector();
        if (incluirId) {
            Integer id = ValidadorUtil.parsearEntero(request.getParameter("idLector"));
            l.setIdLector(id != null ? id : 0);
        }
        l.setCodigoLector(ValidadorUtil.limpiar(request.getParameter("codigoLector")).toUpperCase());
        l.setDni(ValidadorUtil.limpiar(request.getParameter("dni")));
        l.setNombres(ValidadorUtil.limpiar(request.getParameter("nombres")));
        l.setApellidos(ValidadorUtil.limpiar(request.getParameter("apellidos")));
        l.setEmail(ValidadorUtil.limpiar(request.getParameter("email")).toLowerCase());
        l.setTelefono(ValidadorUtil.limpiar(request.getParameter("telefono")));
        String dir = ValidadorUtil.limpiar(request.getParameter("direccion"));
        l.setDireccion(dir.isEmpty() ? null : dir);
        l.setEstado(Lector.ESTADO_ACTIVO);
        return l;
    }

    private List<String> validar(Lector form, LectorInterface dao, int idExcluir) {
        List<String> errores = new ArrayList<>();

        if (!ValidadorUtil.esCodigoValido(form.getCodigoLector())) {
            errores.add("El codigo de lector es obligatorio (2 a 20 caracteres alfanumericos o guiones).");
        } else if (dao.existeCodigo(form.getCodigoLector(), idExcluir)) {
            errores.add("Ya existe un lector con el codigo '" + form.getCodigoLector() + "'.");
        }

        if (!ValidadorUtil.esDniValido(form.getDni())) {
            errores.add("El DNI debe contener exactamente 8 digitos numericos.");
        } else if (dao.existeDni(form.getDni(), idExcluir)) {
            errores.add("Ya existe un lector registrado con el DNI '" + form.getDni() + "'.");
        }

        if (!ValidadorUtil.longitudValida(form.getNombres(), 2, 100)) {
            errores.add("Los nombres son obligatorios (2 a 100 caracteres).");
        }
        if (!ValidadorUtil.longitudValida(form.getApellidos(), 2, 100)) {
            errores.add("Los apellidos son obligatorios (2 a 100 caracteres).");
        }

        if (!ValidadorUtil.esEmailValido(form.getEmail())) {
            errores.add("Ingrese un correo electronico valido (maximo 150 caracteres).");
        } else if (dao.existeEmail(form.getEmail(), idExcluir)) {
            errores.add("Ya existe un lector registrado con el correo '" + form.getEmail() + "'.");
        }

        if (!ValidadorUtil.esTelefonoValido(form.getTelefono())) {
            errores.add("Ingrese un telefono valido (7 a 15 digitos).");
        }

        if (form.getDireccion() != null && form.getDireccion().length() > 200) {
            errores.add("La direccion no puede superar los 200 caracteres.");
        }
        return errores;
    }
}
