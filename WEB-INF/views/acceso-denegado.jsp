<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String mensaje = (String) request.getAttribute("mensajeError");
    if (mensaje == null || mensaje.isBlank()) {
        mensaje = "No cuenta con permisos suficientes para acceder a este recurso.";
    }
    jakarta.servlet.http.HttpSession sesActual = request.getSession(false);
    boolean autenticado = sesActual != null && sesActual.getAttribute("usuario") != null;
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Acceso Denegado &mdash; BiblioSystem</title>
    <link rel="icon" type="image/svg+xml" href="<%= HtmlUtil.esc(ctx) %>/assets/img/favicon.svg">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="<%= HtmlUtil.esc(ctx) %>/assets/css/app.css" rel="stylesheet">
</head>
<body class="d-flex align-items-center justify-content-center min-vh-100 p-3">
    <main class="card card-clean text-center p-4 p-md-5" style="max-width: 520px; width: 100%;">
        <div class="mb-3 text-danger">
            <i class="bi bi-shield-exclamation" style="font-size: 3.5rem;"></i>
        </div>
        <span class="badge bg-danger-subtle text-danger mx-auto mb-2 px-3 py-2 rounded-pill">HTTP 403</span>
        <h1 class="h4 fw-bold mb-2">Acceso Denegado</h1>
        <p class="text-muted mb-4"><%= HtmlUtil.esc(mensaje) %></p>
        <div class="d-flex justify-content-center gap-2">
            <% if (autenticado) { %>
            <a href="<%= HtmlUtil.esc(ctx) %>/DashboardServlet" class="btn btn-brand">
                <i class="bi bi-speedometer2 me-1"></i>Volver al Panel Principal
            </a>
            <% } else { %>
            <a href="<%= HtmlUtil.esc(ctx) %>/LoginServlet" class="btn btn-brand">
                <i class="bi bi-box-arrow-in-right me-1"></i>Ir al Inicio de Sesion
            </a>
            <% } %>
        </div>
    </main>
</body>
</html>
