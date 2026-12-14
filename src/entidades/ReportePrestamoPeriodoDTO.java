package entidades;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * DTO agregado para el Reporte 1: Prestamos por periodo (agrupado por fecha_prestamo).
 */
public class ReportePrestamoPeriodoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate fechaPrestamo;
    private int totalPrestamos;
    private int totalEjemplares;
    private int activos;
    private int parciales;
    private int devueltos;
    private int anulados;
    private int vencidos;

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public int getTotalPrestamos() {
        return totalPrestamos;
    }

    public void setTotalPrestamos(int totalPrestamos) {
        this.totalPrestamos = totalPrestamos;
    }

    public int getTotalEjemplares() {
        return totalEjemplares;
    }

    public void setTotalEjemplares(int totalEjemplares) {
        this.totalEjemplares = totalEjemplares;
    }

    public int getActivos() {
        return activos;
    }

    public void setActivos(int activos) {
        this.activos = activos;
    }

    public int getParciales() {
        return parciales;
    }

    public void setParciales(int parciales) {
        this.parciales = parciales;
    }

    public int getDevueltos() {
        return devueltos;
    }

    public void setDevueltos(int devueltos) {
        this.devueltos = devueltos;
    }

    public int getAnulados() {
        return anulados;
    }

    public void setAnulados(int anulados) {
        this.anulados = anulados;
    }

    public int getVencidos() {
        return vencidos;
    }

    public void setVencidos(int vencidos) {
        this.vencidos = vencidos;
    }
}
