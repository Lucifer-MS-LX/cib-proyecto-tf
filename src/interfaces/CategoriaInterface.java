package interfaces;

import java.util.List;

import entidades.Categoria;

/**
 * Contrato DAO para el Mantenimiento 1: Categorias bibliograficas.
 */
public interface CategoriaInterface {

    List<Categoria> listar(String filtroTexto, String filtroEstado);

    List<Categoria> listarActivas();

    Categoria obtenerPorId(int idCategoria);

    int registrar(Categoria categoria);

    int editar(Categoria categoria);

    int cambiarEstado(int idCategoria, boolean activo);

    boolean existeCodigo(String codigo, int idExcluir);

    boolean existeNombre(String nombre, int idExcluir);

    int contarLibrosActivos(int idCategoria);
}
