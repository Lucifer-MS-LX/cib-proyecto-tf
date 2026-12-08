package modelos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.MysqlConexion;
import entidades.Categoria;
import interfaces.CategoriaInterface;

/**
 * Implementacion JDBC pura para el Mantenimiento 1: Categorias.
 */
public class CategoriaModel implements CategoriaInterface {

    @Override
    public List<Categoria> listar(String filtroTexto, String filtroEstado) {
        List<Categoria> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_categoria, codigo, nombre, descripcion, activo FROM categoria WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (filtroTexto != null && !filtroTexto.trim().isEmpty()) {
            sql.append(" AND (codigo LIKE ? OR nombre LIKE ? OR COALESCE(descripcion, '') LIKE ?)");
            String like = "%" + filtroTexto.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("ACTIVO".equalsIgnoreCase(filtroEstado)) {
            sql.append(" AND activo = TRUE");
        } else if ("INACTIVO".equalsIgnoreCase(filtroEstado)) {
            sql.append(" AND activo = FALSE");
        }
        sql.append(" ORDER BY activo DESC, nombre ASC");

        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapear(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[CategoriaModel.listar] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Categoria> listarActivas() {
        return listar(null, "ACTIVO");
    }

    @Override
    public Categoria obtenerPorId(int idCategoria) {
        String sql = "SELECT id_categoria, codigo, nombre, descripcion, activo FROM categoria WHERE id_categoria = ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return null;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, idCategoria);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[CategoriaModel.obtenerPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public int registrar(Categoria categoria) {
        String sql = "INSERT INTO categoria (codigo, nombre, descripcion, activo) VALUES (?, ?, ?, ?)";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, categoria.getCodigo());
                ps.setString(2, categoria.getNombre());
                ps.setString(3, categoria.getDescripcion());
                ps.setBoolean(4, categoria.isActivo());
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("[CategoriaModel.registrar] " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int editar(Categoria categoria) {
        String sql = "UPDATE categoria SET codigo = ?, nombre = ?, descripcion = ? WHERE id_categoria = ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, categoria.getCodigo());
                ps.setString(2, categoria.getNombre());
                ps.setString(3, categoria.getDescripcion());
                ps.setInt(4, categoria.getIdCategoria());
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("[CategoriaModel.editar] " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int cambiarEstado(int idCategoria, boolean activo) {
        String sqlLock = "SELECT id_categoria FROM categoria WHERE id_categoria = ? FOR UPDATE";
        String sqlActivos = "SELECT COUNT(1) FROM libro WHERE categoria_id = ? AND activo = TRUE";
        String sqlUpdate = "UPDATE categoria SET activo = ? WHERE id_categoria = ?";

        Connection cn = MysqlConexion.getConexion();
        if (cn == null) {
            return 0;
        }
        try {
            cn.setAutoCommit(false);

            try (PreparedStatement psLock = cn.prepareStatement(sqlLock)) {
                psLock.setInt(1, idCategoria);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        cn.rollback();
                        return 0;
                    }
                }
            }

            if (!activo) {
                try (PreparedStatement psCount = cn.prepareStatement(sqlActivos)) {
                    psCount.setInt(1, idCategoria);
                    try (ResultSet rs = psCount.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            cn.rollback();
                            return -2;
                        }
                    }
                }
            }

            int filas;
            try (PreparedStatement psUpd = cn.prepareStatement(sqlUpdate)) {
                psUpd.setBoolean(1, activo);
                psUpd.setInt(2, idCategoria);
                filas = psUpd.executeUpdate();
            }

            cn.commit();
            return filas;
        } catch (SQLException e) {
            try {
                cn.rollback();
            } catch (SQLException ex) {
                System.err.println("[CategoriaModel.cambiarEstado.rollback] " + ex.getMessage());
            }
            System.err.println("[CategoriaModel.cambiarEstado] " + e.getMessage());
            return 0;
        } finally {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException e) {
                System.err.println("[CategoriaModel.cambiarEstado.close] " + e.getMessage());
            }
        }
    }

    @Override
    public boolean existeCodigo(String codigo, int idExcluir) {
        String sql = "SELECT COUNT(1) FROM categoria WHERE UPPER(codigo) = UPPER(?) AND id_categoria <> ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return false;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, codigo);
                ps.setInt(2, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[CategoriaModel.existeCodigo] " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean existeNombre(String nombre, int idExcluir) {
        String sql = "SELECT COUNT(1) FROM categoria WHERE LOWER(nombre) = LOWER(?) AND id_categoria <> ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return false;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, nombre);
                ps.setInt(2, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[CategoriaModel.existeNombre] " + e.getMessage());
            return false;
        }
    }

    @Override
    public int contarLibrosActivos(int idCategoria) {
        String sql = "SELECT COUNT(1) FROM libro WHERE categoria_id = ? AND activo = TRUE";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, idCategoria);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[CategoriaModel.contarLibrosActivos] " + e.getMessage());
            return 0;
        }
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setIdCategoria(rs.getInt("id_categoria"));
        c.setCodigo(rs.getString("codigo"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }
}
