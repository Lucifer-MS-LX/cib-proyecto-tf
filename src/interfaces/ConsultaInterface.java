package interfaces;

import java.time.LocalDate;
import java.util.List;

import entidades.Libro;
import entidades.Prestamo;

/**
 * Contrato DAO para los dos casos de uso de consulta independientes:
 * 1) Catalogo y disponibilidad de libros.
 * 2) Historial de prestamos con sus detalles y devoluciones.
 */
public interface ConsultaInterface {

    /**
     * Consulta multicriterio de catalogo y disponibilidad (solo lectura).
     */
    List<Libro> consultarCatalogo(String titulo, String autor, String isbn,
                                  Integer categoriaId, String disponibilidad);

    /**
     * Consulta multicriterio del historial de prestamos con carga de detalles asociados.
     * Soporta estados persistidos (ACTIVO, PARCIAL, DEVUELTO, ANULADO) y estado calculado (VENCIDO).
     */
    List<Prestamo> consultarHistorialPrestamos(String codigoPrestamo, String lectorTexto,
                                               LocalDate fechaDesde, LocalDate fechaHasta,
                                               String estadoFiltro);
}
