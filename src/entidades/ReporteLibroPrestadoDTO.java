package entidades;

import java.io.Serializable;

/**
 * DTO agregado para el Reporte 2: Libros mas prestados en un rango de fechas.
 */
public class ReporteLibroPrestadoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLibro;
    private String isbn;
    private String titulo;
    private String autor;
    private String categoriaNombre;
    private int vecesPrestado;
    private int totalEjemplaresPrestados;
    private int actualmentePrestados;
    private int devueltos;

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

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public int getVecesPrestado() {
        return vecesPrestado;
    }

    public void setVecesPrestado(int vecesPrestado) {
        this.vecesPrestado = vecesPrestado;
    }

    public int getTotalEjemplaresPrestados() {
        return totalEjemplaresPrestados;
    }

    public void setTotalEjemplaresPrestados(int totalEjemplaresPrestados) {
        this.totalEjemplaresPrestados = totalEjemplaresPrestados;
    }

    public int getActualmentePrestados() {
        return actualmentePrestados;
    }

    public void setActualmentePrestados(int actualmentePrestados) {
        this.actualmentePrestados = actualmentePrestados;
    }

    public int getDevueltos() {
        return devueltos;
    }

    public void setDevueltos(int devueltos) {
        this.devueltos = devueltos;
    }
}
