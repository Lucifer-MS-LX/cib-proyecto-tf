package entidades;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Linea de detalle de un prestamo bibliotecario (un ejemplar por titulo en cada prestamo).
 * Estados permitidos: PRESTADO, DEVUELTO, ANULADO.
 */
public class PrestamoDetalle implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ESTADO_PRESTADO = "PRESTADO";
    public static final String ESTADO_DEVUELTO = "DEVUELTO";
    public static final String ESTADO_ANULADO = "ANULADO";

    private int idDetalle;
    private int prestamoId;
    private int libroId;
    private int cantidad;
    private String estadoDetalle;
    private LocalDate fechaDevolucionReal;
    private String observacionDevolucion;

    // Campos auxiliares poblados mediante INNER JOIN con libro
    private String libroIsbn;
    private String libroTitulo;
    private String libroAutor;

    public PrestamoDetalle() {
        this.cantidad = 1;
        this.estadoDetalle = ESTADO_PRESTADO;
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getPrestamoId() {
        return prestamoId;
    }

    public void setPrestamoId(int prestamoId) {
        this.prestamoId = prestamoId;
    }

    public int getLibroId() {
        return libroId;
    }

    public void setLibroId(int libroId) {
        this.libroId = libroId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getEstadoDetalle() {
        return estadoDetalle;
    }

    public void setEstadoDetalle(String estadoDetalle) {
        this.estadoDetalle = estadoDetalle;
    }

    public LocalDate getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    public void setFechaDevolucionReal(LocalDate fechaDevolucionReal) {
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    public String getObservacionDevolucion() {
        return observacionDevolucion;
    }

    public void setObservacionDevolucion(String observacionDevolucion) {
        this.observacionDevolucion = observacionDevolucion;
    }

    public String getLibroIsbn() {
        return libroIsbn;
    }

    public void setLibroIsbn(String libroIsbn) {
        this.libroIsbn = libroIsbn;
    }

    public String getLibroTitulo() {
        return libroTitulo;
    }

    public void setLibroTitulo(String libroTitulo) {
        this.libroTitulo = libroTitulo;
    }

    public String getLibroAutor() {
        return libroAutor;
    }

    public void setLibroAutor(String libroAutor) {
        this.libroAutor = libroAutor;
    }
}
