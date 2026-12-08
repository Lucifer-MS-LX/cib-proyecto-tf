package entidades;

import java.io.Serializable;

/**
 * DTO de indicadores reales del Dashboard obtenidos directamente desde MySQL 8.
 */
public class DashboardKpiDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int categoriasActivas;
    private int librosActivos;
    private int totalEjemplares;
    private int ejemplaresDisponibles;
    private int librosAgotados;
    private int lectoresActivos;
    private int lectoresSuspendidos;
    private int prestamosAbiertos;
    private int prestamosVencidos;
    private int prestamosDevueltos;

    public int getEjemplaresPrestados() {
        return Math.max(0, totalEjemplares - ejemplaresDisponibles);
    }

    public int getCategoriasActivas() {
        return categoriasActivas;
    }

    public void setCategoriasActivas(int categoriasActivas) {
        this.categoriasActivas = categoriasActivas;
    }

    public int getLibrosActivos() {
        return librosActivos;
    }

    public void setLibrosActivos(int librosActivos) {
        this.librosActivos = librosActivos;
    }

    public int getTotalEjemplares() {
        return totalEjemplares;
    }

    public void setTotalEjemplares(int totalEjemplares) {
        this.totalEjemplares = totalEjemplares;
    }

    public int getEjemplaresDisponibles() {
        return ejemplaresDisponibles;
    }

    public void setEjemplaresDisponibles(int ejemplaresDisponibles) {
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }

    public int getLibrosAgotados() {
        return librosAgotados;
    }

    public void setLibrosAgotados(int librosAgotados) {
        this.librosAgotados = librosAgotados;
    }

    public int getLectoresActivos() {
        return lectoresActivos;
    }

    public void setLectoresActivos(int lectoresActivos) {
        this.lectoresActivos = lectoresActivos;
    }

    public int getLectoresSuspendidos() {
        return lectoresSuspendidos;
    }

    public void setLectoresSuspendidos(int lectoresSuspendidos) {
        this.lectoresSuspendidos = lectoresSuspendidos;
    }

    public int getPrestamosAbiertos() {
        return prestamosAbiertos;
    }

    public void setPrestamosAbiertos(int prestamosAbiertos) {
        this.prestamosAbiertos = prestamosAbiertos;
    }

    public int getPrestamosVencidos() {
        return prestamosVencidos;
    }

    public void setPrestamosVencidos(int prestamosVencidos) {
        this.prestamosVencidos = prestamosVencidos;
    }

    public int getPrestamosDevueltos() {
        return prestamosDevueltos;
    }

    public void setPrestamosDevueltos(int prestamosDevueltos) {
        this.prestamosDevueltos = prestamosDevueltos;
    }
}
