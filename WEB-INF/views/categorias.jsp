<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.Categoria" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
    @SuppressWarnings("unchecked")
    List<Categoria> listaCategorias = (List<Categoria>) request.getAttribute("listaCategorias");
    Categoria form = (Categoria) request.getAttribute("categoriaForm");
    boolean modoEdicion = Boolean.TRUE.equals(request.getAttribute("modoEdicion")) && form != null && form.getIdCategoria() > 0;
    String filtroQ = (String) request.getAttribute("filtroQ");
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
                    <!-- Formulario de registro / edicion -->
                    <section class="col-lg-4">
                        <div class="card card-clean">
                            <div class="card-header d-flex align-items-center justify-content-between">
                                <span>
                                    <i class="bi <%= modoEdicion ? "bi-pencil-square text-warning" : "bi-plus-circle text-primary" %> me-2"></i>
                                    <%= modoEdicion ? "Editar Categoria" : "Nueva Categoria" %>
                                </span>
                                <% if (modoEdicion) { %>
                                <span class="badge bg-warning-subtle text-warning-emphasis">ID #<%= form.getIdCategoria() %></span>
                                <% } %>
                            </div>
                            <div class="card-body">
                                <form action="<%= HtmlUtil.esc(ctx) %>/CategoriaServlet" method="post" class="needs-validation" novalidate>
                                    <input type="hidden" name="type" value="<%= modoEdicion ? "update" : "save" %>">
                                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">
                                    <% if (modoEdicion) { %>
                                    <input type="hidden" name="idCategoria" value="<%= form.getIdCategoria() %>">
                                    <% } %>

                                    <div class="mb-3">
                                        <label for="codigo" class="form-label">Codigo <span class="text-danger">*</span></label>
                                        <input type="text"
                                               class="form-control text-uppercase"
                                               id="codigo"
                                               name="codigo"
                                               value="<%= form != null ? HtmlUtil.esc(form.getCodigo()) : "" %>"
                                               placeholder="Ej. PROG, BDAT"
                                               minlength="2"
                                               maxlength="20"
                                               pattern="[A-Za-z0-9_\-]{2,20}"
                                               required>
                                        <div class="invalid-feedback">Ingrese entre 2 y 20 caracteres alfanumericos.</div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="nombre" class="form-label">Nombre <span class="text-danger">*</span></label>
                                        <input type="text"
                                               class="form-control"
                                               id="nombre"
                                               name="nombre"
                                               value="<%= form != null ? HtmlUtil.esc(form.getNombre()) : "" %>"
                                               placeholder="Nombre de la categoria"
                                               minlength="3"
                                               maxlength="80"
                                               required>
                                        <div class="invalid-feedback">Ingrese un nombre entre 3 y 80 caracteres.</div>
                                    </div>

                                    <div class="mb-4">
                                        <label for="descripcion" class="form-label">Descripcion</label>
                                        <textarea class="form-control"
                                                  id="descripcion"
                                                  name="descripcion"
                                                  rows="3"
                                                  maxlength="255"
                                                  placeholder="Descripcion breve de la tematica"><%= form != null ? HtmlUtil.esc(form.getDescripcion()) : "" %></textarea>
                                    </div>

                                    <div class="d-grid gap-2">
                                        <button type="submit" class="btn btn-brand">
                                            <i class="bi bi-save me-1"></i>
                                            <%= modoEdicion ? "Actualizar Categoria" : "Registrar Categoria" %>
                                        </button>
                                        <% if (modoEdicion) { %>
                                        <a href="<%= HtmlUtil.esc(ctx) %>/CategoriaServlet?type=list" class="btn btn-outline-secondary">
                                            <i class="bi bi-x-circle me-1"></i>Cancelar Edicion
                                        </a>
                                        <% } %>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </section>

                    <!-- Filtros y tabla -->
                    <section class="col-lg-8">
                        <div class="card card-clean mb-3">
                            <div class="card-body">
                                <form action="<%= HtmlUtil.esc(ctx) %>/CategoriaServlet" method="get" class="row g-2 align-items-end">
                                    <input type="hidden" name="type" value="list">
                                    <div class="col-md-6">
                                        <label for="filtroQ" class="form-label small mb-1">Buscar</label>
                                        <input type="text"
                                               class="form-control"
                                               id="filtroQ"
                                               name="q"
                                               value="<%= HtmlUtil.esc(filtroQ) %>"
                                               placeholder="Codigo, nombre o descripcion...">
                                    </div>
                                    <div class="col-md-3">
                                        <label for="filtroEstado" class="form-label small mb-1">Estado</label>
                                        <select class="form-select" id="filtroEstado" name="estado">
                                            <option value="">Todos</option>
                                            <option value="ACTIVO" <%= "ACTIVO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Activas</option>
                                            <option value="INACTIVO" <%= "INACTIVO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Inactivas</option>
                                        </select>
                                    </div>
                                    <div class="col-md-3 d-flex gap-2">
                                        <button type="submit" class="btn btn-brand flex-grow-1">
                                            <i class="bi bi-search"></i> Filtrar
                                        </button>
                                        <a href="<%= HtmlUtil.esc(ctx) %>/CategoriaServlet?type=list"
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
                                <span><i class="bi bi-tags text-primary me-2"></i>Listado de Categorias</span>
                                <span class="badge bg-light text-dark border">
                                    <%= listaCategorias != null ? listaCategorias.size() : 0 %> registro(s)
                                </span>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>Codigo</th>
                                                <th>Nombre</th>
                                                <th>Descripcion</th>
                                                <th>Estado</th>
                                                <th class="text-end">Acciones</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% if (listaCategorias != null && !listaCategorias.isEmpty()) {
                                                for (Categoria c : listaCategorias) {
                                                    String estadoCat = c.isActivo() ? "ACTIVO" : "INACTIVO";
                                                    String accionDestino = c.isActivo() ? "INACTIVO" : "ACTIVO";
                                                    String fieldsJson = "{\"type\":\"toggle\",\"id\":\"" + c.getIdCategoria()
                                                            + "\",\"nuevoEstado\":\"" + accionDestino + "\"}";
                                            %>
                                            <tr>
                                                <td><span class="fw-semibold text-primary"><%= HtmlUtil.esc(c.getCodigo()) %></span></td>
                                                <td class="fw-semibold"><%= HtmlUtil.esc(c.getNombre()) %></td>
                                                <td class="small text-muted"><%= c.getDescripcion() != null ? HtmlUtil.esc(c.getDescripcion()) : "-" %></td>
                                                <td>
                                                    <etiquetas:estadoBadge estado="<%= estadoCat %>" />
                                                </td>
                                                <td class="text-end text-nowrap">
                                                    <a href="<%= HtmlUtil.esc(ctx) %>/CategoriaServlet?type=edit&id=<%= c.getIdCategoria() %>"
                                                       class="btn btn-sm btn-outline-primary"
                                                       title="Editar categoria">
                                                        <i class="bi bi-pencil"></i>
                                                    </a>
                                                    <button type="button"
                                                            class="btn btn-sm <%= c.isActivo() ? "btn-outline-danger" : "btn-outline-success" %>"
                                                            data-confirm-action="<%= HtmlUtil.esc(ctx) %>/CategoriaServlet"
                                                            data-confirm-title="<%= c.isActivo() ? "Inactivar categoria" : "Activar categoria" %>"
                                                            data-confirm-message="<%= c.isActivo()
                                                                ? "Se inactivara la categoria '" + HtmlUtil.esc(c.getNombre()) + "'. Esta accion solo procede si no tiene libros activos asociados."
                                                                : "Se reactivara la categoria '" + HtmlUtil.esc(c.getNombre()) + "' para el catalogo." %>"
                                                            data-confirm-btn="<%= c.isActivo() ? "Inactivar" : "Activar" %>"
                                                            data-confirm-btn-class="<%= c.isActivo() ? "btn-danger" : "btn-success" %>"
                                                            data-confirm-fields="<%= HtmlUtil.esc(fieldsJson) %>"
                                                            title="<%= c.isActivo() ? "Inactivar" : "Activar" %>">
                                                        <i class="bi <%= c.isActivo() ? "bi-slash-circle" : "bi-check-circle" %>"></i>
                                                    </button>
                                                </td>
                                            </tr>
                                            <%  }
                                               } else { %>
                                            <tr>
                                                <td colspan="5">
                                                    <div class="empty-state">
                                                        <i class="bi bi-tags"></i>
                                                        <p class="mb-0">No se encontraron categorias con los criterios seleccionados.</p>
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
