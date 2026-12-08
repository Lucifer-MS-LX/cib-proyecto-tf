package entidades;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entidad de mantenimiento: Libro del inventario bibliotecario.
 * Mantiene stockTotal y stockDisponible con la invariante:
 * 0 <= stockDisponible <= stockTotal.
 */
public class Libro implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLibro;
    private String isbn;
    private String titulo;
    private String autor;
    private String editorial;
    private Integer anioPublicacion;
    private int categoriaId;
    private String categoriaNombre;
    private int stockTotal;
    private int stockDisponible;
    private boolean activo;
    private LocalDateTime fechaRegistro;

    public Libro() {
        this.activo = true;
    }

    public int getEjemplaresPrestados() {
        return Math.max(0, stockTotal - stockDisponible);
    }

    public String getEstadoDisponibilidad() {
        if (!activo) {
            return "INACTIVO";
        }
        return stockDisponible > 0 ? "DISPONIBLE" : "AGOTADO";
    }

    public int getIdLibro() {
        return idLibro;
    }

    public void setIdLibro(int idLibro) {
        this.idLibro = idLibro;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public int getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(int categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public int getStockTotal() {
        return stockTotal;
    }

    public void setStockTotal(int stockTotal) {
        this.stockTotal = stockTotal;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
