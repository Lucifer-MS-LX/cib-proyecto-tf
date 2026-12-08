package util;

/**
 * Utilidad de escape HTML para prevenir vulnerabilidades XSS en vistas JSP y Custom Tags.
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    public static String esc(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(texto.length() + 16);
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String esc(Object valor) {
        return (valor == null) ? "" : esc(String.valueOf(valor));
    }
}
