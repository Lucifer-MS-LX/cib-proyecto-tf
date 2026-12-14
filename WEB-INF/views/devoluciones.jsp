<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.Prestamo" %>
<%@ page import="entidades.PrestamoDetalle" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";

    @SuppressWarnings("unchecked")
    List<Prestamo> prestamosAbiertos = (List<Prestamo>) request.getAttribute("prestamosAbiertos");
    Prestamo prestamoSel = (Prestamo) request.getAttribute("prestamoSeleccionado");
    String filtroQ = (String) request.getAttribute("filtroQ");

    int pendientesSel = 0;
    if (prestamoSel != null && prestamoSel.getDetalles() != null) {
        for (PrestamoDetalle det : prestamoSel.getDetalles()) {
            if (PrestamoDetalle.ESTADO_PRESTADO.equals(det.getEstadoDetalle())) {
                pendientesSel++;
            }
        }
    }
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
                    <!-- Columna izquierda: bandeja de prestamos abiertos (ACTIVO / PARCIAL) -->
                    <section class="col-xl-5">
                        <div class="card card-clean mb-3">
                            <div class="card-body">
                                <form action="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet" method="get" class="row g-2 align-items-end">
                                    <input type="hidden" name="type" value="devoluciones">
                                    <div class="col-8">
                                        <label for="filtroQ" class="form-label small mb-1">Buscar prestamo abierto</label>
                                        <input type="text"
                                               class="form-control"
                                               id="filtroQ"
                                               name="q"
                                               value="<%= HtmlUtil.esc(filtroQ) %>"
                                               placeholder="Codigo, DNI o nombre de lector...">
                                    </div>
                                    <div class="col-4 d-flex gap-1">
                                        <button type="submit" class="btn btn-brand flex-grow-1" title="Buscar">
                                            <i class="bi bi-search"></i>
                                        </button>
                                        <a href="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet?type=devoluciones"
                                           class="btn btn-outline-secondary"
                                           title="Limpiar">
                                            <i class="bi bi-arrow-counterclockwise"></i>
                                        </a>
                                    </div>
                                </form>
                            </div>
                        </div>

                        <div class="card card-clean">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <span><i class="bi bi-box-arrow-in-left text-primary me-2"></i>Prestamos Abiertos</span>
                                <span class="badge bg-light text-dark border">
                                    <%= prestamosAbiertos != null ? prestamosAbiertos.size() : 0 %> abierto(s)
                                </span>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>Prestamo</th>
                                                <th>Lector</th>
                                                <th>Estado</th>
                                                <th class="text-end">Accion</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% if (prestamosAbiertos != null && !prestamosAbiertos.isEmpty()) {
                                                for (Prestamo p : prestamosAbiertos) {
                                                    boolean activoFila = prestamoSel != null && prestamoSel.getIdPrestamo() == p.getIdPrestamo();
                                                    String estadoPers = p.getEstado();
                                            %>
                                            <tr class="<%= activoFila ? "table-primary" : "" %>">
                                                <td class="text-nowrap">
                                                    <div class="fw-semibold text-primary"><%= HtmlUtil.esc(p.getCodigoPrestamo()) %></div>
                                                    <div class="small text-muted">Vence: <%= HtmlUtil.esc(p.getFechaVencimiento()) %></div>
                                                </td>
                                                <td>
                                                    <div class="fw-semibold small text-dark"><%= HtmlUtil.esc(p.getLectorNombre()) %></div>
                                                    <div class="small text-muted">DNI: <%= HtmlUtil.esc(p.getLectorDni()) %></div>
                                                </td>
                                                <td>
                                                    <div class="d-flex flex-column gap-1 align-items-start">
                                                        <etiquetas:estadoBadge estado="<%= estadoPers %>" />
                                                        <% if (p.isVencido()) { %>
                                                        <etiquetas:estadoBadge estado="VENCIDO" texto="Vencido" />
                                                        <% } %>
                                                    </div>
                                                </td>
                                                <td class="text-end text-nowrap">
                                                    <a href="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet?type=devoluciones&id=<%= p.getIdPrestamo() %><%= (filtroQ != null && !filtroQ.isBlank()) ? "&q=" + HtmlUtil.esc(filtroQ) : "" %>"
                                                       class="btn btn-sm <%= activoFila ? "btn-brand" : "btn-outline-primary" %>">
                                                        <i class="bi bi-eye me-1"></i>Atender
                                                    </a>
                                                </td>
                                            </tr>
                                            <%  }
                                               } else { %>
                                            <tr>
                                                <td colspan="4">
                                                    <div class="empty-state py-4">
                                                        <i class="bi bi-check2-all"></i>
                                                        <p class="mb-0">No se encontraron prestamos abiertos con ese criterio.</p>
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

                    <!-- Columna derecha: detalle y registro de devolucion parcial o completa -->
                    <section class="col-xl-7">
                        <% if (prestamoSel != null) {
                            String estadoCab = prestamoSel.getEstado();
                            String textoVencido = "Vencido (" + prestamoSel.getDiasAtraso() + " d.)";
                        %>
                        <div class="card card-clean">
                            <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                                <div>
                                    <i class="bi bi-journal-check text-primary me-2"></i>
                                    <span>Prestamo <strong><%= HtmlUtil.esc(prestamoSel.getCodigoPrestamo()) %></strong></span>
                                </div>
                                <div class="d-flex align-items-center gap-2">
                                    <etiquetas:estadoBadge estado="<%= estadoCab %>" />
                                    <% if (prestamoSel.isVencido()) { %>
                                    <etiquetas:estadoBadge estado="VENCIDO" texto="<%= textoVencido %>" />
                                    <% } %>
                                </div>
                            </div>
                            <div class="card-body">
                                <div class="row g-3 mb-3 pb-3 border-bottom">
                                    <div class="col-md-5">
                                        <div class="small text-muted">Lector</div>
                                        <div class="fw-semibold"><%= HtmlUtil.esc(prestamoSel.getLectorNombre()) %></div>
                                        <div class="small text-muted">
                                            <%= HtmlUtil.esc(prestamoSel.getLectorCodigo()) %> &middot; DNI: <%= HtmlUtil.esc(prestamoSel.getLectorDni()) %>
                                        </div>
                                    </div>
                                    <div class="col-md-3">
                                        <div class="small text-muted">Prestamo / Vencimiento</div>
                                        <div class="fw-semibold small"><%= HtmlUtil.esc(prestamoSel.getFechaPrestamo()) %></div>
                                        <div class="small <%= prestamoSel.isVencido() ? "text-danger fw-semibold" : "text-muted" %>">
                                            Vence: <%= HtmlUtil.esc(prestamoSel.getFechaVencimiento()) %>
                                        </div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="small text-muted">Estado de cierre</div>
                                        <div class="fw-semibold small">
                                            <%= prestamoSel.getFechaCierre() != null
                                                    ? "Cerrado el " + HtmlUtil.esc(prestamoSel.getFechaCierre())
                                                    : pendientesSel + " ejemplar(es) pendiente(s)" %>
                                        </div>
                                        <div class="small text-muted">Atendido por: <%= HtmlUtil.esc(prestamoSel.getUsuarioNombre()) %></div>
                                    </div>
                                </div>

                                <% if (pendientesSel > 0) { %>
                                <form action="<%= HtmlUtil.esc(ctx) %>/PrestamoServlet" method="post" class="needs-validation" novalidate>
                                    <input type="hidden" name="type" value="returnItems">
                                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">
                                    <input type="hidden" name="idPrestamo" value="<%= prestamoSel.getIdPrestamo() %>">

                                    <div class="table-responsive mb-3">
                                        <table class="table table-modern mb-0">
                                            <thead>
                                                <tr>
                                                    <th style="width: 44px;" class="text-center">Dev.</th>
                                                    <th>ISBN</th>
                                                    <th>Libro</th>
                                                    <th class="text-center">Cant.</th>
                                                    <th>Estado detalle</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <% for (PrestamoDetalle d : prestamoSel.getDetalles()) {
                                                    boolean pendiente = PrestamoDetalle.ESTADO_PRESTADO.equals(d.getEstadoDetalle());
                                                    String textoEst = pendiente ? "Prestado" : "";
                                                %>
                                                <tr>
                                                    <td class="text-center">
                                                        <% if (pendiente) { %>
                                                        <input type="checkbox"
                                                               class="form-check-input"
                                                               name="detalleId"
                                                               value="<%= d.getIdDetalle() %>"
                                                               aria-label="Seleccionar libro para devolucion">
                                                        <% } else { %>
                                                        <i class="bi bi-check2 text-success" title="Ya devuelto"></i>
                                                        <% } %>
                                                    </td>
                                                    <td class="small fw-semibold text-nowrap"><%= HtmlUtil.esc(d.getLibroIsbn()) %></td>
                                                    <td>
                                                        <div class="fw-semibold text-dark"><%= HtmlUtil.esc(d.getLibroTitulo()) %></div>
                                                        <div class="small text-muted"><%= HtmlUtil.esc(d.getLibroAutor()) %></div>
                                                        <% if (!pendiente && d.getFechaDevolucionReal() != null) { %>
                                                        <div class="small text-success">
                                                            Devuelto el <%= HtmlUtil.esc(d.getFechaDevolucionReal()) %>
                                                            <% if (d.getObservacionDevolucion() != null && !d.getObservacionDevolucion().isBlank()) { %>
                                                                &middot; <%= HtmlUtil.esc(d.getObservacionDevolucion()) %>
                                                            <% } %>
                                                        </div>
                                                        <% } %>
                                                    </td>
                                                    <td class="text-center fw-semibold"><%= d.getCantidad() %></td>
                                                    <td><etiquetas:estadoBadge estado="<%= d.getEstadoDetalle() %>" texto="<%= textoEst %>" /></td>
                                                </tr>
                                                <% } %>
                                            </tbody>
                                        </table>
                                    </div>

                                    <div class="mb-3">
                                        <label for="observacionDevolucion" class="form-label">Observacion de devolucion</label>
                                        <input type="text"
                                               class="form-control"
                                               id="observacionDevolucion"
                                               name="observacionDevolucion"
                                               maxlength="200"
                                               placeholder="Ej. Ejemplar(es) devueltos en buen estado (opcional)">
                                    </div>

                                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pt-2 border-top">
                                        <div class="small text-muted">
                                            Marque uno o varios ejemplares para devolucion <strong>parcial</strong> o <strong>completa</strong>.
                                        </div>
                                        <button type="submit" class="btn btn-brand">
                                            <i class="bi bi-box-arrow-in-left me-1"></i>Registrar Devolucion
                                        </button>
                                    </div>
                                </form>
                                <% } else { %>
                                <div class="alert alert-success d-flex align-items-center gap-2 mb-3">
                                    <i class="bi bi-check-circle-fill"></i>
                                    <div>Este prestamo ya tiene todos sus ejemplares devueltos y se encuentra cerrado.</div>
                                </div>
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>ISBN</th>
                                                <th>Libro</th>
                                                <th>Devolucion real</th>
                                                <th>Estado</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% for (PrestamoDetalle d : prestamoSel.getDetalles()) { %>
                                            <tr>
                                                <td class="small fw-semibold text-nowrap"><%= HtmlUtil.esc(d.getLibroIsbn()) %></td>
                                                <td>
                                                    <div class="fw-semibold"><%= HtmlUtil.esc(d.getLibroTitulo()) %></div>
                                                    <% if (d.getObservacionDevolucion() != null && !d.getObservacionDevolucion().isBlank()) { %>
                                                    <div class="small text-muted"><%= HtmlUtil.esc(d.getObservacionDevolucion()) %></div>
                                                    <% } %>
                                                </td>
                                                <td class="small"><%= HtmlUtil.esc(d.getFechaDevolucionReal()) %></td>
                                                <td><etiquetas:estadoBadge estado="<%= d.getEstadoDetalle() %>" /></td>
                                            </tr>
                                            <% } %>
                                        </tbody>
                                    </table>
                                </div>
                                <% } %>
                            </div>
                        </div>
                        <% } else { %>
                        <div class="card card-clean">
                            <div class="card-body">
                                <div class="empty-state py-5">
                                    <i class="bi bi-arrow-left-circle"></i>
                                    <h2 class="h6 fw-bold text-dark">Seleccione un prestamo abierto</h2>
                                    <p class="mb-0 small">Elija un prestamo de la bandeja izquierda para revisar sus ejemplares pendientes y registrar su devolucion parcial o completa.</p>
                                </div>
                            </div>
                        </div>
                        <% } %>
                    </section>
                </div>
            </main>

            <jsp:include page="/WEB-INF/views/snippets/footer.jsp" />
        </div>
    </div>
</body>
</html>
