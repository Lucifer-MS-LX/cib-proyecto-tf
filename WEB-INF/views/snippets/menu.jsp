<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entidades.Rol" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctxMenu = request.getContextPath();
    String rolMenu = (session != null) ? (String) session.getAttribute("rol") : "";
    boolean esAdminMenu = Rol.ADMINISTRADOR.equals(rolMenu);
    String modActivo = (String) request.getAttribute("moduloActivo");
    if (modActivo == null) {
        modActivo = "";
    }
    String csrfMenu = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
%>

<!-- Sidebar Desktop -->
<aside class="app-sidebar" aria-label="Menu principal">
    <div class="sidebar-brand d-flex align-items-center gap-3">
        <span class="sidebar-brand-icon"><i class="bi bi-book-half"></i></span>
        <div>
            <div class="fw-bold fs-5 lh-sm">BiblioSystem</div>
            <div class="small text-white-50">Biblioteca Institucional</div>
        </div>
    </div>

    <div class="sidebar-section-title">Navegacion</div>
    <nav class="nav flex-column sidebar-nav">
        <a class="nav-link <%= "dashboard".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/DashboardServlet">
            <i class="bi bi-speedometer2"></i>
            <span>Panel Principal</span>
        </a>
    </nav>

    <div class="sidebar-section-title">Mantenimientos</div>
    <nav class="nav flex-column sidebar-nav">
        <% if (esAdminMenu) { %>
        <a class="nav-link <%= "categorias".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/CategoriaServlet?type=list">
            <i class="bi bi-tags"></i>
            <span>Categorias</span>
        </a>
        <% } %>
        <a class="nav-link <%= "libros".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/LibroServlet?type=list">
            <i class="bi bi-journal-bookmark"></i>
            <span>Libros</span>
        </a>
        <a class="nav-link <%= "lectores".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/LectorServlet?type=list">
            <i class="bi bi-people"></i>
            <span>Lectores</span>
        </a>
    </nav>

    <div class="sidebar-section-title">Operaciones</div>
    <nav class="nav flex-column sidebar-nav">
        <a class="nav-link <%= "prestamos".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/PrestamoServlet?type=new">
            <i class="bi bi-arrow-left-right"></i>
            <span>Prestamos</span>
        </a>
        <a class="nav-link <%= "devoluciones".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/PrestamoServlet?type=devoluciones">
            <i class="bi bi-box-arrow-in-left"></i>
            <span>Devoluciones</span>
        </a>
    </nav>

    <div class="sidebar-section-title">Consultas</div>
    <nav class="nav flex-column sidebar-nav">
        <a class="nav-link <%= "consulta-catalogo".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/ConsultaServlet?type=catalogo">
            <i class="bi bi-search"></i>
            <span>Catalogo y Disponibilidad</span>
        </a>
        <a class="nav-link <%= "consulta-prestamos".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/ConsultaServlet?type=prestamos">
            <i class="bi bi-clock-history"></i>
            <span>Historial de Prestamos</span>
        </a>
    </nav>

    <% if (esAdminMenu) { %>
    <div class="sidebar-section-title">Reportes</div>
    <nav class="nav flex-column sidebar-nav">
        <a class="nav-link <%= "reporte-periodo".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/ReporteServlet?type=periodo">
            <i class="bi bi-bar-chart-line"></i>
            <span>Prestamos por Periodo</span>
        </a>
        <a class="nav-link <%= "reporte-libros".equals(modActivo) ? "active" : "" %>"
           href="<%= HtmlUtil.esc(ctxMenu) %>/ReporteServlet?type=libros">
            <i class="bi bi-trophy"></i>
            <span>Libros Mas Prestados</span>
        </a>
    </nav>
    <% } %>

    <div class="sidebar-footer">
        <form action="<%= HtmlUtil.esc(ctxMenu) %>/LoginServlet" method="post" class="m-0">
            <input type="hidden" name="type" value="logout">
            <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfMenu) %>">
            <button type="submit" class="btn btn-outline-light w-100 d-flex align-items-center justify-content-center gap-2">
                <i class="bi bi-box-arrow-left"></i>
                <span>Cerrar Sesion</span>
            </button>
        </form>
    </div>
</aside>

<!-- Sidebar Mobile (Offcanvas) -->
<div class="offcanvas offcanvas-start app-sidebar-mobile" tabindex="-1" id="offcanvasMenu" aria-labelledby="offcanvasMenuLabel">
    <div class="offcanvas-header border-bottom border-light border-opacity-25">
        <div class="d-flex align-items-center gap-2">
            <i class="bi bi-book-half fs-4"></i>
            <h5 class="offcanvas-title fw-bold mb-0" id="offcanvasMenuLabel">BiblioSystem</h5>
        </div>
        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="offcanvas" aria-label="Cerrar"></button>
    </div>
    <div class="offcanvas-body d-flex flex-column px-0">
        <div class="sidebar-section-title">Navegacion</div>
        <nav class="nav flex-column sidebar-nav">
            <a class="nav-link <%= "dashboard".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/DashboardServlet">
                <i class="bi bi-speedometer2"></i>
                <span>Panel Principal</span>
            </a>
        </nav>

        <div class="sidebar-section-title">Mantenimientos</div>
        <nav class="nav flex-column sidebar-nav">
            <% if (esAdminMenu) { %>
            <a class="nav-link <%= "categorias".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/CategoriaServlet?type=list">
                <i class="bi bi-tags"></i>
                <span>Categorias</span>
            </a>
            <% } %>
            <a class="nav-link <%= "libros".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/LibroServlet?type=list">
                <i class="bi bi-journal-bookmark"></i>
                <span>Libros</span>
            </a>
            <a class="nav-link <%= "lectores".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/LectorServlet?type=list">
                <i class="bi bi-people"></i>
                <span>Lectores</span>
            </a>
        </nav>

        <div class="sidebar-section-title">Operaciones</div>
        <nav class="nav flex-column sidebar-nav">
            <a class="nav-link <%= "prestamos".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/PrestamoServlet?type=new">
                <i class="bi bi-arrow-left-right"></i>
                <span>Prestamos</span>
            </a>
            <a class="nav-link <%= "devoluciones".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/PrestamoServlet?type=devoluciones">
                <i class="bi bi-box-arrow-in-left"></i>
                <span>Devoluciones</span>
            </a>
        </nav>

        <div class="sidebar-section-title">Consultas</div>
        <nav class="nav flex-column sidebar-nav">
            <a class="nav-link <%= "consulta-catalogo".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/ConsultaServlet?type=catalogo">
                <i class="bi bi-search"></i>
                <span>Catalogo y Disponibilidad</span>
            </a>
            <a class="nav-link <%= "consulta-prestamos".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/ConsultaServlet?type=prestamos">
                <i class="bi bi-clock-history"></i>
                <span>Historial de Prestamos</span>
            </a>
        </nav>

        <% if (esAdminMenu) { %>
        <div class="sidebar-section-title">Reportes</div>
        <nav class="nav flex-column sidebar-nav">
            <a class="nav-link <%= "reporte-periodo".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/ReporteServlet?type=periodo">
                <i class="bi bi-bar-chart-line"></i>
                <span>Prestamos por Periodo</span>
            </a>
            <a class="nav-link <%= "reporte-libros".equals(modActivo) ? "active" : "" %>"
               href="<%= HtmlUtil.esc(ctxMenu) %>/ReporteServlet?type=libros">
                <i class="bi bi-trophy"></i>
                <span>Libros Mas Prestados</span>
            </a>
        </nav>
        <% } %>

        <div class="sidebar-footer">
            <form action="<%= HtmlUtil.esc(ctxMenu) %>/LoginServlet" method="post" class="m-0">
                <input type="hidden" name="type" value="logout">
                <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfMenu) %>">
                <button type="submit" class="btn btn-outline-light w-100">
                    <i class="bi bi-box-arrow-left me-1"></i>Cerrar Sesion
                </button>
            </form>
        </div>
    </div>
</div>
