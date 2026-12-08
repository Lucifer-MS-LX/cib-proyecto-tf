package util;

import java.util.regex.Pattern;

/**
 * Validaciones de entrada reutilizables en servidor para los Servlets de BiblioSystem.
 */
public final class ValidadorUtil {

    private static final Pattern PATRON_DNI = Pattern.compile("^\\d{8}$");
    private static final Pattern PATRON_EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9+\\-\\s]{7,15}$");
    private static final Pattern PATRON_CODIGO = Pattern.compile("^[A-Za-z0-9_-]{2,20}$");
    private static final Pattern PATRON_ISBN = Pattern.compile("^[0-9Xx\\-]{10,20}$");

    private ValidadorUtil() {
    }

    public static String limpiar(String valor) {
        return (valor == null) ? "" : valor.trim();
    }

    public static boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    public static boolean longitudValida(String valor, int min, int max) {
        if (valor == null) {
            return false;
        }
        int len = valor.trim().length();
        return len >= min && len <= max;
    }

    public static boolean esDniValido(String dni) {
        return dni != null && PATRON_DNI.matcher(dni.trim()).matches();
    }

    public static boolean esEmailValido(String email) {
        return email != null && email.trim().length() <= 150 && PATRON_EMAIL.matcher(email.trim()).matches();
    }

    public static boolean esTelefonoValido(String telefono) {
        if (telefono == null) {
            return false;
        }
        String limpio = telefono.trim();
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            return false;
        }
        long digitos = limpio.chars().filter(Character::isDigit).count();
        return digitos >= 7 && digitos <= 15;
    }

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && PATRON_CODIGO.matcher(codigo.trim()).matches();
    }

    public static boolean esIsbnValido(String isbn) {
        if (isbn == null) {
            return false;
        }
        String limpio = isbn.trim();
        if (!PATRON_ISBN.matcher(limpio).matches()) {
            return false;
        }
        String sinGuiones = limpio.replace("-", "");
        return sinGuiones.length() == 10 || sinGuiones.length() == 13;
    }

    public static Integer parsearEntero(String valor) {
        if (estaVacio(valor)) {
            return null;
        }
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
