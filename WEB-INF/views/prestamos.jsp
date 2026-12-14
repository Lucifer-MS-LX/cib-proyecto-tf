<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.Lector" %>
<%@ page import="entidades.Libro" %>
<%@ page import="entidades.Prestamo" %>
<%@ page import="entidades.PrestamoDetalle" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";

    Prestamo form = (Prestamo) request.getAttribute("prestamoForm");
    if (form == null) {
        form = new Prestamo();
    }
    List<PrestamoDetalle> detalles = form.getDetalles();

    @SuppressWarnings("unchecked")
    List<Lector> lectoresActivos = (List<Lector>) request.getAttribute("lectoresActivos");
    @SuppressWarnings("unchecked")
    List<Libro> librosDisponibles = (List<Libro>) request.getAttribute("librosDisponibles");
    @SuppressWarnings("unchecked")
    List<Prestamo> prestamosRecientes = (List<Prestamo>) request.getAttribute("prestamosRecientes");

    Prestamo comprobante = (Prestamo) request.getAttribute("prestamoComprobante");

    LocalDate fechaHoy = (LocalDate) request.getAttribute("fechaHoy");
    if (fechaHoy == null) {
        fechaHoy = LocalDate.now();
    }
    LocalDate fechaMinVenc = (LocalDate) request.getAttribute("fechaMinVencimiento");
    if (fechaMinVenc == null) {
        fechaMinVenc = fechaHoy.plusDays(1);
    }
    Integer maxEjemplaresAttr = (Integer) request.getAttribute("maxEjemplares");
    int maxEjemplares = (maxEjemplaresAttr != null) ? maxEjemplaresAttr : 3;

    String valorFechaVenc = (form.getFechaVencimiento() != null)
            ? form.getFechaVencimiento().toString()
            : fechaHoy.plusDays(7).toString();
    String valorObservacion = (form.getObservacion() != null) ? form.getObservacion() : "";
    int totalDetalle = (detalles != null) ? detalles.size() : 0;
%>
<!DOCTYPE html>
<html lang="es">
<jsp:include page="/WEB-INF/views/snippets/head.jsp" />
<body>
    <div class="app-shell">
        <jsp:include page="/WEB-INF/views/snippets/menu.jsp" />

        <div class="app-main">
            <jsp:include page="/WEB-INF/views/snippets/topbar.jsp" />

            <main class="app-content">
                <jsp:include page="/WEB-INF/views/snippets/alertas.jsp" />

                <% if (comprobante != null) {
                    String estadoComprobante = comprobante.isVencido() ? "VENCIDO" : comprobante.getEstado();
                %>
                <!-- Comprobante del prestamo recien registrado (tras PRG) -->
                <section class="card card-clean mb-4 border-success border-opacity-50">
                    <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <div>
                            <i class="bi bi-check-circle-fill text-success me-2"></i>
                            <span>Comprobante de Prestamo: <strong><%= HtmlUtil.esc(comprobante.getCodigoPrestamo()) %></strong></span>
                        </div>
                        <div class="d-flex align-items-center gap-2">
                            <etiquetas:estadoBadge estado="<%= estadoComprobante %>" />
                            <a href="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet?type=new" class="btn btn-sm btn-outline-primary">
                                <i class="bi bi-plus-circle me-1"></i>Nuevo Prestamo
                            </a>
                        </div>
                    </div>
                    <div class="card-body">
                        <div class="row g-3 mb-3">
                            <div class="col-md-4">
                                <div class="small text-muted">Lector</div>
                                <div class="fw-semibold"><%= HtmlUtil.esc(comprobante.getLectorNombre()) %></div>
                                <div class="small text-muted">
                                    <%= HtmlUtil.esc(comprobante.getLectorCodigo()) %> &middot; DNI: <%= HtmlUtil.esc(comprobante.getLectorDni()) %>
                                </div>
                            </div>
                            <div class="col-md-3">
                                <div class="small text-muted">Fecha de Prestamo</div>
                                <div class="fw-semibold"><%= HtmlUtil.esc(comprobante.getFechaPrestamo()) %></div>
                            </div>
                            <div class="col-md-3">
                                <div class="small text-muted">Fecha de Vencimiento</div>
                                <div class="fw-semibold"><%= HtmlUtil.esc(comprobante.getFechaVencimiento()) %></div>
                            </div>
                            <div class="col-md-2">
                                <div class="small text-muted">Atendido por</div>
                                <div class="fw-semibold small"><%= HtmlUtil.esc(comprobante.getUsuarioNombre()) %></div>
                            </div>
                        </div>

                        <% if (comprobante.getObservacion() != null && !comprobante.getObservacion().isBlank()) { %>
                        <div class="small text-muted mb-3">
                            <strong>Observacion:</strong> <%= HtmlUtil.esc(comprobante.getObservacion()) %>
                        </div>
                        <% } %>

                        <div class="table-responsive">
                            <table class="table table-modern table-sm mb-0">
                                <thead>
                                    <tr>
                                        <th>ISBN</th>
                                        <th>Libro</th>
                                        <th class="text-center">Cantidad</th>
                                        <th>Estado</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% for (PrestamoDetalle d : comprobante.getDetalles()) {
                                        String textoEstadoDet = PrestamoDetalle.ESTADO_PRESTADO.equals(d.getEstadoDetalle())
                                                ? "Prestado"
                                                : "";
                                    %>
                                    <tr>
                                        <td class="small fw-semibold text-nowrap"><%= HtmlUtil.esc(d.getLibroIsbn()) %></td>
                                        <td>
                                            <div class="fw-semibold"><%= HtmlUtil.esc(d.getLibroTitulo()) %></div>
                                            <div class="small text-muted"><%= HtmlUtil.esc(d.getLibroAutor()) %></div>
                                        </td>
                                        <td class="text-center fw-semibold"><%= d.getCantidad() %></td>
                                        <td><etiquetas:estadoBadge estado="<%= d.getEstadoDetalle() %>" texto="<%= textoEstadoDet %>" /></td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </section>
                <% } %>

                <div class="row g-4">
                    <!-- Columna izquierda: registro maestro-detalle -->
                    <section class="col-xl-7">
                        <!-- Paso 1: Seleccion de libros para el detalle -->
                        <div class="card card-clean mb-4">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <span><i class="bi bi-journal-plus text-primary me-2"></i>1. Agregar libros al detalle</span>
                                <span class="badge bg-primary-subtle text-primary">
                                    <%= totalDetalle %> / <%= maxEjemplares %> ejemplar(es)
                                </span>
                            </div>
                            <div class="card-body">
                                <!-- Busqueda rapida AJAX de libros disponibles (sin recargar la pagina) -->
                                <div class="mb-3">
                                    <label for="ajaxBuscarLibro" class="form-label small text-muted mb-1">
                                        <i class="bi bi-lightning-charge text-primary me-1"></i>Busqueda rapida de libros disponibles (AJAX)
                                    </label>
                                    <div class="input-group input-group-sm">
                                        <span class="input-group-text"><i class="bi bi-search"></i></span>
                                        <input type="text"
                                               class="form-control"
                                               id="ajaxBuscarLibro"
                                               maxlength="100"
                                               autocomplete="off"
                                               placeholder="Escriba titulo, autor o ISBN para buscar sin recargar...">
                                        <button type="button" class="btn btn-outline-secondary" id="btnLimpiarAjaxLibro" title="Limpiar busqueda">
                                            <i class="bi bi-x-lg"></i>
                                        </button>
                                    </div>
                                    <div id="ajaxResultadosLibro" class="mt-2 d-none" aria-live="polite"></div>
                                </div>

                                <form id="formAgregarLibro" action="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet" method="post" class="row g-2 align-items-end">
                                    <input type="hidden" name="type" value="addItem">
                                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">
                                    <input type="hidden" name="draftLectorId" id="draftLectorId" value="<%= form.getLectorId() > 0 ? form.getLectorId() : "" %>">
                                    <input type="hidden" name="draftFechaVencimiento" id="draftFechaVencimiento" value="<%= HtmlUtil.esc(valorFechaVenc) %>">
                                    <input type="hidden" name="draftObservacion" id="draftObservacion" value="<%= HtmlUtil.esc(valorObservacion) %>">

                                    <div class="col-md-7">
                                        <label for="libroAgregarId" class="form-label">Libro disponible <span class="text-danger">*</span></label>
                                        <select class="form-select" id="libroAgregarId" name="libroId" required <%= totalDetalle >= maxEjemplares ? "disabled" : "" %>>
                                            <option value="">Seleccione un libro con stock...</option>
                                            <% if (librosDisponibles != null) {
                                                for (Libro lib : librosDisponibles) {
                                                    boolean yaAgregado = false;
                                                    if (detalles != null) {
                                                        for (PrestamoDetalle det : detalles) {
                                                            if (det.getLibroId() == lib.getIdLibro()) {
                                                                yaAgregado = true;
                                                                break;
                                                            }
                                                        }
                                                    }
                                            %>
                                            <option value="<%= lib.getIdLibro() %>" <%= yaAgregado ? "disabled" : "" %>>
                                                [<%= HtmlUtil.esc(lib.getIsbn()) %>] <%= HtmlUtil.esc(lib.getTitulo()) %> — <%= HtmlUtil.esc(lib.getAutor()) %> (Disp: <%= lib.getStockDisponible() %>/<%= lib.getStockTotal() %>)<%= yaAgregado ? " [En detalle]" : "" %>
                                            </option>
                                            <%  }
                                               } %>
                                        </select>
                                    </div>

                                    <div class="col-md-2">
                                        <label for="cantidadAgregar" class="form-label">Cantidad</label>
                                        <input type="number"
                                               class="form-control text-center"
                                               id="cantidadAgregar"
                                               name="cantidad"
                                               value="1"
                                               min="1"
                                               max="1"
                                               readonly>
                                    </div>

                                    <div class="col-md-3 d-grid">
                                        <button type="submit" class="btn btn-outline-primary" <%= totalDetalle >= maxEjemplares ? "disabled" : "" %>>
                                            <i class="bi bi-plus-lg me-1"></i>Agregar
                                        </button>
                                    </div>
                                </form>
                                <div class="form-text mt-2">
                                    Regla de biblioteca: maximo <strong><%= maxEjemplares %></strong> titulos distintos por prestamo y <strong>1 ejemplar</strong> por titulo.
                                </div>
                            </div>
                        </div>

                        <!-- Tabla de detalle del borrador actual -->
                        <div class="card card-clean mb-4">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <span><i class="bi bi-list-check text-primary me-2"></i>2. Detalle del prestamo</span>
                                <% if (totalDetalle > 0) { %>
                                <form action="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet" method="post" class="m-0">
                                    <input type="hidden" name="type" value="clear">
                                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">
                                    <button type="submit" class="btn btn-sm btn-outline-secondary">
                                        <i class="bi bi-trash3 me-1"></i>Limpiar borrador
                                    </button>
                                </form>
                                <% } %>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>ISBN</th>
                                                <th>Libro</th>
                                                <th class="text-center">Cant.</th>
                                                <th class="text-end">Quitar</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% if (detalles != null && !detalles.isEmpty()) {
                                                for (PrestamoDetalle det : detalles) { %>
                                            <tr>
                                                <td class="small fw-semibold text-nowrap"><%= HtmlUtil.esc(det.getLibroIsbn()) %></td>
                                                <td>
                                                    <div class="fw-semibold text-dark"><%= HtmlUtil.esc(det.getLibroTitulo()) %></div>
                                                    <div class="small text-muted"><%= HtmlUtil.esc(det.getLibroAutor()) %></div>
                                                </td>
                                                <td class="text-center">
                                                    <span class="badge bg-primary-subtle text-primary"><%= det.getCantidad() %></span>
                                                </td>
                                                <td class="text-end">
                                                    <form action="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet" method="post" class="m-0 form-quitar-libro">
                                                        <input type="hidden" name="type" value="removeItem">
                                                        <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">
                                                        <input type="hidden" name="libroId" value="<%= det.getLibroId() %>">
                                                        <input type="hidden" name="draftLectorId" class="sync-lector" value="<%= form.getLectorId() > 0 ? form.getLectorId() : "" %>">
                                                        <input type="hidden" name="draftFechaVencimiento" class="sync-fecha" value="<%= HtmlUtil.esc(valorFechaVenc) %>">
                                                        <input type="hidden" name="draftObservacion" class="sync-obs" value="<%= HtmlUtil.esc(valorObservacion) %>">
                                                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Quitar del detalle">
                                                            <i class="bi bi-x-lg"></i>
                                                        </button>
                                                    </form>
                                                </td>
                                            </tr>
                                            <%  }
                                               } else { %>
                                            <tr>
                                                <td colspan="4">
                                                    <div class="empty-state py-4">
                                                        <i class="bi bi-journal-arrow-up"></i>
                                                        <p class="mb-0">Aun no se han agregado libros al detalle del prestamo.</p>
                                                    </div>
                                                </td>
                                            </tr>
                                            <% } %>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>

                        <!-- Paso 3: Datos de cabecera y confirmacion atomica -->
                        <div class="card card-clean">
                            <div class="card-header">
                                <i class="bi bi-shield-check text-primary me-2"></i>3. Datos del lector y confirmacion del prestamo
                            </div>
                            <div class="card-body">
                                <form id="formConfirmarPrestamo" action="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet" method="post" class="needs-validation" novalidate>
                                    <input type="hidden" name="type" value="confirm">
                                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">

                                    <% if (detalles != null) {
                                        for (PrestamoDetalle det : detalles) { %>
                                    <input type="hidden" name="libroId" value="<%= det.getLibroId() %>">
                                    <input type="hidden" name="cantidad" value="<%= det.getCantidad() %>">
                                    <%  }
                                       } %>

                                    <!-- Busqueda rapida AJAX de lectores elegibles (sin recargar la pagina) -->
                                    <div class="mb-3">
                                        <label for="ajaxBuscarLector" class="form-label small text-muted mb-1">
                                            <i class="bi bi-lightning-charge text-primary me-1"></i>Busqueda rapida de lectores elegibles (AJAX)
                                        </label>
                                        <div class="input-group input-group-sm">
                                            <span class="input-group-text"><i class="bi bi-person-search"></i></span>
                                            <input type="text"
                                                   class="form-control"
                                                   id="ajaxBuscarLector"
                                                   maxlength="100"
                                                   autocomplete="off"
                                                   placeholder="Escriba codigo, DNI, nombre o correo del lector...">
                                            <button type="button" class="btn btn-outline-secondary" id="btnLimpiarAjaxLector" title="Limpiar busqueda">
                                                <i class="bi bi-x-lg"></i>
                                            </button>
                                        </div>
                                        <div id="ajaxResultadosLector" class="mt-2 d-none" aria-live="polite"></div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="lectorId" class="form-label">Lector activo <span class="text-danger">*</span></label>
                                        <select class="form-select" id="lectorId" name="lectorId" required>
                                            <option value="">Seleccione un lector activo...</option>
                                            <% if (lectoresActivos != null) {
                                                for (Lector lec : lectoresActivos) {
                                                    boolean selected = form.getLectorId() == lec.getIdLector();
                                            %>
                                            <option value="<%= lec.getIdLector() %>" <%= selected ? "selected" : "" %>>
                                                <%= HtmlUtil.esc(lec.getCodigoLector()) %> — <%= HtmlUtil.esc(lec.getNombreCompleto()) %> (DNI: <%= HtmlUtil.esc(lec.getDni()) %>)
                                            </option>
                                            <%  }
                                               } %>
                                        </select>
                                        <div class="invalid-feedback">Seleccione un lector activo.</div>
                                    </div>

                                    <div class="row g-3 mb-3">
                                        <div class="col-md-6">
                                            <label for="fechaPrestamo" class="form-label">Fecha de prestamo</label>
                                            <input type="date"
                                                   class="form-control bg-light"
                                                   id="fechaPrestamo"
                                                   value="<%= HtmlUtil.esc(fechaHoy) %>"
                                                   readonly>
                                            <div class="form-text">Generada automaticamente por el servidor.</div>
                                        </div>
                                        <div class="col-md-6">
                                            <label for="fechaVencimiento" class="form-label">Fecha de vencimiento <span class="text-danger">*</span></label>
                                            <input type="date"
                                                   class="form-control"
                                                   id="fechaVencimiento"
                                                   name="fechaVencimiento"
                                                   value="<%= HtmlUtil.esc(valorFechaVenc) %>"
                                                   min="<%= HtmlUtil.esc(fechaMinVenc) %>"
                                                   required>
                                            <div class="invalid-feedback">Debe ser posterior a la fecha de prestamo.</div>
                                        </div>
                                    </div>

                                    <div class="mb-4">
                                        <label for="observacion" class="form-label">Observacion</label>
                                        <textarea class="form-control"
                                                  id="observacion"
                                                  name="observacion"
                                                  rows="2"
                                                  maxlength="255"
                                                  placeholder="Nota opcional sobre el prestamo"><%= HtmlUtil.esc(valorObservacion) %></textarea>
                                    </div>

                                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pt-2 border-top">
                                        <div class="small text-muted">
                                            Total de ejemplares a descontar: <strong><%= totalDetalle %></strong>
                                        </div>
                                        <button type="submit" class="btn btn-brand" <%= totalDetalle == 0 ? "disabled" : "" %>>
                                            <i class="bi bi-check2-circle me-1"></i>Confirmar Prestamo
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </section>

                    <!-- Columna derecha: ultimos prestamos registrados -->
                    <section class="col-xl-5">
                        <div class="card card-clean">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <span><i class="bi bi-clock-history text-primary me-2"></i>Prestamos recientes</span>
                                <span class="badge bg-light text-dark border">
                                    <%= prestamosRecientes != null ? prestamosRecientes.size() : 0 %> registro(s)
                                </span>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>Codigo</th>
                                                <th>Lector</th>
                                                <th class="text-center">Ejemp.</th>
                                                <th>Estado</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% if (prestamosRecientes != null && !prestamosRecientes.isEmpty()) {
                                                for (Prestamo p : prestamosRecientes) {
                                                    String estadoVisual = p.isVencido() ? "VENCIDO" : p.getEstado();
                                            %>
                                            <tr>
                                                <td class="text-nowrap">
                                                    <a href="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet?type=comprobante&id=<%= p.getIdPrestamo() %>"
                                                       class="fw-semibold text-decoration-none">
                                                        <%= HtmlUtil.esc(p.getCodigoPrestamo()) %>
                                                    </a>
                                                    <div class="small text-muted">Vence: <%= HtmlUtil.esc(p.getFechaVencimiento()) %></div>
                                                </td>
                                                <td>
                                                    <div class="fw-semibold small text-dark"><%= HtmlUtil.esc(p.getLectorNombre()) %></div>
                                                    <div class="small text-muted"><%= HtmlUtil.esc(p.getLectorCodigo()) %></div>
                                                </td>
                                                <td class="text-center fw-semibold"><%= p.getTotalEjemplares() %></td>
                                                <td><etiquetas:estadoBadge estado="<%= estadoVisual %>" /></td>
                                            </tr>
                                            <%  }
                                               } else { %>
                                            <tr>
                                                <td colspan="4">
                                                    <div class="empty-state py-4">
                                                        <i class="bi bi-inbox"></i>
                                                        <p class="mb-0">No existen prestamos registrados todavia.</p>
                                                    </div>
                                                </td>
                                            </tr>
                                            <% } %>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>
                    </section>
                </div>
            </main>

            <jsp:include page="/WEB-INF/views/snippets/footer.jsp" />
        </div>
    </div>

    <script src="<%= HtmlUtil.esc(ctx) %>/assets/js/http.js"></script>
    <script src="<%= HtmlUtil.esc(ctx) %>/assets/js/prestamos-ajax.js"></script>
    <!-- Sincronizacion ligera de cabecera del borrador al agregar/quitar libros -->
    <script>
        (() => {
            "use strict";
            const selLector = document.getElementById("lectorId");
            const inpFecha = document.getElementById("fechaVencimiento");
            const inpObs = document.getElementById("observacion");
            const syncDraft = () => {
                const lectorVal = selLector ? selLector.value : "";
                const fechaVal = inpFecha ? inpFecha.value : "";
                const obsVal = inpObs ? inpObs.value : "";
                const dLector = document.getElementById("draftLectorId");
                const dFecha = document.getElementById("draftFechaVencimiento");
                const dObs = document.getElementById("draftObservacion");
                if (dLector) dLector.value = lectorVal;
                if (dFecha) dFecha.value = fechaVal;
                if (dObs) dObs.value = obsVal;
                document.querySelectorAll(".sync-lector").forEach((el) => { el.value = lectorVal; });
                document.querySelectorAll(".sync-fecha").forEach((el) => { el.value = fechaVal; });
                document.querySelectorAll(".sync-obs").forEach((el) => { el.value = obsVal; });
            };
            [selLector, inpFecha, inpObs].forEach((el) => {
                if (el) {
                    el.addEventListener("change", syncDraft);
                    el.addEventListener("input", syncDraft);
                }
            });
            const formAdd = document.getElementById("formAgregarLibro");
            if (formAdd) {
                formAdd.addEventListener("submit", syncDraft);
            }
            document.querySelectorAll(".form-quitar-libro").forEach((f) => {
                f.addEventListener("submit", syncDraft);
            });
        })();
    </script>
</body>
</html>
