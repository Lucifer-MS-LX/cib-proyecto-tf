package util;

/**
 * Utilidad de formato CSV compatible con Microsoft Excel (UTF-8 con BOM)
 * con proteccion contra CSV Formula Injection (=, +, -, @, tabulador, retorno de carro).
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static String celda(Object valor) {
        if (valor == null) {
            return "\"\"";
        }
        String texto = String.valueOf(valor);
        if (!texto.isEmpty()) {
            char primero = texto.charAt(0);
            if (primero == '=' || primero == '+' || primero == '-' || primero == '@'
                    || primero == '\t' || primero == '\r') {
                texto = "'" + texto;
            }
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    public static String fila(Object... columnas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < columnas.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(celda(columnas[i]));
        }
        sb.append("\r\n");
        return sb.toString();
    }
}
