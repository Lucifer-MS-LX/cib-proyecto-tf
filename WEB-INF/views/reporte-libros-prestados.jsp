<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.ReporteLibroPrestadoDTO" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<ReporteLibroPrestadoDTO> filas = (List<ReporteLibroPrestadoDTO>) request.getAttribute("filasReporte");

    String fechaDesde = (String) request.getAttribute("fechaDesde");
    String fechaHasta = (String) request.getAttribute("fechaHasta");
    String fechaEmision = (String) request.getAttribute("fechaEmision");
    String usuarioEmisor = (String) request.getAttribute("usuarioEmisor");

    Integer sumTitulos = (Integer) request.getAttribute("sumTitulos");
    Integer sumEjemplares = (Integer) request.getAttribute("sumEjemplares");
    Integer sumActuales = (Integer) request.getAttribute("sumActuales");
    Integer sumDevueltos = (Integer) request.getAttribute("sumDevueltos");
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
                    <h2 class="h4 fw-bold mb-1">BiblioSystem &mdash; Reporte de Libros Mas Prestados</h2>
                    <div class="small text-muted">
                        Periodo evaluado: <strong><%= HtmlUtil.esc(fechaDesde) %></strong> al <strong><%= HtmlUtil.esc(fechaHasta) %></strong> &middot;
                        Emitido el: <strong><%= HtmlUtil.esc(fechaEmision) %></strong> &middot;
                        Emisor: <strong><%= HtmlUtil.esc(usuarioEmisor) %></strong>
                    </div>
                </div>

                <!-- Filtros y exportacion -->
                <section class="card card-clean mb-4 no-print">
                    <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <span><i class="bi bi-calendar-range text-primary me-2"></i>Parametros del Reporte</span>
                        <div class="d-flex flex-wrap gap-2">
                            <a href="<%= HtmlUtil.esc(ctx) %>/ReporteServlet?type=librosCsv&desde=<%= HtmlUtil.esc(fechaDesde) %>&hasta=<%= HtmlUtil.esc(fechaHasta) %>"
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
                            <input type="hidden" name="type" value="libros">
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
                                    <i class="bi bi-trophy me-1"></i>Generar Ranking
                                </button>
                                <a href="<%= HtmlUtil.esc(ctx) %>/ReporteServlet?type=libros"
                                   class="btn btn-outline-secondary" title="Ultimos 30 dias">
                                    <i class="bi bi-arrow-counterclockwise"></i>
                                </a>
                            </div>
                        </form>
                    </div>
                </section>

                <!-- KPIs del ranking -->
                <section class="row g-3 mb-4">
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Titulos con circulacion</div>
                                <div class="fs-3 fw-bold text-primary"><%= sumTitulos != null ? sumTitulos : 0 %></div>
                                <div class="small text-muted">Libros distintos prestados</div>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Total ejemplares prestados</div>
                                <div class="fs-3 fw-bold text-dark"><%= sumEjemplares != null ? sumEjemplares : 0 %></div>
                                <div class="small text-muted">Acumulado historico del periodo</div>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Actualmente prestados</div>
                                <div class="fs-3 fw-bold text-warning-emphasis"><%= sumActuales != null ? sumActuales : 0 %></div>
                                <div class="small text-muted">Aun pendientes de devolucion</div>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6 col-xl-3">
                        <div class="card card-clean h-100">
                            <div class="card-body py-3">
                                <div class="small text-muted">Ejemplares devueltos</div>
                                <div class="fs-3 fw-bold text-success"><%= sumDevueltos != null ? sumDevueltos : 0 %></div>
                                <div class="small text-muted">Incluidos en el total historico</div>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- Tabla ranking de libros mas prestados -->
                <section class="card card-clean">
                    <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <span><i class="bi bi-trophy text-primary me-2"></i>Ranking de Libros Mas Prestados (<%= HtmlUtil.esc(fechaDesde) %> al <%= HtmlUtil.esc(fechaHasta) %>)</span>
                        <span class="small text-muted no-print">Emitido: <%= HtmlUtil.esc(fechaEmision) %></span>
                    </div>
                    <div class="card-body p-0">
                        <div class="table-responsive">
                            <table class="table table-modern mb-0">
                                <thead>
                                    <tr>
                                        <th class="text-center" style="width: 56px;">#</th>
                                        <th>ISBN</th>
                                        <th>Libro y Autor</th>
                                        <th>Categoria</th>
                                        <th class="text-center">Ejemplares Prestados</th>
                                        <th class="text-center">En Prestamo</th>
                                        <th class="text-center">Devueltos</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% if (filas != null && !filas.isEmpty()) {
                                        for (int i = 0; i < filas.size(); i++) {
                                            ReporteLibroPrestadoDTO f = filas.get(i);
                                    %>
                                    <tr>
                                        <td class="text-center fw-bold text-muted"><%= i + 1 %></td>
                                        <td class="small fw-semibold text-nowrap"><%= HtmlUtil.esc(f.getIsbn()) %></td>
                                        <td>
                                            <div class="fw-semibold text-dark"><%= HtmlUtil.esc(f.getTitulo()) %></div>
                                            <div class="small text-muted"><%= HtmlUtil.esc(f.getAutor()) %></div>
                                        </td>
                                        <td><span class="badge bg-light text-dark border"><%= HtmlUtil.esc(f.getCategoriaNombre()) %></span></td>
                                        <td class="text-center fw-bold text-primary fs-6"><%= f.getTotalEjemplaresPrestados() %></td>
                                        <td class="text-center"><%= f.getActualmentePrestados() %></td>
                                        <td class="text-center text-success fw-semibold"><%= f.getDevueltos() %></td>
                                    </tr>
                                    <%  }
                                       } else { %>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <i class="bi bi-journal-x"></i>
                                                <p class="mb-0">No existen prestamos registrados en el rango de fechas seleccionado.</p>
                                            </div>
                                        </td>
                                    </tr>
                                    <% } %>
                                </tbody>
                                <% if (filas != null && !filas.isEmpty()) { %>
                                <tfoot class="table-light fw-bold">
                                    <tr>
                                        <td colspan="4">TOTAL PERIODO (<%= sumTitulos != null ? sumTitulos : 0 %> titulo(s))</td>
                                        <td class="text-center text-primary"><%= sumEjemplares != null ? sumEjemplares : 0 %></td>
                                        <td class="text-center"><%= sumActuales != null ? sumActuales : 0 %></td>
                                        <td class="text-center text-success"><%= sumDevueltos != null ? sumDevueltos : 0 %></td>
                                    </tr>
                                </tfoot>
                                <% } %>
                            </table>
                        </div>
                    </div>
                    <div class="card-footer bg-white small text-muted">
                        Contabiliza todos los detalles no anulados del periodo (tanto ejemplares actualmente prestados como devueltos).
                    </div>
                </section>
            </main>

            <jsp:include page="/WEB-INF/views/snippets/footer.jsp" />
        </div>
    </div>
</body>
</html>
