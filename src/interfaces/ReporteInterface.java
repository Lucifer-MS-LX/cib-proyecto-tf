package interfaces;

import java.time.LocalDate;
import java.util.List;

import entidades.ReporteLibroPrestadoDTO;
import entidades.ReportePrestamoPeriodoDTO;

/**
 * Contrato DAO para los dos casos de uso de reporte consolidados con SQL agregado.
 */
public interface ReporteInterface {

    /**
     * Reporte 1: Prestamos consolidados por fecha dentro del periodo [desde, hasta].
     */
    List<ReportePrestamoPeriodoDTO> generarPrestamosPorPeriodo(LocalDate desde, LocalDate hasta);

    /**
     * Reporte 2: Ranking de libros mas prestados dentro del periodo [desde, hasta],
     * contabilizando todos los detalles no anulados (incluidos los posteriormente devueltos).
     */
    List<ReporteLibroPrestadoDTO> generarLibrosMasPrestados(LocalDate desde, LocalDate hasta);
}
