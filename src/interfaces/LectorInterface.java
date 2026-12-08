package interfaces;

import java.util.List;

import entidades.Lector;

/**
 * Contrato DAO para el Mantenimiento 3: Lectores de la biblioteca.
 */
public interface LectorInterface {

    int CODIGO_ERROR_PRESTAMOS_ABIERTOS = -2;

    List<Lector> listar(String filtroTexto, String filtroEstado);

    Lector obtenerPorId(int idLector);

    int registrar(Lector lector);

    int editar(Lector lector);

    /**
     * Cambia el estado del lector (ACTIVO, SUSPENDIDO, INACTIVO).
     * Si se intenta pasar a INACTIVO con prestamos abiertos, retorna CODIGO_ERROR_PRESTAMOS_ABIERTOS (-2).
     */
    int cambiarEstado(int idLector, String nuevoEstado);

    boolean existeCodigo(String codigoLector, int idExcluir);

    boolean existeDni(String dni, int idExcluir);

    boolean existeEmail(String email, int idExcluir);

    int contarPrestamosAbiertos(int idLector);

    String generarSiguienteCodigo();
}
