package interfaces;

import java.util.List;

import entidades.Lector;
import entidades.Prestamo;
import util.NegocioException;

/**
 * Contrato DAO para el caso de uso transaccional maestro-detalle:
 * Registro de prestamos y devoluciones bibliotecarias (parciales y completas).
 */
public interface PrestamoInterface {

    int MAX_EJEMPLARES_POR_PRESTAMO = 3;

    /**
     * Registra de forma atomica un prestamo maestro con sus detalles (1 a 3 libros distintos,
     * 1 ejemplar por libro), validando lector activo, libros activos con stock y descontando
     * stock_disponible en una unica conexion JDBC.
     *
     * @param prestamo cabecera con lectorId, usuarioId, fechaPrestamo, fechaVencimiento,
     *                 observacion opcional y lista de detalles (libroId, cantidad = 1).
     * @return identificador autogenerado (id_prestamo) del prestamo registrado.
     * @throws NegocioException ante cualquier incumplimiento de reglas de negocio o error SQL.
     */
    int registrarPrestamo(Prestamo prestamo) throws NegocioException;

    /**
     * Registra de forma atomica la devolucion parcial o completa de uno o mas detalles
     * pertenecientes a un prestamo abierto (ACTIVO o PARCIAL), reponiendo stock_disponible
     * sin superar stock_total y derivando el estado final de la cabecera (PARCIAL o DEVUELTO).
     *
     * @param idPrestamo            identificador del prestamo abierto.
     * @param idsDetalle            identificadores de prestamo_detalle a devolver.
     * @param observacionDevolucion nota opcional (maximo 200 caracteres).
     * @return prestamo actualizado con su estado final y detalles.
     * @throws NegocioException ante cualquier incumplimiento de reglas de negocio o error SQL.
     */
    Prestamo registrarDevolucion(int idPrestamo, List<Integer> idsDetalle, String observacionDevolucion)
            throws NegocioException;

    /**
     * Obtiene un prestamo completo (cabecera + lista de detalles con JOIN a libro/lector/usuario)
     * para mostrar el comprobante tras PRG o el formulario de devolucion.
     */
    Prestamo obtenerPorId(int idPrestamo);

    /**
     * Lista los prestamos mas recientes (solo lectura) para la bandeja del modulo de prestamos.
     */
    List<Prestamo> listarRecientes(int limite);

    /**
     * Lista prestamos abiertos (ACTIVO o PARCIAL) filtrables por codigo de prestamo o datos del lector.
     */
    List<Prestamo> listarAbiertos(String filtroTexto);

    /**
     * Busca lectores elegibles para solicitar nuevos prestamos (estado ACTIVO y sin prestamos vencidos)
     * para la busqueda dinamica AJAX.
     */
    List<Lector> buscarLectoresElegibles(String filtroTexto, int limite);
}
