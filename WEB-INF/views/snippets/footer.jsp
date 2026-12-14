<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="util.CsrfUtil" %>
<%@ page import="util.HtmlUtil" %>
<%
    String csrfFooter = (session != null) ? CsrfUtil.obtenerOGenerar(session) : "";
%>
<footer class="app-footer d-flex flex-wrap justify-content-between align-items-center gap-2">
    <div>
        <strong>BiblioSystem</strong> &mdash; Sistema de Gestion Bibliotecaria
    </div>
    <div>Lenguaje de Programacion I &middot; IES Cibertec</div>
</footer>

<!-- Modal de confirmacion compartido para acciones POST seguras -->
<div class="modal fade" id="modalConfirmacion" tabindex="-1" aria-labelledby="modalConfirmacionTitulo" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header border-bottom">
                <h5 class="modal-title fw-bold" id="modalConfirmacionTitulo">Confirmar accion</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
            </div>
            <form id="formConfirmacion" method="post" action="">
                <input type="hidden" name="<%= CsrfUtil.PARAM_NAME %>" value="<%= HtmlUtil.esc(csrfFooter) %>">
                <div id="confirmacionCamposDinamicos"></div>
                <div class="modal-body">
                    <p class="mb-0 text-secondary" id="modalConfirmacionMensaje"></p>
                </div>
                <div class="modal-footer border-top">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" class="btn btn-primary" id="btnConfirmacionAceptar">Confirmar</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="<%= HtmlUtil.esc(request.getContextPath()) %>/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
<script src="<%= HtmlUtil.esc(request.getContextPath()) %>/assets/js/app.js"></script>
