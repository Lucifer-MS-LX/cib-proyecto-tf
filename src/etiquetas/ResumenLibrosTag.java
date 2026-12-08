package etiquetas;

import java.io.IOException;
import java.util.List;

import entidades.Libro;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;
import util.HtmlUtil;

/**
 * Custom Tag (SimpleTagSupport) que renderiza una lista acotada de libros con
 * stock critico preparada previamente por el Servlet (sin SQL en la vista).
 */
public class ResumenLibrosTag extends SimpleTagSupport {

    private List<Libro> libros;
    private int limite = 5;
    private String textoVacio = "Todos los libros activos cuentan con stock saludable.";

    public void setLibros(List<Libro> libros) {
        this.libros = libros;
    }

    public void setLimite(int limite) {
        this.limite = limite;
    }

    public void setTextoVacio(String textoVacio) {
        this.textoVacio = textoVacio;
    }

    @Override
    public void doTag() throws JspException, IOException {
        JspWriter out = getJspContext().getOut();
        if (libros == null || libros.isEmpty() || limite <= 0) {
            out.write("<div class=\"text-center text-muted py-4\">");
            out.write("<i class=\"bi bi-check2-circle fs-2 d-block mb-2 text-success\"></i>");
            out.write("<p class=\"mb-0 small\">" + HtmlUtil.esc(textoVacio) + "</p>");
            out.write("</div>");
            return;
        }

        int total = Math.min(libros.size(), limite);
        out.write("<ul class=\"list-group list-group-flush\">");
        for (int i = 0; i < total; i++) {
            Libro libro = libros.get(i);
            boolean agotado = libro.getStockDisponible() <= 0;
            String badgeCss = agotado ? "bg-danger" : "bg-warning text-dark";
            String badgeTexto = agotado
                    ? "Agotado (0/" + libro.getStockTotal() + ")"
                    : libro.getStockDisponible() + "/" + libro.getStockTotal() + " disp.";

            out.write("<li class=\"list-group-item px-0 py-3 d-flex justify-content-between align-items-start gap-2\">");
            out.write("<div>");
            out.write("<div class=\"fw-semibold text-dark\">" + HtmlUtil.esc(libro.getTitulo()) + "</div>");
            out.write("<div class=\"small text-muted\">"
                    + HtmlUtil.esc(libro.getAutor()) + " &middot; "
                    + HtmlUtil.esc(libro.getCategoriaNombre()) + "</div>");
            out.write("</div>");
            out.write("<span class=\"badge rounded-pill " + badgeCss + "\">"
                    + HtmlUtil.esc(badgeTexto) + "</span>");
            out.write("</li>");
        }
        out.write("</ul>");
    }
}
