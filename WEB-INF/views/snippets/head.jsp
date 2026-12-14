<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="util.HtmlUtil" %>
<%@ page import="util.CsrfUtil" %>
<%
    String tituloPaginaHead = (String) request.getAttribute("tituloPagina");
    if (tituloPaginaHead == null || tituloPaginaHead.isBlank()) {
        tituloPaginaHead = "BiblioSystem";
    }
    String csrfMeta = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
%>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="context-path" content="<%= HtmlUtil.esc(request.getContextPath()) %>">
    <meta name="csrf-token" content="<%= HtmlUtil.esc(csrfMeta) %>">
    <title><%= HtmlUtil.esc(tituloPaginaHead) %> &mdash; BiblioSystem</title>
    <link rel="icon" type="image/svg+xml" href="<%= HtmlUtil.esc(request.getContextPath()) %>/assets/img/favicon.svg">
    <link href="<%= HtmlUtil.esc(request.getContextPath()) %>/assets/vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="<%= HtmlUtil.esc(request.getContextPath()) %>/assets/vendor/bootstrap-icons/bootstrap-icons.min.css" rel="stylesheet">
    <link href="<%= HtmlUtil.esc(request.getContextPath()) %>/assets/css/app.css" rel="stylesheet">
</head>
