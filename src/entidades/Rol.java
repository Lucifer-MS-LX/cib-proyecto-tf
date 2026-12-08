package entidades;

import java.io.Serializable;

/**
 * Entidad de catalogo para los roles de acceso al sistema (ADMINISTRADOR, BIBLIOTECARIO).
 */
public class Rol implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String BIBLIOTECARIO = "BIBLIOTECARIO";

    private int idRol;
    private String nombre;
    private String descripcion;

    public Rol() {
    }

    public Rol(int idRol, String nombre, String descripcion) {
        this.idRol = idRol;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
