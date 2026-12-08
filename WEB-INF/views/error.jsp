<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" session="false" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
    int codigo = (statusCode != null) ? statusCode : response.getStatus();
    String titulo = (codigo == 404) ? "Recurso no encontrado" : "Ocurrio un problema al procesar la solicitud";
    String detalle = (codigo == 404)
            ? "La direccion solicitada no existe o no se encuentra disponible."
            : "Se produjo un inconveniente interno controlado. Intente nuevamente o contacte al administrador.";
    jakarta.servlet.http.HttpSession sesActual = request.getSession(false);
    boolean autenticado = sesActual != null && sesActual.getAttribute("usuario") != null;
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error <%= codigo %> &mdash; BiblioSystem</title>
    <link rel="icon" type="image/svg+xml" href="<%= HtmlUtil.esc(ctx) %>/assets/img/favicon.svg">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="<%= HtmlUtil.esc(ctx) %>/assets/css/app.css" rel="stylesheet">
</head>
<body class="d-flex align-items-center justify-content-center min-vh-100 p-3">
    <main class="card card-clean text-center p-4 p-md-5" style="max-width: 520px; width: 100%;">
        <div class="mb-3 text-primary">
            <i class="bi <%= codigo == 404 ? "bi-compass" : "bi-exclamation-triangle" %>" style="font-size: 3.5rem;"></i>
        </div>
        <span class="badge bg-primary-subtle text-primary mx-auto mb-2 px-3 py-2 rounded-pill">HTTP <%= codigo %></span>
        <h1 class="h4 fw-bold mb-2"><%= HtmlUtil.esc(titulo) %></h1>
        <p class="text-muted mb-4"><%= HtmlUtil.esc(detalle) %></p>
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
