<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.ReportePrestamoPeriodoDTO" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<ReportePrestamoPeriodoDTO> filas = (List<ReportePrestamoPeriodoDTO>) request.getAttribute("filasReporte");

    String fechaDesde = (String) request.getAttribute("fechaDesde");
    String fechaHasta = (String) request.getAttribute("fechaHasta");
    String fechaEmision = (String) request.getAttribute("fechaEmision");
    String usuarioEmisor = (String) request.getAttribute("usuarioEmisor");

    Integer sumPrestamos = (Integer) request.getAttribute("sumPrestamos");
    Integer sumEjemplares = (Integer) request.getAttribute("sumEjemplares");
    Integer sumActivos = (Integer) request.getAttribute("sumActivos");
    Integer sumParciales = (Integer) request.getAttribute("sumParciales");
    Integer sumDevueltos = (Integer) request.getAttribute("sumDevueltos");
    Integer sumAnulados = (Integer) request.getAttribute("sumAnulados");
    Integer sumVencidos = (Integer) request.getAttribute("sumVencidos");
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

                <!-- Encabezado exclusivo para impresion -->
                <div class="print-only mb-3 pb-2 border-bottom">
                    <h2 class="h4 fw-bold mb-1">BiblioSystem &mdash; Reporte de Prestamos por Periodo</h2>
                    <div class="small text-muted">
                        Periodo evaluado: <strong><%= HtmlUtil.esc(fechaDesde) %></strong> al <strong><%= HtmlUtil.esc(fechaHasta) %></strong> &middot;
                        Emitido el: <strong><%= HtmlUtil.esc(fechaEmision) %></strong> &middot;
                        Emisor: <strong><%= HtmlUtil.esc(usuarioEmisor) %></strong>
                    </div>
                </div>

                <!-- Filtros y acciones de exportacion -->
                <section class="card card-clean mb-4 no-print">
                    <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <span><i class="bi bi-calendar-range text-primary me-2"></i>Parametros del Reporte</span>
                        <div class="d-flex flex-wrap gap-2">
                            <a href="<%= HtmlUtil.esc(ctx) %>/ReporteServlet?type=periodoCsv&desde=<%= HtmlUtil.esc(fechaDesde) %>&hasta=<%= HtmlUtil.esc(fechaHasta) %>"
                               class="btn btn-sm btn-outline-success">
                                <i class="bi bi-file-earmark-spreadsheet me-1"></i>Exportar CSV (Excel)
                            </a>
                            <button type="button" class="btn btn-sm btn-outline-secondary" onclick="window.print()">
                                <i class="bi bi-printer me-1"></i>Imprimir / PDF
                            </button>
                        </div>
                    </div>
                    <div class="card-body">
                        <form action="<%= HtmlUtil.esc(ctx) %>/ReporteServlet" method="get" class="row g-3 align-items-end">
                            <input type="hidden" name="type" value="periodo">
                            <div class="col-md-4">
                                <label for="desde" class="form-label small mb-1">Fecha desde <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" id="desde" name="desde"
                                       value="<%= HtmlUtil.esc(fechaDesde) %>" required>
                            </div>
                            <div class="col-md-4">
                                <label for="hasta" class="form-label small mb-1">Fecha hasta <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" id="hasta" name="hasta"
                                       value="<%= HtmlUtil.esc(fechaHasta) %>" required>
                            </div>
                            <div class="col-md-4 d-flex gap-2">
                                <button type="submit" class="btn btn-brand flex-grow-1">
                                    <i class="bi bi-bar-chart-line me-1"></i>Generar Reporte
                                </button>
                                <a href="<%= HtmlUtil.esc(ctx) %>/ReporteServlet?type=periodo"
                                   class="btn btn-outline-secondary" title="Ultimos 30 dias">
                                    <i class="bi bi-arrow-counterclockwise"></i>
                                </a>
                            </div>
                        </form>
                    </div>
                </section>

                <!-- KPIs consolidados del periodo -->
                <section class="row g-3 mb-4">
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Total de prestamos</div>
                                <div class="fs-3 fw-bold text-primary"><%= sumPrestamos != null ? sumPrestamos : 0 %></div>
                                <div class="small text-muted"><%= sumEjemplares != null ? sumEjemplares : 0 %> ejemplar(es) totales</div>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Activos / Parciales</div>
                                <div class="fs-3 fw-bold text-dark">
                                    <%= (sumActivos != null ? sumActivos : 0) + (sumParciales != null ? sumParciales : 0) %>
                                </div>
                                <div class="small text-muted">
                                    <%= sumActivos != null ? sumActivos : 0 %> activo(s) &middot; <%= sumParciales != null ? sumParciales : 0 %> parcial(es)
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Devueltos (cerrados)</div>
                                <div class="fs-3 fw-bold text-success"><%= sumDevueltos != null ? sumDevueltos : 0 %></div>
                                <div class="small text-muted"><%= sumAnulados != null ? sumAnulados : 0 %> anulado(s)</div>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Vencidos (calculado)</div>
                                <div class="fs-3 fw-bold text-danger"><%= sumVencidos != null ? sumVencidos : 0 %></div>
                                <div class="small text-muted">Abiertos con vencimiento pasado</div>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- Tabla consolidada agrupada por fecha_prestamo -->
                <section class="card card-clean">
                    <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <span><i class="bi bi-table text-primary me-2"></i>Consolidado Diario de Prestamos (<%= HtmlUtil.esc(fechaDesde) %> al <%= HtmlUtil.esc(fechaHasta) %>)</span>
                        <span class="small text-muted no-print">Emitido: <%= HtmlUtil.esc(fechaEmision) %></span>
                    </div>
                    <div class="card-body p-0">
                        <div class="table-responsive">
                            <table class="table table-modern mb-0">
                                <thead>
                                    <tr>
                                        <th>Fecha de Prestamo</th>
                                        <th class="text-center">Total Prestamos</th>
                                        <th class="text-center">Ejemplares</th>
                                        <th class="text-center">Activos</th>
                                        <th class="text-center">Parciales</th>
                                        <th class="text-center">Devueltos</th>
                                        <th class="text-center">Anulados</th>
                                        <th class="text-center">Vencidos*</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% if (filas != null && !filas.isEmpty()) {
                                        for (ReportePrestamoPeriodoDTO f : filas) { %>
                                    <tr>
                                        <td class="fw-semibold"><%= HtmlUtil.esc(f.getFechaPrestamo()) %></td>
                                        <td class="text-center fw-bold text-primary"><%= f.getTotalPrestamos() %></td>
                                        <td class="text-center fw-semibold"><%= f.getTotalEjemplares() %></td>
                                        <td class="text-center"><%= f.getActivos() %></td>
                                        <td class="text-center"><%= f.getParciales() %></td>
                                        <td class="text-center text-success fw-semibold"><%= f.getDevueltos() %></td>
                                        <td class="text-center text-muted"><%= f.getAnulados() %></td>
                                        <td class="text-center <%= f.getVencidos() > 0 ? "text-danger fw-bold" : "text-muted" %>"><%= f.getVencidos() %></td>
                                    </tr>
                                    <%  }
                                       } else { %>
                                    <tr>
                                        <td colspan="8">
                                            <div class="empty-state">
                                                <i class="bi bi-calendar-x"></i>
                                                <p class="mb-0">No se registraron prestamos en el rango de fechas seleccionado.</p>
                                            </div>
                                        </td>
                                    </tr>
                                    <% } %>
                                </tbody>
                                <% if (filas != null && !filas.isEmpty()) { %>
                                <tfoot class="table-light fw-bold">
                                    <tr>
                                        <td>TOTAL PERIODO</td>
                                        <td class="text-center text-primary"><%= sumPrestamos != null ? sumPrestamos : 0 %></td>
                                        <td class="text-center"><%= sumEjemplares != null ? sumEjemplares : 0 %></td>
                                        <td class="text-center"><%= sumActivos != null ? sumActivos : 0 %></td>
                                        <td class="text-center"><%= sumParciales != null ? sumParciales : 0 %></td>
                                        <td class="text-center text-success"><%= sumDevueltos != null ? sumDevueltos : 0 %></td>
                                        <td class="text-center text-muted"><%= sumAnulados != null ? sumAnulados : 0 %></td>
                                        <td class="text-center text-danger"><%= sumVencidos != null ? sumVencidos : 0 %></td>
                                    </tr>
                                </tfoot>
                                <% } %>
                            </table>
                        </div>
                    </div>
                    <div class="card-footer bg-white small text-muted">
                        * <strong>Vencidos</strong> es un indicador calculado (subconjunto de prestamos <code>ACTIVO</code> o <code>PARCIAL</code> con fecha de vencimiento anterior a hoy); no se suma aparte sobre <em>Total Prestamos</em>.
                    </div>
                </section>
            </main>

            <jsp:include page="/WEB-INF/views/snippets/footer.jsp" />
        </div>
    </div>
</body>
</html>
