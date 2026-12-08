<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.Categoria" %>
<%@ page import="entidades.Libro" %>
<%@ page import="entidades.Rol" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
    String rol = (session != null) ? (String) session.getAttribute("rol") : "";
    boolean esAdmin = Rol.ADMINISTRADOR.equals(rol);

    @SuppressWarnings("unchecked")
    List<Libro> listaLibros = (List<Libro>) request.getAttribute("listaLibros");
    @SuppressWarnings("unchecked")
    List<Categoria> categoriasActivas = (List<Categoria>) request.getAttribute("categoriasActivas");
    @SuppressWarnings("unchecked")
    List<Categoria> categoriasFormulario = (List<Categoria>) request.getAttribute("categoriasFormulario");
    if (categoriasFormulario == null) {
        categoriasFormulario = categoriasActivas;
    }
    Libro form = (Libro) request.getAttribute("libroForm");
    boolean modoEdicion = Boolean.TRUE.equals(request.getAttribute("modoEdicion")) && form != null && form.getIdLibro() > 0;
    Integer prestadosActualesAttr = (Integer) request.getAttribute("ejemplaresPrestadosActuales");
    Integer disponiblesActualesAttr = (Integer) request.getAttribute("stockDisponibleActual");
    int prestadosActuales = (prestadosActualesAttr != null)
            ? prestadosActualesAttr
            : (form != null ? form.getEjemplaresPrestados() : 0);
    int disponiblesActuales = (disponiblesActualesAttr != null)
            ? disponiblesActualesAttr
            : (form != null ? form.getStockDisponible() : 0);

    String filtroQ = (String) request.getAttribute("filtroQ");
    Integer filtroCategoriaId = (Integer) request.getAttribute("filtroCategoriaId");
    String filtroEstado = (String) request.getAttribute("filtroEstado");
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

                <div class="row g-4">
                    <!-- Formulario de libro -->
                    <section class="col-xl-4">
                        <div class="card card-clean">
                            <div class="card-header d-flex align-items-center justify-content-between">
                                <span>
                                    <i class="bi <%= modoEdicion ? "bi-pencil-square text-warning" : "bi-journal-plus text-primary" %> me-2"></i>
                                    <%= modoEdicion ? "Editar Libro" : "Registrar Libro" %>
                                </span>
                                <% if (modoEdicion) { %>
                                <span class="badge bg-warning-subtle text-warning-emphasis">ID #<%= form.getIdLibro() %></span>
                                <% } %>
                            </div>
                            <div class="card-body">
                                <form action="<%= HtmlUtil.esc(ctx) %>/LibroServlet" method="post" class="needs-validation" novalidate>
                                    <input type="hidden" name="type" value="<%= modoEdicion ? "update" : "save" %>">
                                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">
                                    <% if (modoEdicion) { %>
                                    <input type="hidden" name="idLibro" value="<%= form.getIdLibro() %>">
                                    <% } %>

                                    <div class="mb-3">
                                        <label for="isbn" class="form-label">ISBN <span class="text-danger">*</span></label>
                                        <input type="text"
                                               class="form-control"
                                               id="isbn"
                                               name="isbn"
                                               value="<%= form != null ? HtmlUtil.esc(form.getIsbn()) : "" %>"
                                               placeholder="Ej. 978-0134685991"
                                               minlength="10"
                                               maxlength="20"
                                               required>
                                        <div class="invalid-feedback">Ingrese un ISBN valido de 10 o 13 digitos.</div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="titulo" class="form-label">Titulo <span class="text-danger">*</span></label>
                                        <input type="text"
                                               class="form-control"
                                               id="titulo"
                                               name="titulo"
                                               value="<%= form != null ? HtmlUtil.esc(form.getTitulo()) : "" %>"
                                               placeholder="Titulo completo del libro"
                                               minlength="2"
                                               maxlength="180"
                                               required>
                                        <div class="invalid-feedback">El titulo es obligatorio.</div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="autor" class="form-label">Autor <span class="text-danger">*</span></label>
                                        <input type="text"
                                               class="form-control"
                                               id="autor"
                                               name="autor"
                                               value="<%= form != null ? HtmlUtil.esc(form.getAutor()) : "" %>"
                                               placeholder="Autor o autores"
                                               minlength="2"
                                               maxlength="120"
                                               required>
                                        <div class="invalid-feedback">El autor es obligatorio.</div>
                                    </div>

                                    <div class="row g-2 mb-3">
                                        <div class="col-8">
                                            <label for="editorial" class="form-label">Editorial <span class="text-danger">*</span></label>
                                            <input type="text"
                                                   class="form-control"
                                                   id="editorial"
                                                   name="editorial"
                                                   value="<%= form != null ? HtmlUtil.esc(form.getEditorial()) : "" %>"
                                                   placeholder="Editorial"
                                                   minlength="2"
                                                   maxlength="100"
                                                   required>
                                            <div class="invalid-feedback">La editorial es obligatoria.</div>
                                        </div>
                                        <div class="col-4">
                                            <label for="anioPublicacion" class="form-label">Año</label>
                                            <input type="number"
                                                   class="form-control"
                                                   id="anioPublicacion"
                                                   name="anioPublicacion"
                                                   value="<%= (form != null && form.getAnioPublicacion() != null) ? form.getAnioPublicacion() : "" %>"
                                                   min="1450"
                                                   max="2100"
                                                   placeholder="2024">
                                        </div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="categoriaId" class="form-label">Categoria <span class="text-danger">*</span></label>
                                        <select class="form-select" id="categoriaId" name="categoriaId" required>
                                            <option value="">Seleccione una categoria...</option>
                                            <% if (categoriasFormulario != null) {
                                                for (Categoria cat : categoriasFormulario) {
                                                    boolean selected = form != null && form.getCategoriaId() == cat.getIdCategoria();
                                            %>
                                            <option value="<%= cat.getIdCategoria() %>" <%= selected ? "selected" : "" %>>
                                                <%= HtmlUtil.esc(cat.getNombre()) %> (<%= HtmlUtil.esc(cat.getCodigo()) %>)<%= !cat.isActivo() ? " [Inactiva]" : "" %>
                                            </option>
                                            <%  }
                                               } %>
                                        </select>
                                        <div class="invalid-feedback">Seleccione una categoria.</div>
                                    </div>

                                    <div class="mb-4">
                                        <label for="stockTotal" class="form-label">Stock Total <span class="text-danger">*</span></label>
                                        <input type="number"
                                               class="form-control"
                                               id="stockTotal"
                                               name="stockTotal"
                                               value="<%= form != null ? form.getStockTotal() : 1 %>"
                                               min="<%= modoEdicion ? prestadosActuales : 0 %>"
                                               max="1000"
                                               required>
                                        <% if (modoEdicion) { %>
                                        <div class="form-text">
                                            Disponibles: <strong><%= disponiblesActuales %></strong> &middot;
                                            Prestados actualmente: <strong><%= prestadosActuales %></strong>.
                                            El stock total no puede ser menor a los prestados.
                                        </div>
                                        <% } else { %>
                                        <div class="form-text">Al registrar, el stock disponible se inicializa igual al stock total.</div>
                                        <% } %>
                                    </div>

                                    <div class="d-grid gap-2">
                                        <button type="submit" class="btn btn-brand">
                                            <i class="bi bi-save me-1"></i>
                                            <%= modoEdicion ? "Actualizar Libro" : "Registrar Libro" %>
                                        </button>
                                        <% if (modoEdicion) { %>
                                        <a href="<%= HtmlUtil.esc(ctx) %>/LibroServlet?type=list" class="btn btn-outline-secondary">
                                            <i class="bi bi-x-circle me-1"></i>Cancelar Edicion
                                        </a>
                                        <% } %>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </section>

                    <!-- Filtros y tabla -->
                    <section class="col-xl-8">
                        <div class="card card-clean mb-3">
                            <div class="card-body">
                                <form action="<%= HtmlUtil.esc(ctx) %>/LibroServlet" method="get" class="row g-2 align-items-end">
                                    <input type="hidden" name="type" value="list">
                                    <div class="col-md-4">
                                        <label for="filtroQ" class="form-label small mb-1">Buscar</label>
                                        <input type="text"
                                               class="form-control"
                                               id="filtroQ"
                                               name="q"
                                               value="<%= HtmlUtil.esc(filtroQ) %>"
                                               placeholder="Titulo, autor o ISBN...">
                                    </div>
                                    <div class="col-md-3">
                                        <label for="filtroCategoria" class="form-label small mb-1">Categoria</label>
                                        <select class="form-select" id="filtroCategoria" name="categoriaId">
                                            <option value="">Todas</option>
                                            <% if (categoriasActivas != null) {
                                                for (Categoria cat : categoriasActivas) {
                                                    boolean sel = filtroCategoriaId != null && filtroCategoriaId == cat.getIdCategoria();
                                            %>
                                            <option value="<%= cat.getIdCategoria() %>" <%= sel ? "selected" : "" %>>
                                                <%= HtmlUtil.esc(cat.getNombre()) %>
                                            </option>
                                            <%  }
                                               } %>
                                        </select>
                                    </div>
                                    <div class="col-md-3">
                                        <label for="filtroEstado" class="form-label small mb-1">Disponibilidad</label>
                                        <select class="form-select" id="filtroEstado" name="estado">
                                            <option value="">Todos</option>
                                            <option value="DISPONIBLE" <%= "DISPONIBLE".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Disponibles</option>
                                            <option value="AGOTADO" <%= "AGOTADO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Agotados</option>
                                            <option value="INACTIVO" <%= "INACTIVO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Inactivos</option>
                                        </select>
                                    </div>
                                    <div class="col-md-2 d-flex gap-1">
                                        <button type="submit" class="btn btn-brand flex-grow-1" title="Filtrar">
                                            <i class="bi bi-search"></i>
                                        </button>
                                        <a href="<%= HtmlUtil.esc(ctx) %>/LibroServlet?type=list"
                                           class="btn btn-outline-secondary"
                                           title="Limpiar filtros">
                                            <i class="bi bi-arrow-counterclockwise"></i>
                                        </a>
                                    </div>
                                </form>
                            </div>
                        </div>

                        <div class="card card-clean">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <span><i class="bi bi-journal-bookmark text-primary me-2"></i>Catalogo de Libros</span>
                                <span class="badge bg-light text-dark border">
                                    <%= listaLibros != null ? listaLibros.size() : 0 %> registro(s)
                                </span>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>ISBN</th>
                                                <th>Libro</th>
                                                <th>Categoria</th>
                                                <th class="text-center">Stock</th>
                                                <th>Estado</th>
                                                <th class="text-end">Acciones</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% if (listaLibros != null && !listaLibros.isEmpty()) {
                                                for (Libro l : listaLibros) {
                                                    String accionDestino = l.isActivo() ? "INACTIVO" : "ACTIVO";
                                                    String fieldsJson = "{\"type\":\"toggle\",\"id\":\"" + l.getIdLibro()
                                                            + "\",\"nuevoEstado\":\"" + accionDestino + "\"}";
                                            %>
                                            <tr>
                                                <td class="small fw-semibold text-nowrap"><%= HtmlUtil.esc(l.getIsbn()) %></td>
                                                <td>
                                                    <div class="fw-semibold text-dark"><%= HtmlUtil.esc(l.getTitulo()) %></div>
                                                    <div class="small text-muted">
                                                        <%= HtmlUtil.esc(l.getAutor()) %> &middot; <%= HtmlUtil.esc(l.getEditorial()) %>
                                                        <% if (l.getAnioPublicacion() != null) { %>
                                                            (<%= l.getAnioPublicacion() %>)
                                                        <% } %>
                                                    </div>
                                                </td>
                                                <td><span class="badge bg-light text-dark border"><%= HtmlUtil.esc(l.getCategoriaNombre()) %></span></td>
                                                <td class="text-center text-nowrap">
                                                    <span class="fw-bold <%= l.getStockDisponible() == 0 ? "text-danger" : "text-dark" %>">
                                                        <%= l.getStockDisponible() %>
                                                    </span>
                                                    <span class="text-muted">/ <%= l.getStockTotal() %></span>
                                                    <% if (l.getEjemplaresPrestados() > 0) { %>
                                                    <div class="small text-primary"><%= l.getEjemplaresPrestados() %> prest.</div>
                                                    <% } %>
                                                </td>
                                                <td>
                                                    <etiquetas:estadoBadge estado="<%= l.getEstadoDisponibilidad() %>" />
                                                </td>
                                                <td class="text-end text-nowrap">
                                                    <a href="<%= HtmlUtil.esc(ctx) %>/LibroServlet?type=edit&id=<%= l.getIdLibro() %>"
                                                       class="btn btn-sm btn-outline-primary"
                                                       title="Editar libro">
                                                        <i class="bi bi-pencil"></i>
                                                    </a>
                                                    <% if (esAdmin) { %>
                                                    <button type="button"
                                                            class="btn btn-sm <%= l.isActivo() ? "btn-outline-danger" : "btn-outline-success" %>"
                                                            data-confirm-action="<%= HtmlUtil.esc(ctx) %>/LibroServlet"
                                                            data-confirm-title="<%= l.isActivo() ? "Inactivar libro" : "Activar libro" %>"
                                                            data-confirm-message="<%= l.isActivo()
                                                                ? "Se inactivara el libro '" + HtmlUtil.esc(l.getTitulo()) + "'. Solo se permite si no tiene ejemplares prestados."
                                                                : "Se reactivara el libro '" + HtmlUtil.esc(l.getTitulo()) + "' en el catalogo." %>"
                                                            data-confirm-btn="<%= l.isActivo() ? "Inactivar" : "Activar" %>"
                                                            data-confirm-btn-class="<%= l.isActivo() ? "btn-danger" : "btn-success" %>"
                                                            data-confirm-fields="<%= HtmlUtil.esc(fieldsJson) %>"
                                                            title="<%= l.isActivo() ? "Inactivar libro" : "Activar libro" %>">
                                                        <i class="bi <%= l.isActivo() ? "bi-slash-circle" : "bi-check-circle" %>"></i>
                                                    </button>
                                                    <% } %>
                                                </td>
                                            </tr>
                                            <%  }
                                               } else { %>
                                            <tr>
                                                <td colspan="6">
                                                    <div class="empty-state">
                                                        <i class="bi bi-journal-x"></i>
                                                        <p class="mb-0">No se encontraron libros con los criterios ingresados.</p>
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
</body>
</html>
