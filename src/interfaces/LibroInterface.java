package interfaces;

import java.util.List;

import entidades.Libro;

/**
 * Contrato DAO para el Mantenimiento 2: Catalogo de libros.
 */
public interface LibroInterface {

    int CODIGO_ERROR_STOCK_INSUFICIENTE = -2;
    int CODIGO_ERROR_EJEMPLARES_PRESTADOS = -3;

    List<Libro> listar(String filtroTexto, Integer categoriaId, String filtroEstado);

    Libro obtenerPorId(int idLibro);

    int registrar(Libro libro);

    /**
     * Actualiza metadatos y stock_total protegiendo la invariante de stock mediante bloqueo de fila.
     * Retorna 1 si actualizo, 0 si no existe o fallo, o CODIGO_ERROR_STOCK_INSUFICIENTE (-2)
     * si el nuevo stock_total es menor a los ejemplares actualmente prestados.
     */
    int editar(Libro libro);

    /**
     * Activa o inactiva un libro. Impide inactivar si existen ejemplares actualmente prestados,
     * retornando CODIGO_ERROR_EJEMPLARES_PRESTADOS (-3).
     */
    int cambiarEstado(int idLibro, boolean activo);

    boolean existeIsbn(String isbn, int idExcluir);
}
