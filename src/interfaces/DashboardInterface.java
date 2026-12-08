package interfaces;

import java.util.List;

import entidades.DashboardKpiDTO;
import entidades.Libro;
import entidades.Prestamo;

/**
 * Contrato DAO para los indicadores y resumenes del Dashboard.
 */
public interface DashboardInterface {

    DashboardKpiDTO obtenerKpis();

    List<Libro> listarLibrosStockCritico(int limite);

    List<Prestamo> listarPrestamosRecientes(int limite);
}
