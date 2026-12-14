package util;

/**
 * Excepcion controlada para reglas de negocio y transacciones JDBC en BiblioSystem.
 * Permite diferenciar rechazos funcionales (ej. lector suspendido, stock insuficiente)
 * de fallos tecnicos sin exponer detalles SQL al usuario final.
 */
public class NegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public NegocioException(String message) {
        super(message);
    }

    public NegocioException(String message, Throwable cause) {
        super(message, cause);
    }
}
