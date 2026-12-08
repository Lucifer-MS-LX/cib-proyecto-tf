package entidades;

import java.io.Serializable;

/**
 * Datos personales del personal interno que opera el sistema (asociado 1:1 con Usuario).
 */
public class Persona implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idPersona;
    private String nombres;
    private String apellidos;
    private String dni;
    private String telefono;

    public Persona() {
    }

    public Persona(int idPersona, String nombres, String apellidos, String dni, String telefono) {
        this.idPersona = idPersona;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dni = dni;
        this.telefono = telefono;
    }

    public String getNombreCompleto() {
        String n = (nombres == null) ? "" : nombres.trim();
        String a = (apellidos == null) ? "" : apellidos.trim();
        return (n + " " + a).trim();
    }

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
