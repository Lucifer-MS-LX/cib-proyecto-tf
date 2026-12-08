package etiquetas;

import java.io.IOException;
import java.util.Locale;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;
import util.HtmlUtil;

/**
 * Custom Tag reutilizable (SimpleTagSupport) para renderizar badges semanticos
 * de estados y roles en Bootstrap 5.3 con escape HTML contra XSS.
 */
public class EstadoBadgeTag extends SimpleTagSupport {

    private String estado;
    private String texto;

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    @Override
    public void doTag() throws JspException, IOException {
        String clave = (estado == null) ? "" : estado.trim().toUpperCase(Locale.ROOT);
        String etiquetaVisible = (texto != null && !texto.isBlank()) ? texto.trim() : formatearEtiqueta(clave);

        String cssClase;
        String icono;

        switch (clave) {
            case "ACTIVO", "DISPONIBLE", "DEVUELTO" -> {
                cssClase = "badge-bs badge-bs-success";
                icono = "bi-check-circle-fill";
            }
            case "SUSPENDIDO", "PARCIAL" -> {
                cssClase = "badge-bs badge-bs-warning";
                icono = "bi-exclamation-triangle-fill";
            }
            case "AGOTADO", "VENCIDO" -> {
                cssClase = "badge-bs badge-bs-danger";
                icono = "bi-x-octagon-fill";
            }
            case "INACTIVO", "ANULADO" -> {
                cssClase = "badge-bs badge-bs-secondary";
                icono = "bi-slash-circle-fill";
            }
            case "ADMINISTRADOR" -> {
                cssClase = "badge-bs badge-bs-primary";
                icono = "bi-shield-lock-fill";
            }
            case "BIBLIOTECARIO" -> {
                cssClase = "badge-bs badge-bs-info";
                icono = "bi-person-badge-fill";
            }
            default -> {
                cssClase = "badge-bs badge-bs-secondary";
                icono = "bi-tag-fill";
            }
        }

        JspWriter out = getJspContext().getOut();
        out.write("<span class=\"badge " + cssClase + "\">");
        out.write("<i class=\"bi " + icono + " me-1\" aria-hidden=\"true\"></i>");
        out.write(HtmlUtil.esc(etiquetaVisible));
        out.write("</span>");
    }

    private String formatearEtiqueta(String clave) {
        return switch (clave) {
            case "ACTIVO" -> "Activo";
            case "INACTIVO" -> "Inactivo";
            case "SUSPENDIDO" -> "Suspendido";
            case "DISPONIBLE" -> "Disponible";
            case "AGOTADO" -> "Agotado";
            case "PARCIAL" -> "Parcial";
            case "DEVUELTO" -> "Devuelto";
            case "VENCIDO" -> "Vencido";
            case "ANULADO" -> "Anulado";
            case "ADMINISTRADOR" -> "Administrador";
            case "BIBLIOTECARIO" -> "Bibliotecario";
            default -> clave.isEmpty() ? "-" : clave;
        };
    }
}
