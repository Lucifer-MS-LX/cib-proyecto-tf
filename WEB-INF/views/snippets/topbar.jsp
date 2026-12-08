<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="etiquetas" uri="/WEB-INF/etiquetas.tld" %>
<%@ page import="entidades.Usuario" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    Usuario usuarioTop = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
    String rolTop = (session != null) ? (String) session.getAttribute("rol") : "";
    String tituloTop = (String) request.getAttribute("tituloPagina");
    if (tituloTop == null || tituloTop.isBlank()) {
        tituloTop = "Panel Principal";
    }
    String csrfTop = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
%>
<header class="app-topbar d-flex align-items-center justify-content-between gap-3">
    <div class="d-flex align-items-center gap-3">
        <button class="btn btn-outline-primary d-lg-none" type="button"
                data-bs-toggle="offcanvas" data-bs-target="#offcanvasMenu" aria-controls="offcanvasMenu"
                aria-label="Abrir menu">
            <i class="bi bi-list fs-5"></i>
        </button>
        <div>
            <h1 class="h5 fw-bold mb-0 text-dark"><%= HtmlUtil.esc(tituloTop) %></h1>
            <div class="small text-muted d-none d-sm-block">BiblioSystem &middot; Gestion Bibliotecaria</div>
        </div>
    </div>

    <div class="d-flex align-items-center gap-3">
        <% if (usuarioTop != null) { %>
        <div class="text-end d-none d-md-block">
            <div class="fw-semibold small text-dark"><%= HtmlUtil.esc(usuarioTop.getNombreCompleto()) %></div>
            <div class="small text-muted"><%= HtmlUtil.esc(usuarioTop.getEmail()) %></div>
        </div>
        <etiquetas:estadoBadge estado="<%= rolTop %>" />
        <form action="<%= HtmlUtil.esc(request.getContextPath()) %>/LoginServlet" method="post" class="m-0 d-none d-sm-block">
            <input type="hidden" name="type" value="logout">
            <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfTop) %>">
            <button type="submit" class="btn btn-sm btn-outline-secondary" title="Cerrar sesion">
                <i class="bi bi-box-arrow-right"></i>
            </button>
        </form>
        <% } %>
    </div>
</header>
