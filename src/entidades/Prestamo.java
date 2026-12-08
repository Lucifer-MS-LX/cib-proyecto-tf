package entidades;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Cabecera transaccional de un prestamo bibliotecario maestro-detalle.
 * Estados operativos: ACTIVO, PARCIAL, DEVUELTO, ANULADO.
 * La condicion de vencimiento se evalua dinamicamente frente a fechaVencimiento.
 */
public class Prestamo implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ESTADO_ACTIVO = "ACTIVO";
    public static final String ESTADO_PARCIAL = "PARCIAL";
    public static final String ESTADO_DEVUELTO = "DEVUELTO";
    public static final String ESTADO_ANULADO = "ANULADO";

    private int idPrestamo;
    private String codigoPrestamo;
    private int lectorId;
    private int usuarioId;
    private LocalDate fechaPrestamo;
    private LocalDate fechaVencimiento;
    private LocalDate fechaCierre;
    private int totalEjemplares;
    private String estado;
    private String observacion;
    private LocalDateTime fechaRegistro;

    // Campos auxiliares poblados mediante INNER JOIN
    private String lectorCodigo;
    private String lectorDni;
    private String lectorNombre;
    private String usuarioNombre;

    private ArrayList<PrestamoDetalle> detalles = new ArrayList<>();

    public Prestamo() {
        this.estado = ESTADO_ACTIVO;
    }

    public boolean isAbierto() {
        return ESTADO_ACTIVO.equals(estado) || ESTADO_PARCIAL.equals(estado);
    }

    public boolean isVencido() {
        return isAbierto() && fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }

    public long getDiasAtraso() {
        if (fechaVencimiento == null) {
            return 0;
        }
        LocalDate referencia = (fechaCierre != null) ? fechaCierre : LocalDate.now();
        long dias = ChronoUnit.DAYS.between(fechaVencimiento, referencia);
        return Math.max(0, dias);
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public String getCodigoPrestamo() {
        return codigoPrestamo;
    }

    public void setCodigoPrestamo(String codigoPrestamo) {
        this.codigoPrestamo = codigoPrestamo;
    }

    public int getLectorId() {
        return lectorId;
    }

    public void setLectorId(int lectorId) {
        this.lectorId = lectorId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public LocalDate getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDate fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public int getTotalEjemplares() {
        return totalEjemplares;
    }

    public void setTotalEjemplares(int totalEjemplares) {
        this.totalEjemplares = totalEjemplares;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getLectorCodigo() {
        return lectorCodigo;
    }

    public void setLectorCodigo(String lectorCodigo) {
        this.lectorCodigo = lectorCodigo;
    }

    public String getLectorDni() {
        return lectorDni;
    }

    public void setLectorDni(String lectorDni) {
        this.lectorDni = lectorDni;
    }

    public String getLectorNombre() {
        return lectorNombre;
    }

    public void setLectorNombre(String lectorNombre) {
        this.lectorNombre = lectorNombre;
    }

    public String getUsuarioNombre() {
        return usuarioNombre;
    }

    public void setUsuarioNombre(String usuarioNombre) {
        this.usuarioNombre = usuarioNombre;
    }

    public List<PrestamoDetalle> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<PrestamoDetalle> detalles) {
        this.detalles = (detalles != null) ? new ArrayList<>(detalles) : new ArrayList<>();
    }
}
