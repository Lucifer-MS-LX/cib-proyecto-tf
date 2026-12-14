<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.Prestamo" %>
<%@ page import="entidades.PrestamoDetalle" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<Prestamo> listaPrestamos = (List<Prestamo>) request.getAttribute("listaPrestamos");

    String filtroCodigo = (String) request.getAttribute("filtroCodigo");
    String filtroLector = (String) request.getAttribute("filtroLector");
    String filtroDesde = (String) request.getAttribute("filtroDesde");
    String filtroHasta = (String) request.getAttribute("filtroHasta");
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

                <!-- Filtros multicriterio de historial de prestamos -->
                <section class="card card-clean mb-4">
                    <div class="card-header">
                        <i class="bi bi-funnel text-primary me-2"></i>Filtros de Historial de Prestamos (Solo Lectura)
                    </div>
                    <div class="card-body">
                        <form action="<%= HtmlUtil.esc(ctx) %>/ConsultaServlet" method="get" class="row g-3 align-items-end">
                            <input type="hidden" name="type" value="prestamos">

                            <div class="col-md-3">
                                <label for="codigo" class="form-label small mb-1">Codigo de prestamo</label>
                                <input type="text" class="form-control" id="codigo" name="codigo"
                                       value="<%= HtmlUtil.esc(filtroCodigo) %>" placeholder="Ej. PRE-2026-0001">
                            </div>

                            <div class="col-md-3">
                                <label for="lector" class="form-label small mb-1">Lector (codigo, DNI o nombre)</label>
                                <input type="text" class="form-control" id="lector" name="lector"
                                       value="<%= HtmlUtil.esc(filtroLector) %>" placeholder="Ej. LEC-2026 o DNI">
                            </div>

                            <div class="col-md-2">
                                <label for="desde" class="form-label small mb-1">Fecha desde</label>
                                <input type="date" class="form-control" id="desde" name="desde"
                                       value="<%= HtmlUtil.esc(filtroDesde) %>">
                            </div>

                            <div class="col-md-2">
                                <label for="hasta" class="form-label small mb-1">Fecha hasta</label>
                                <input type="date" class="form-control" id="hasta" name="hasta"
                                       value="<%= HtmlUtil.esc(filtroHasta) %>">
                            </div>

                            <div class="col-md-2">
                                <label for="estado" class="form-label small mb-1">Estado</label>
                                <select class="form-select" id="estado" name="estado">
                                    <option value="">Todos</option>
                                    <optgroup label="Estados persistidos (BD)">
                                        <option value="ACTIVO" <%= "ACTIVO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Activo</option>
                                        <option value="PARCIAL" <%= "PARCIAL".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Parcial</option>
                                        <option value="DEVUELTO" <%= "DEVUELTO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Devuelto</option>
                                        <option value="ANULADO" <%= "ANULADO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Anulado</option>
                                    </optgroup>
                                    <optgroup label="Estado calculado">
                                        <option value="VENCIDO" <%= "VENCIDO".equalsIgnoreCase(filtroEstado) ? "selected" : "" %>>Vencido (calculado)</option>
                                    </optgroup>
                                </select>
                            </div>

                            <div class="col-12 d-flex justify-content-between align-items-center flex-wrap gap-2">
                                <small class="text-muted">
                                    <i class="bi bi-info-circle me-1"></i>
                                    <strong>Nota:</strong> Los estados <code>ACTIVO</code>, <code>PARCIAL</code>, <code>DEVUELTO</code> y <code>ANULADO</code> se almacenan en BD;
                                    <strong>Vencido</strong> se calcula dinamicamente cuando un prestamo abierto supera su fecha de vencimiento.
                                </small>
                                <div class="d-flex gap-2">
                                    <button type="submit" class="btn btn-brand">
                                        <i class="bi bi-search me-1"></i>Consultar
                                    </button>
                                    <a href="<%= HtmlUtil.esc(ctx) %>/ConsultaServlet?type=prestamos"
                                       class="btn btn-outline-secondary">
                                        <i class="bi bi-arrow-counterclockwise me-1"></i>Limpiar
                                    </a>
                                </div>
                            </div>
                        </form>
                    </div>
                </section>

                <!-- Resultados del historial con detalle de libros y devoluciones -->
                <section class="card card-clean">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-clock-history text-primary me-2"></i>Historial de Prestamos y Detalle de Ejemplares</span>
                        <span class="badge bg-light text-dark border">
                            <%= listaPrestamos != null ? listaPrestamos.size() : 0 %> prestamo(s)
                        </span>
                    </div>
                    <div class="card-body p-0">
                        <div class="table-responsive">
                            <table class="table table-modern mb-0">
                                <thead>
                                    <tr>
                                        <th>Codigo y Fechas</th>
                                        <th>Lector y Operador</th>
                                        <th>Estado BD / Calculado</th>
                                        <th>Detalle de Libros y Devolucion</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% if (listaPrestamos != null && !listaPrestamos.isEmpty()) {
                                        for (Prestamo p : listaPrestamos) {
                                            String estadoBd = p.getEstado();
                                            String textoVenc = "Vencido (" + p.getDiasAtraso() + " d.)";
                                    %>
                                    <tr>
                                        <td class="text-nowrap">
                                            <div class="fw-bold text-primary"><%= HtmlUtil.esc(p.getCodigoPrestamo()) %></div>
                                            <div class="small text-muted">Prestamo: <%= HtmlUtil.esc(p.getFechaPrestamo()) %></div>
                                            <div class="small <%= p.isVencido() ? "text-danger fw-semibold" : "text-muted" %>">
                                                Vence: <%= HtmlUtil.esc(p.getFechaVencimiento()) %>
                                            </div>
                                            <% if (p.getFechaCierre() != null) { %>
                                            <div class="small text-success">Cierre: <%= HtmlUtil.esc(p.getFechaCierre()) %></div>
                                            <% } %>
                                        </td>
                                        <td>
                                            <div class="fw-semibold text-dark"><%= HtmlUtil.esc(p.getLectorNombre()) %></div>
                                            <div class="small text-muted">
                                                <%= HtmlUtil.esc(p.getLectorCodigo()) %> &middot; DNI: <%= HtmlUtil.esc(p.getLectorDni()) %>
                                            </div>
                                            <div class="small text-muted">Atendido por: <%= HtmlUtil.esc(p.getUsuarioNombre()) %></div>
                                            <% if (p.getObservacion() != null && !p.getObservacion().isBlank()) { %>
                                            <div class="small text-secondary fst-italic mt-1">"<%= HtmlUtil.esc(p.getObservacion()) %>"</div>
                                            <% } %>
                                        </td>
                                        <td>
                                            <div class="d-flex flex-column gap-1 align-items-start">
                                                <etiquetas:estadoBadge estado="<%= estadoBd %>" />
                                                <% if (p.isVencido()) { %>
                                                <etiquetas:estadoBadge estado="VENCIDO" texto="<%= textoVenc %>" />
                                                <% } %>
                                                <span class="small text-muted"><%= p.getTotalEjemplares() %> ejemplar(es)</span>
                                            </div>
                                        </td>
                                        <td>
                                            <% if (p.getDetalles() != null && !p.getDetalles().isEmpty()) { %>
                                            <ul class="list-unstyled mb-0 small">
                                                <% for (PrestamoDetalle d : p.getDetalles()) {
                                                    String textoEstDet = PrestamoDetalle.ESTADO_PRESTADO.equals(d.getEstadoDetalle()) ? "Prestado" : "";
                                                %>
                                                <li class="py-1 border-bottom border-light">
                                                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                                                        <div>
                                                            <span class="fw-semibold text-dark"><%= HtmlUtil.esc(d.getLibroTitulo()) %></span>
                                                            <span class="text-muted"> (<%= HtmlUtil.esc(d.getLibroIsbn()) %>)</span>
                                                        </div>
                                                        <etiquetas:estadoBadge estado="<%= d.getEstadoDetalle() %>" texto="<%= textoEstDet %>" />
                                                    </div>
                                                    <% if (d.getFechaDevolucionReal() != null) { %>
                                                    <div class="text-success">
                                                        Devuelto el <%= HtmlUtil.esc(d.getFechaDevolucionReal()) %>
                                                        <% if (d.getObservacionDevolucion() != null && !d.getObservacionDevolucion().isBlank()) { %>
                                                            &middot; <%= HtmlUtil.esc(d.getObservacionDevolucion()) %>
                                                        <% } %>
                                                    </div>
                                                    <% } %>
                                                </li>
                                                <% } %>
                                            </ul>
                                            <% } else { %>
                                            <span class="text-muted small">Sin detalle registrado.</span>
                                            <% } %>
                                        </td>
                                    </tr>
                                    <%  }
                                       } else { %>
                                    <tr>
                                        <td colspan="4">
                                            <div class="empty-state">
                                                <i class="bi bi-clock-history"></i>
                                                <p class="mb-0">No se encontraron prestamos que coincidan con los filtros seleccionados.</p>
                                            </div>
                                        </td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </section>
            </main>

            <jsp:include page="/WEB-INF/views/snippets/footer.jsp" />
        </div>
    </div>
</body>
</html>
