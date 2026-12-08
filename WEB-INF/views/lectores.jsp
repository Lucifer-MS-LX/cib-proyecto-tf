<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.Lector" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
    @SuppressWarnings("unchecked")
    List<Lector> listaLectores = (List<Lector>) request.getAttribute("listaLectores");
    Lector form = (Lector) request.getAttribute("lectorForm");
    boolean modoEdicion = Boolean.TRUE.equals(request.getAttribute("modoEdicion")) && form != null && form.getIdLector() > 0;
    String codigoSugerido = (String) request.getAttribute("codigoSugerido");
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
                    <!-- Formulario de lector -->
                    <section class="col-xl-4">
                        <div class="card card-clean">
                            <div class="card-header d-flex align-items-center justify-content-between">
                                <span>
                                    <i class="bi <%= modoEdicion ? "bi-pencil-square text-warning" : "bi-person-plus text-primary" %> me-2"></i>
                                    <%= modoEdicion ? "Editar Lector" : "Registrar Lector" %>
                                </span>
                                <% if (modoEdicion) { %>
                                <span class="badge bg-warning-subtle text-warning-emphasis">ID #<%= form.getIdLector() %></span>
                                <% } %>
                            </div>
                            <div class="card-body">
                                <form action="<%= HtmlUtil.esc(ctx) %>/LectorServlet" method="post" class="needs-validation" novalidate>
                                    <input type="hidden" name="type" value="<%= modoEdicion ? "update" : "save" %>">
                                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">
                                    <% if (modoEdicion) { %>
                                    <input type="hidden" name="idLector" value="<%= form.getIdLector() %>">
                                    <% } %>

                                    <div class="row g-2 mb-3">
                                        <div class="col-6">
                                            <label for="codigoLector" class="form-label">Codigo <span class="text-danger">*</span></label>
                                            <input type="text"
                                                   class="form-control text-uppercase"
                                                   id="codigoLector"
                                                   name="codigoLector"
                                                   value="<%= form != null ? HtmlUtil.esc(form.getCodigoLector()) : HtmlUtil.esc(codigoSugerido) %>"
                                                   placeholder="LEC-2026-007"
                                                   minlength="2"
                                                   maxlength="20"
                                                   required>
                                            <div class="invalid-feedback">Codigo obligatorio.</div>
                                        </div>
                                        <div class="col-6">
                                            <label for="dni" class="form-label">DNI <span class="text-danger">*</span></label>
                                            <input type="text"
                                                   class="form-control"
                                                   id="dni"
                                                   name="dni"
                                                   value="<%= form != null ? HtmlUtil.esc(form.getDni()) : "" %>"
                                                   placeholder="8 digitos"
                                                   pattern="\d{8}"
                                                   minlength="8"
                                                   maxlength="8"
                                                   inputmode="numeric"
                                                   required>
                                            <div class="invalid-feedback">Exactamente 8 digitos.</div>
                                        </div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="nombres" class="form-label">Nombres <span class="text-danger">*</span></label>
                                        <input type="text"
                                               class="form-control"
                                               id="nombres"
                                               name="nombres"
                                               value="<%= form != null ? HtmlUtil.esc(form.getNombres()) : "" %>"
                                               placeholder="Nombres del lector"
                                               minlength="2"
                                               maxlength="100"
                                               required>
                                        <div class="invalid-feedback">Ingrese los nombres.</div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="apellidos" class="form-label">Apellidos <span class="text-danger">*</span></label>
                                        <input type="text"
                                               class="form-control"
                                               id="apellidos"
                                               name="apellidos"
                                               value="<%= form != null ? HtmlUtil.esc(form.getApellidos()) : "" %>"
                                               placeholder="Apellidos del lector"
                                               minlength="2"
                                               maxlength="100"
                                               required>
                                        <div class="invalid-feedback">Ingrese los apellidos.</div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="email" class="form-label">Correo electronico <span class="text-danger">*</span></label>
                                        <input type="email"
                                               class="form-control"
                                               id="email"
                                               name="email"
                                               value="<%= form != null ? HtmlUtil.esc(form.getEmail()) : "" %>"
                                               placeholder="estudiante@instituto.edu.pe"
                                               maxlength="150"
                                               required>
                                        <div class="invalid-feedback">Ingrese un correo valido.</div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="telefono" class="form-label">Telefono <span class="text-danger">*</span></label>
                                        <input type="tel"
                                               class="form-control"
                                               id="telefono"
                                               name="telefono"
                                               value="<%= form != null ? HtmlUtil.esc(form.getTelefono()) : "" %>"
                                               placeholder="987654321"
                                               pattern="[0-9+\-\s]{7,15}"
                                               minlength="7"
                                               maxlength="15"
                                               required>
                                        <div class="invalid-feedback">Ingrese entre 7 y 15 digitos.</div>
                                    </div>

                                    <div class="mb-4">
                                        <label for="direccion" class="form-label">Direccion</label>
                                        <input type="text"
                                               class="form-control"
                                               id="direccion"
                                               name="direccion"
                                               value="<%= form != null ? HtmlUtil.esc(form.getDireccion()) : "" %>"
                                               placeholder="Direccion referencial (opcional)"
                                               maxlength="200">
                                    </div>

                                    <div class="d-grid gap-2">
                                        <button type="submit" class="btn btn-brand">
                                            <i class="bi bi-save me-1"></i>
                                            <%= modoEdicion ? "Actualizar Lector" : "Registrar Lector" %>
                                        </button>
                                        <% if (modoEdicion) { %>
                                        <a href="<%= HtmlUtil.esc(ctx) %>/LectorServlet?type=list" class="btn btn-outline-secondary">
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
                                <form action="<%= HtmlUtil.esc(ctx) %>/LectorServlet" method="get" class="row g-2 align-items-end">
                                    <input type="hidden" name="type" value="list">
                                    <div class="col-md-6">
                                        <label for="filtroQ" class="form-label small mb-1">Buscar</label>
                                        <input type="text"
                                               class="form-control"
                                               id="filtroQ"
                                               name="q"
                                               value="<%= HtmlUtil.esc(filtroQ) %>"
                                               placeholder="Codigo, DNI, nombres o correo...">
                                    </div>
                                    <div class="col-md-3">
                                        <label for="filtroEstado" class="form-label small mb-1">Estado</label>
                                        <select class="form-select" id="filtroEstado" name="estado">
                                            <option value="">Todos</option>
                                            <option value="ACTIVO" <%= "ACTIVO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Activos</option>
                                            <option value="SUSPENDIDO" <%= "SUSPENDIDO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Suspendidos</option>
                                            <option value="INACTIVO" <%= "INACTIVO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Inactivos</option>
                                        </select>
                                    </div>
                                    <div class="col-md-3 d-flex gap-2">
                                        <button type="submit" class="btn btn-brand flex-grow-1">
                                            <i class="bi bi-search"></i> Filtrar
                                        </button>
                                        <a href="<%= HtmlUtil.esc(ctx) %>/LectorServlet?type=list"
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
                                <span><i class="bi bi-people text-primary me-2"></i>Padron de Lectores</span>
                                <span class="badge bg-light text-dark border">
                                    <%= listaLectores != null ? listaLectores.size() : 0 %> registro(s)
                                </span>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>Codigo / DNI</th>
                                                <th>Lector</th>
                                                <th>Contacto</th>
                                                <th>Estado</th>
                                                <th class="text-end">Acciones</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% if (listaLectores != null && !listaLectores.isEmpty()) {
                                                for (Lector l : listaLectores) {
                                                    String jsonActivar = "{\"type\":\"status\",\"id\":\"" + l.getIdLector() + "\",\"nuevoEstado\":\"ACTIVO\"}";
                                                    String jsonSuspender = "{\"type\":\"status\",\"id\":\"" + l.getIdLector() + "\",\"nuevoEstado\":\"SUSPENDIDO\"}";
                                                    String jsonInactivar = "{\"type\":\"status\",\"id\":\"" + l.getIdLector() + "\",\"nuevoEstado\":\"INACTIVO\"}";
                                            %>
                                            <tr>
                                                <td class="text-nowrap">
                                                    <div class="fw-semibold text-primary"><%= HtmlUtil.esc(l.getCodigoLector()) %></div>
                                                    <div class="small text-muted">DNI: <%= HtmlUtil.esc(l.getDni()) %></div>
                                                </td>
                                                <td>
                                                    <div class="fw-semibold text-dark"><%= HtmlUtil.esc(l.getNombreCompleto()) %></div>
                                                    <% if (l.getDireccion() != null && !l.getDireccion().isBlank()) { %>
                                                    <div class="small text-muted"><%= HtmlUtil.esc(l.getDireccion()) %></div>
                                                    <% } %>
                                                </td>
                                                <td>
                                                    <div class="small"><%= HtmlUtil.esc(l.getEmail()) %></div>
                                                    <div class="small text-muted"><i class="bi bi-telephone me-1"></i><%= HtmlUtil.esc(l.getTelefono()) %></div>
                                                </td>
                                                <td>
                                                    <etiquetas:estadoBadge estado="<%= l.getEstado() %>" />
                                                </td>
                                                <td class="text-end text-nowrap">
                                                    <a href="<%= HtmlUtil.esc(ctx) %>/LectorServlet?type=edit&id=<%= l.getIdLector() %>"
                                                       class="btn btn-sm btn-outline-primary"
                                                       title="Editar lector">
                                                        <i class="bi bi-pencil"></i>
                                                    </a>
                                                    <% if (!Lector.ESTADO_ACTIVO.equals(l.getEstado())) { %>
                                                    <button type="button"
                                                            class="btn btn-sm btn-outline-success"
                                                            data-confirm-action="<%= HtmlUtil.esc(ctx) %>/LectorServlet"
                                                            data-confirm-title="Activar lector"
                                                            data-confirm-message="El lector '<%= HtmlUtil.esc(l.getNombreCompleto()) %>' quedara habilitado para solicitar prestamos."
                                                            data-confirm-btn="Activar"
                                                            data-confirm-btn-class="btn-success"
                                                            data-confirm-fields="<%= HtmlUtil.esc(jsonActivar) %>"
                                                            title="Activar lector">
                                                        <i class="bi bi-check-circle"></i>
                                                    </button>
                                                    <% } %>
                                                    <% if (!Lector.ESTADO_SUSPENDIDO.equals(l.getEstado())) { %>
                                                    <button type="button"
                                                            class="btn btn-sm btn-outline-warning"
                                                            data-confirm-action="<%= HtmlUtil.esc(ctx) %>/LectorServlet"
                                                            data-confirm-title="Suspender lector"
                                                            data-confirm-message="El lector '<%= HtmlUtil.esc(l.getNombreCompleto()) %>' sera suspendido temporalmente y no podra solicitar nuevos prestamos."
                                                            data-confirm-btn="Suspender"
                                                            data-confirm-btn-class="btn-warning"
                                                            data-confirm-fields="<%= HtmlUtil.esc(jsonSuspender) %>"
                                                            title="Suspender lector">
                                                        <i class="bi bi-pause-circle"></i>
                                                    </button>
                                                    <% } %>
                                                    <% if (!Lector.ESTADO_INACTIVO.equals(l.getEstado())) { %>
                                                    <button type="button"
                                                            class="btn btn-sm btn-outline-danger"
                                                            data-confirm-action="<%= HtmlUtil.esc(ctx) %>/LectorServlet"
                                                            data-confirm-title="Inactivar lector"
                                                            data-confirm-message="Se dara de baja logica al lector '<%= HtmlUtil.esc(l.getNombreCompleto()) %>' conservando su historial. No procede si mantiene prestamos abiertos."
                                                            data-confirm-btn="Inactivar"
                                                            data-confirm-btn-class="btn-danger"
                                                            data-confirm-fields="<%= HtmlUtil.esc(jsonInactivar) %>"
                                                            title="Inactivar lector">
                                                        <i class="bi bi-slash-circle"></i>
                                                    </button>
                                                    <% } %>
                                                </td>
                                            </tr>
                                            <%  }
                                               } else { %>
                                            <tr>
                                                <td colspan="5">
                                                    <div class="empty-state">
                                                        <i class="bi bi-people"></i>
                                                        <p class="mb-0">No se encontraron lectores con los criterios ingresados.</p>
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
