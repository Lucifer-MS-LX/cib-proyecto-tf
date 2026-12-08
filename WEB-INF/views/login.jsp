<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
    String emailIngresado = (String) request.getAttribute("emailIngresado");
    String mensajeError = (String) request.getAttribute("mensajeError");
    String mensajeExito = (String) request.getAttribute("mensajeExito");
    String mensajeInfo = (String) request.getAttribute("mensajeInfo");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar Sesion &mdash; BiblioSystem</title>
    <link rel="icon" type="image/svg+xml" href="<%= HtmlUtil.esc(ctx) %>/assets/img/favicon.svg">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="<%= HtmlUtil.esc(ctx) %>/assets/css/login.css" rel="stylesheet">
</head>
<body class="login-page">
    <main class="login-card">
        <div class="row g-0">
            <!-- Panel de marca institucional -->
            <section class="col-md-5 login-brand-panel d-none d-md-flex">
                <div>
                    <div class="login-brand-logo">
                        <i class="bi bi-book-half"></i>
                    </div>
                    <h1 class="h3 fw-bold mb-2">BiblioSystem</h1>
                    <p class="mb-0 text-white-50">
                        Sistema de Gestion Bibliotecaria para Institutos de Educacion Superior
                    </p>
                    <ul class="login-feature-list">
                        <li>
                            <i class="bi bi-check-circle-fill"></i>
                            <span>Control de catalogo, categorias y stock real</span>
                        </li>
                        <li>
                            <i class="bi bi-check-circle-fill"></i>
                            <span>Gestion integral de lectores y estados</span>
                        </li>
                        <li>
                            <i class="bi bi-check-circle-fill"></i>
                            <span>Acceso por roles con autenticacion segura</span>
                        </li>
                    </ul>
                </div>
                <div class="small text-white-50 pt-4 border-top border-light border-opacity-25">
                    IES Cibertec &middot; Lenguaje de Programacion I
                </div>
            </section>

            <!-- Panel de formulario -->
            <section class="col-md-7 login-form-panel">
                <div class="d-md-none text-center mb-4">
                    <span class="badge bg-primary-subtle text-primary fs-6 px-3 py-2 rounded-pill">
                        <i class="bi bi-book-half me-1"></i>BiblioSystem
                    </span>
                </div>

                <h2 class="h4 fw-bold text-dark mb-1">Bienvenido</h2>
                <p class="text-muted mb-4">Inicie sesion con su cuenta institucional de personal bibliotecario.</p>

                <% if (mensajeError != null && !mensajeError.isBlank()) { %>
                <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center gap-2" role="alert">
                    <i class="bi bi-exclamation-triangle-fill"></i>
                    <div><%= HtmlUtil.esc(mensajeError) %></div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
                </div>
                <% } %>

                <% if (mensajeExito != null && !mensajeExito.isBlank()) { %>
                <div class="alert alert-success alert-dismissible fade show alert-auto-dismiss d-flex align-items-center gap-2" role="alert">
                    <i class="bi bi-check-circle-fill"></i>
                    <div><%= HtmlUtil.esc(mensajeExito) %></div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
                </div>
                <% } %>

                <% if (mensajeInfo != null && !mensajeInfo.isBlank()) { %>
                <div class="alert alert-warning alert-dismissible fade show d-flex align-items-center gap-2" role="alert">
                    <i class="bi bi-clock-history"></i>
                    <div><%= HtmlUtil.esc(mensajeInfo) %></div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
                </div>
                <% } %>

                <form action="<%= HtmlUtil.esc(ctx) %>/LoginServlet" method="post" class="needs-validation" novalidate>
                    <input type="hidden" name="type" value="login">
                    <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfToken) %>">

                    <div class="mb-3">
                        <label for="email" class="form-label fw-semibold">Correo electronico</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-envelope"></i></span>
                            <input type="email"
                                   class="form-control"
                                   id="email"
                                   name="email"
                                   value="<%= HtmlUtil.esc(emailIngresado) %>"
                                   placeholder="usuario@bibliosystem.edu.pe"
                                   maxlength="150"
                                   required
                                   autofocus>
                            <div class="invalid-feedback">Ingrese un correo electronico valido.</div>
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="password" class="form-label fw-semibold">Contraseña</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-lock"></i></span>
                            <input type="password"
                                   class="form-control"
                                   id="password"
                                   name="password"
                                   placeholder="Ingrese su contraseña"
                                   maxlength="128"
                                   required>
                            <button class="btn btn-outline-secondary"
                                    type="button"
                                    data-toggle-password="password"
                                    aria-label="Mostrar u ocultar contraseña">
                                <i class="bi bi-eye"></i>
                            </button>
                            <div class="invalid-feedback">Ingrese su contraseña.</div>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-login-submit w-100">
                        <i class="bi bi-box-arrow-in-right me-2"></i>Iniciar Sesion
                    </button>
                </form>

                <div class="mt-4 pt-3 border-top text-center">
                    <small class="text-muted">
                        <i class="bi bi-shield-check me-1 text-primary"></i>
                        Acceso exclusivo para personal autorizado (Administrador y Bibliotecario).
                    </small>
                </div>
            </section>
        </div>
    </main>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script src="<%= HtmlUtil.esc(ctx) %>/assets/js/app.js"></script>
</body>
</html>
