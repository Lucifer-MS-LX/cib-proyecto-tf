<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="util.FlashUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String alertaExito = (String) request.getAttribute(FlashUtil.ATTR_EXITO);
    String alertaError = (String) request.getAttribute(FlashUtil.ATTR_ERROR);
    @SuppressWarnings("unchecked")
    List<String> listaErrores = (List<String>) request.getAttribute("errores");
%>

<% if (alertaExito != null && !alertaExito.isBlank()) { %>
<div class="alert alert-success alert-dismissible fade show alert-auto-dismiss d-flex align-items-center gap-2 shadow-sm" role="alert">
    <i class="bi bi-check-circle-fill fs-5"></i>
    <div><%= HtmlUtil.esc(alertaExito) %></div>
    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
</div>
<% } %>

<% if (alertaError != null && !alertaError.isBlank()) { %>
<div class="alert alert-danger alert-dismissible fade show d-flex align-items-center gap-2 shadow-sm" role="alert">
    <i class="bi bi-exclamation-triangle-fill fs-5"></i>
    <div><%= HtmlUtil.esc(alertaError) %></div>
    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
</div>
<% } %>

<% if (listaErrores != null && !listaErrores.isEmpty()) { %>
<div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
    <div class="fw-semibold mb-1">
        <i class="bi bi-exclamation-octagon-fill me-1"></i>Por favor corrija las siguientes observaciones:
    </div>
    <ul class="mb-0 ps-3 small">
        <% for (String err : listaErrores) { %>
        <li><%= HtmlUtil.esc(err) %></li>
        <% } %>
    </ul>
    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
</div>
<% } %>
