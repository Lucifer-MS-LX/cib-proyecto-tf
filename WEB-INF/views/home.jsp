<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.DashboardKpiDTO" %>
<%@ page import="entidades.Libro" %>
<%@ page import="entidades.Prestamo" %>
<%@ page import="entidades.Rol" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String rol = (session != null) ? (String) session.getAttribute("rol") : "";
    boolean esAdmin = Rol.ADMINISTRADOR.equals(rol);

    DashboardKpiDTO kpis = (DashboardKpiDTO) request.getAttribute("kpis");
    if (kpis == null) {
        kpis = new DashboardKpiDTO();
    }

    @SuppressWarnings("unchecked")
    List<Libro> librosStockCritico = (List<Libro>) request.getAttribute("librosStockCritico");
    @SuppressWarnings("unchecked")
    List<Prestamo> prestamosRecientes = (List<Prestamo>) request.getAttribute("prestamosRecientes");

    Integer sesionesHttpActivas = (Integer) request.getAttribute("sesionesHttpActivas");
    Integer usuariosAutenticados = (Integer) request.getAttribute("usuariosAutenticados");
    String inicioAplicacion = (String) request.getAttribute("inicioAplicacion");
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

                <!-- KPIs principales obtenidos en tiempo real desde MySQL 8 -->
                <section class="row g-3 mb-4" aria-label="Indicadores principales">
                    <div class="col-sm-6 col-xl-3">
                        <div class="card kpi-card kpi-blue h-100">
                            <div class="card-body d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="small text-uppercase text-white-50 fw-semibold">Catalogo Activo</div>
                                    <div class="display-6 fw-bold my-1"><%= kpis.getLibrosActivos() %></div>
                                    <div class="small text-white-50">
                                        <%= kpis.getEjemplaresDisponibles() %> de <%= kpis.getTotalEjemplares() %> ejemplares disponibles
                                    </div>
                                </div>
                                <span class="kpi-icon-box"><i class="bi bi-journal-bookmark-fill"></i></span>
                            </div>
                        </div>
                    </div>

                    <div class="col-sm-6 col-xl-3">
                        <div class="card kpi-card kpi-teal h-100">
                            <div class="card-body d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="small text-uppercase text-white-50 fw-semibold">Lectores Activos</div>
                                    <div class="display-6 fw-bold my-1"><%= kpis.getLectoresActivos() %></div>
                                    <div class="small text-white-50">
                                        <%= kpis.getLectoresSuspendidos() %> suspendido(s)
                                    </div>
                                </div>
                                <span class="kpi-icon-box"><i class="bi bi-people-fill"></i></span>
                            </div>
                        </div>
                    </div>

                    <div class="col-sm-6 col-xl-3">
                        <div class="card kpi-card kpi-indigo h-100">
                            <div class="card-body d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="small text-uppercase text-white-50 fw-semibold">Prestamos Abiertos</div>
                                    <div class="display-6 fw-bold my-1"><%= kpis.getPrestamosAbiertos() %></div>
                                    <div class="small text-white-50">
                                        <%= kpis.getPrestamosDevueltos() %> devuelto(s) en historial
                                    </div>
                                </div>
                                <span class="kpi-icon-box"><i class="bi bi-arrow-left-right"></i></span>
                            </div>
                        </div>
                    </div>

                    <div class="col-sm-6 col-xl-3">
                        <div class="card kpi-card kpi-amber h-100">
                            <div class="card-body d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="small text-uppercase text-white-50 fw-semibold">Alertas Operativas</div>
                                    <div class="display-6 fw-bold my-1"><%= kpis.getPrestamosVencidos() %></div>
                                    <div class="small text-white-50">
                                        vencido(s) &middot; <%= kpis.getLibrosAgotados() %> libro(s) agotado(s)
                                    </div>
                                </div>
                                <span class="kpi-icon-box"><i class="bi bi-exclamation-diamond-fill"></i></span>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- Accesos rapidos segun rol -->
                <section class="card card-clean mb-4">
                    <div class="card-body d-flex flex-wrap align-items-center justify-content-between gap-3">
                        <div>
                            <h2 class="h6 fw-bold mb-1">Accesos rapidos de gestion</h2>
                            <p class="small text-muted mb-0">
                                Categorias activas: <strong><%= kpis.getCategoriasActivas() %></strong> &middot;
                                Ejemplares actualmente prestados: <strong><%= kpis.getEjemplaresPrestados() %></strong>
                            </p>
                        </div>
                        <div class="d-flex flex-wrap gap-2">
                            <% if (esAdmin) { %>
                            <a href="<%= HtmlUtil.esc(ctx) %>/CategoriaServlet?type=list" class="btn btn-outline-primary btn-sm">
                                <i class="bi bi-tags me-1"></i>Gestionar Categorias
                            </a>
                            <% } %>
                            <a href="<%= HtmlUtil.esc(ctx) %>/LibroServlet?type=list" class="btn btn-brand btn-sm">
                                <i class="bi bi-journal-plus me-1"></i>Gestionar Libros
                            </a>
                            <a href="<%= HtmlUtil.esc(ctx) %>/LectorServlet?type=list" class="btn btn-outline-primary btn-sm">
                                <i class="bi bi-person-plus me-1"></i>Gestionar Lectores
                            </a>
                        </div>
                    </div>
                </section>

                <% if (esAdmin) { %>
                <!-- Metricas en tiempo real de Tomcat (AppContextListener + SesionListener) -->
                <section class="card card-clean mb-4 border-primary border-opacity-25">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-activity text-primary me-2"></i>Monitoreo del Servidor (Listeners Tomcat)</span>
                        <span class="badge bg-primary-subtle text-primary">Solo Administrador</span>
                    </div>
                    <div class="card-body">
                        <div class="row g-3 text-center text-md-start">
                            <div class="col-md-4">
                                <div class="p-3 rounded-3 bg-light">
                                    <div class="small text-muted">Sesiones HTTP activas</div>
                                    <div class="fs-4 fw-bold text-dark">
                                        <%= sesionesHttpActivas != null ? sesionesHttpActivas : 0 %>
                                    </div>
                                    <div class="small text-muted">Total de sesiones creadas en Tomcat</div>
                                </div>
                            </div>
                            <div class="col-md-4">
                                <div class="p-3 rounded-3 bg-light">
                                    <div class="small text-muted">Usuarios autenticados</div>
                                    <div class="fs-4 fw-bold text-primary">
                                        <%= usuariosAutenticados != null ? usuariosAutenticados : 0 %>
                                    </div>
                                    <div class="small text-muted">Sesiones con inicio de sesion valido</div>
                                </div>
                            </div>
                            <div class="col-md-4">
                                <div class="p-3 rounded-3 bg-light">
                                    <div class="small text-muted">Aplicacion activa desde</div>
                                    <div class="fs-5 fw-semibold text-dark mt-1">
                                        <%= HtmlUtil.esc(inicioAplicacion) %>
                                    </div>
                                    <div class="small text-muted">Registrado por AppContextListener</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </section>
                <% } %>

                <div class="row g-4">
                    <!-- Custom Tag ResumenLibrosTag -->
                    <section class="col-lg-5">
                        <div class="card card-clean h-100">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <span><i class="bi bi-exclamation-circle text-warning me-2"></i>Libros con stock critico</span>
                                <a href="<%= HtmlUtil.esc(ctx) %>/LibroServlet?type=list" class="small text-decoration-none">Ver catalogo</a>
                            </div>
                            <div class="card-body">
                                <etiquetas:resumenLibros libros="<%= librosStockCritico %>" limite="5" />
                            </div>
                        </div>
                    </section>

                    <!-- Ultimos prestamos registrados en BD (solo lectura) -->
                    <section class="col-lg-7">
                        <div class="card card-clean h-100">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <span><i class="bi bi-clock-history text-primary me-2"></i>Prestamos recientes en base de datos</span>
                                <span class="small text-muted">Ultimos 5 registros</span>
                            </div>
                            <div class="card-body p-0">
                                <div class="table-responsive">
                                    <table class="table table-modern mb-0">
                                        <thead>
                                            <tr>
                                                <th>Codigo</th>
                                                <th>Lector</th>
                                                <th>Vencimiento</th>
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
                                                <td class="fw-semibold"><%= HtmlUtil.esc(p.getCodigoPrestamo()) %></td>
                                                <td>
                                                    <div><%= HtmlUtil.esc(p.getLectorNombre()) %></div>
                                                    <div class="small text-muted">DNI: <%= HtmlUtil.esc(p.getLectorDni()) %></div>
                                                </td>
                                                <td><%= HtmlUtil.esc(p.getFechaVencimiento()) %></td>
                                                <td class="text-center"><%= p.getTotalEjemplares() %></td>
                                                <td><etiquetas:estadoBadge estado="<%= estadoVisual %>" /></td>
                                            </tr>
                                            <%  }
                                               } else { %>
                                            <tr>
                                                <td colspan="5">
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
</body>
</html>
