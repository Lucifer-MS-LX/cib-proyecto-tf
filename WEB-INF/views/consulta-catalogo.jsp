<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="java.util.List" %>
<%@ page import="entidades.Categoria" %>
<%@ page import="entidades.Libro" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<Libro> listaLibros = (List<Libro>) request.getAttribute("listaLibros");
    @SuppressWarnings("unchecked")
    List<Categoria> categorias = (List<Categoria>) request.getAttribute("categorias");

    Integer totalEjemplares = (Integer) request.getAttribute("totalEjemplares");
    Integer totalDisponibles = (Integer) request.getAttribute("totalDisponibles");
    String filtroTitulo = (String) request.getAttribute("filtroTitulo");
    String filtroAutor = (String) request.getAttribute("filtroAutor");
    String filtroIsbn = (String) request.getAttribute("filtroIsbn");
    Integer filtroCategoriaId = (Integer) request.getAttribute("filtroCategoriaId");
    String filtroDisponibilidad = (String) request.getAttribute("filtroDisponibilidad");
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

                <!-- Panel de filtros multicriterio -->
                <section class="card card-clean mb-4">
                    <div class="card-header">
                        <i class="bi bi-funnel text-primary me-2"></i>Filtros de Consulta de Catalogo (Solo Lectura)
                    </div>
                    <div class="card-body">
                        <form action="<%= HtmlUtil.esc(ctx) %>/ConsultaServlet" method="get" class="row g-3 align-items-end">
                            <input type="hidden" name="type" value="catalogo">

                            <div class="col-md-4">
                                <label for="titulo" class="form-label small mb-1">Titulo</label>
                                <input type="text" class="form-control" id="titulo" name="titulo"
                                       value="<%= HtmlUtil.esc(filtroTitulo) %>" placeholder="Ej. Effective Java">
                            </div>
                            <div class="col-md-4">
                                <label for="autor" class="form-label small mb-1">Autor</label>
                                <input type="text" class="form-control" id="autor" name="autor"
                                       value="<%= HtmlUtil.esc(filtroAutor) %>" placeholder="Ej. Joshua Bloch">
                            </div>
                            <div class="col-md-4">
                                <label for="isbn" class="form-label small mb-1">ISBN</label>
                                <input type="text" class="form-control" id="isbn" name="isbn"
                                       value="<%= HtmlUtil.esc(filtroIsbn) %>" placeholder="Ej. 978-013...">
                            </div>

                            <div class="col-md-5">
                                <label for="categoriaId" class="form-label small mb-1">Categoria</label>
                                <select class="form-select" id="categoriaId" name="categoriaId">
                                    <option value="">Todas las categorias</option>
                                    <% if (categorias != null) {
                                        for (Categoria c : categorias) {
                                            boolean sel = filtroCategoriaId != null && filtroCategoriaId == c.getIdCategoria();
                                    %>
                                    <option value="<%= c.getIdCategoria() %>" <%= sel ? "selected" : "" %>>
                                        <%= HtmlUtil.esc(c.getNombre()) %> (<%= HtmlUtil.esc(c.getCodigo()) %>)<%= !c.isActivo() ? " [Inactiva]" : "" %>
                                    </option>
                                    <%  }
                                       } %>
                                </select>
                            </div>

                            <div class="col-md-4">
                                <label for="disponibilidad" class="form-label small mb-1">Disponibilidad</label>
                                <select class="form-select" id="disponibilidad" name="disponibilidad">
                                    <option value="">Todos los estados</option>
                                    <option value="DISPONIBLE" <%= "DISPONIBLE".equalsIgnoreCase(filtroDisponibilidad) ? "selected" : "" %>>Disponibles (stock &gt; 0)</option>
                                    <option value="AGOTADO" <%= "AGOTADO".equalsIgnoreCase(filtroDisponibilidad) ? "selected" : "" %>>Agotados (stock = 0)</option>
                                    <option value="INACTIVO" <%= "INACTIVO".equalsIgnoreCase(filtroDisponibilidad) ? "selected" : "" %>>Inactivos</option>
                                </select>
                            </div>

                            <div class="col-md-3 d-flex gap-2">
                                <button type="submit" class="btn btn-brand flex-grow-1">
                                    <i class="bi bi-search me-1"></i>Consultar
                                </button>
                                <a href="<%= HtmlUtil.esc(ctx) %>/ConsultaServlet?type=catalogo"
                                   class="btn btn-outline-secondary" title="Limpiar filtros">
                                    <i class="bi bi-arrow-counterclockwise"></i>
                                </a>
                            </div>
                        </form>
                    </div>
                </section>

                <!-- Resumen rapido de resultados -->
                <section class="row g-3 mb-4">
                    <div class="col-md-4">
                        <div class="card card-clean">
                            <div class="card-body py-3 d-flex justify-content-between align-items-center">
                                <div>
                                    <div class="small text-muted">Titulos encontrados</div>
                                    <div class="fs-4 fw-bold text-dark"><%= listaLibros != null ? listaLibros.size() : 0 %></div>
                                </div>
                                <i class="bi bi-book fs-2 text-primary opacity-75"></i>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card card-clean">
                            <div class="card-body py-3 d-flex justify-content-between align-items-center">
                                <div>
                                    <div class="small text-muted">Ejemplares totales</div>
                                    <div class="fs-4 fw-bold text-dark"><%= totalEjemplares != null ? totalEjemplares : 0 %></div>
                                </div>
                                <i class="bi bi-stack fs-2 text-secondary opacity-75"></i>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card card-clean">
                            <div class="card-body py-3 d-flex justify-content-between align-items-center">
                                <div>
                                    <div class="small text-muted">Ejemplares disponibles</div>
                                    <div class="fs-4 fw-bold text-success"><%= totalDisponibles != null ? totalDisponibles : 0 %></div>
                                </div>
                                <i class="bi bi-check2-square fs-2 text-success opacity-75"></i>
                            </div>
                        </div>
                    </div>
                </section>

                <!-- Tabla de resultados (solo lectura, sin botones de mantenimiento) -->
                <section class="card card-clean">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-search text-primary me-2"></i>Resultados de Catalogo y Disponibilidad</span>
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
                                        <th>Titulo y Editorial</th>
                                        <th>Autor</th>
                                        <th>Categoria</th>
                                        <th class="text-center">Stock Total</th>
                                        <th class="text-center">Disponible</th>
                                        <th class="text-center">Prestados</th>
                                        <th>Estado</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% if (listaLibros != null && !listaLibros.isEmpty()) {
                                        for (Libro l : listaLibros) {
                                            String estadoDisp = l.getEstadoDisponibilidad();
                                    %>
                                    <tr>
                                        <td class="small fw-semibold text-nowrap"><%= HtmlUtil.esc(l.getIsbn()) %></td>
                                        <td>
                                            <div class="fw-semibold text-dark"><%= HtmlUtil.esc(l.getTitulo()) %></div>
                                            <div class="small text-muted">
                                                <%= HtmlUtil.esc(l.getEditorial()) %>
                                                <% if (l.getAnioPublicacion() != null) { %>
                                                    (<%= l.getAnioPublicacion() %>)
                                                <% } %>
                                            </div>
                                        </td>
                                        <td class="small"><%= HtmlUtil.esc(l.getAutor()) %></td>
                                        <td><span class="badge bg-light text-dark border"><%= HtmlUtil.esc(l.getCategoriaNombre()) %></span></td>
                                        <td class="text-center fw-semibold"><%= l.getStockTotal() %></td>
                                        <td class="text-center fw-bold <%= l.getStockDisponible() == 0 ? "text-danger" : "text-success" %>">
                                            <%= l.getStockDisponible() %>
                                        </td>
                                        <td class="text-center text-muted"><%= l.getEjemplaresPrestados() %></td>
                                        <td><etiquetas:estadoBadge estado="<%= estadoDisp %>" /></td>
                                    </tr>
                                    <%  }
                                       } else { %>
                                    <tr>
                                        <td colspan="8">
                                            <div class="empty-state">
                                                <i class="bi bi-journal-x"></i>
                                                <p class="mb-0">No se encontraron libros que coincidan con los criterios de consulta.</p>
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
