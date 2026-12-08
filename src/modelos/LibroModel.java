package modelos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import database.MysqlConexion;
import entidades.Libro;
import interfaces.LibroInterface;

/**
 * Implementacion JDBC pura para el Mantenimiento 2: Libros.
 * Protege la invariante 0 <= stock_disponible <= stock_total mediante bloqueos FOR UPDATE.
 */
public class LibroModel implements LibroInterface {

    @Override
    public List<Libro> listar(String filtroTexto, Integer categoriaId, String filtroEstado) {
        List<Libro> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT l.id_libro, l.isbn, l.titulo, l.autor, l.editorial, l.anio_publicacion, "
                + "l.categoria_id, c.nombre AS categoria_nombre, "
                + "l.stock_total, l.stock_disponible, l.activo, l.fecha_registro "
                + "FROM libro AS l "
                + "INNER JOIN categoria AS c ON l.categoria_id = c.id_categoria "
                + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (filtroTexto != null && !filtroTexto.trim().isEmpty()) {
            sql.append(" AND (l.titulo LIKE ? OR l.autor LIKE ? OR l.isbn LIKE ? OR l.editorial LIKE ?)");
            String like = "%" + filtroTexto.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoriaId != null && categoriaId > 0) {
            sql.append(" AND l.categoria_id = ?");
            params.add(categoriaId);
        }
        if ("DISPONIBLE".equalsIgnoreCase(filtroEstado)) {
            sql.append(" AND l.activo = TRUE AND l.stock_disponible > 0");
        } else if ("AGOTADO".equalsIgnoreCase(filtroEstado)) {
            sql.append(" AND l.activo = TRUE AND l.stock_disponible = 0");
        } else if ("INACTIVO".equalsIgnoreCase(filtroEstado)) {
            sql.append(" AND l.activo = FALSE");
        } else if ("ACTIVO".equalsIgnoreCase(filtroEstado)) {
            sql.append(" AND l.activo = TRUE");
        }
        sql.append(" ORDER BY l.activo DESC, l.id_libro DESC");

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
            System.err.println("[LibroModel.listar] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Libro obtenerPorId(int idLibro) {
        String sql = "SELECT l.id_libro, l.isbn, l.titulo, l.autor, l.editorial, l.anio_publicacion, "
                + "l.categoria_id, c.nombre AS categoria_nombre, "
                + "l.stock_total, l.stock_disponible, l.activo, l.fecha_registro "
                + "FROM libro AS l "
                + "INNER JOIN categoria AS c ON l.categoria_id = c.id_categoria "
                + "WHERE l.id_libro = ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return null;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, idLibro);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[LibroModel.obtenerPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public int registrar(Libro libro) {
        String sql = "INSERT INTO libro (isbn, titulo, autor, editorial, anio_publicacion, "
                + "categoria_id, stock_total, stock_disponible, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, libro.getIsbn());
                ps.setString(2, libro.getTitulo());
                ps.setString(3, libro.getAutor());
                ps.setString(4, libro.getEditorial());
                if (libro.getAnioPublicacion() != null) {
                    ps.setInt(5, libro.getAnioPublicacion());
                } else {
                    ps.setNull(5, Types.SMALLINT);
                }
                ps.setInt(6, libro.getCategoriaId());
                ps.setInt(7, libro.getStockTotal());
                // Al registrar un libro nuevo, el stock disponible equivale al stock total
                ps.setInt(8, libro.getStockTotal());
                ps.setBoolean(9, true);
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("[LibroModel.registrar] " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int editar(Libro libro) {
        String sqlLock = "SELECT stock_total, stock_disponible FROM libro WHERE id_libro = ? FOR UPDATE";
        String sqlUpdate = "UPDATE libro SET isbn = ?, titulo = ?, autor = ?, editorial = ?, "
                + "anio_publicacion = ?, categoria_id = ?, stock_total = ?, stock_disponible = ? "
                + "WHERE id_libro = ?";

        Connection cn = MysqlConexion.getConexion();
        if (cn == null) {
            return 0;
        }
        try {
            cn.setAutoCommit(false);

            int actualTotal;
            int actualDisponible;
            try (PreparedStatement psLock = cn.prepareStatement(sqlLock)) {
                psLock.setInt(1, libro.getIdLibro());
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        cn.rollback();
                        return 0;
                    }
                    actualTotal = rs.getInt("stock_total");
                    actualDisponible = rs.getInt("stock_disponible");
                }
            }

            int prestados = Math.max(0, actualTotal - actualDisponible);
            int nuevoTotal = libro.getStockTotal();
            if (nuevoTotal < prestados) {
                cn.rollback();
                return CODIGO_ERROR_STOCK_INSUFICIENTE;
            }
            int nuevoDisponible = nuevoTotal - prestados;

            int filas;
            try (PreparedStatement psUpd = cn.prepareStatement(sqlUpdate)) {
                psUpd.setString(1, libro.getIsbn());
                psUpd.setString(2, libro.getTitulo());
                psUpd.setString(3, libro.getAutor());
                psUpd.setString(4, libro.getEditorial());
                if (libro.getAnioPublicacion() != null) {
                    psUpd.setInt(5, libro.getAnioPublicacion());
                } else {
                    psUpd.setNull(5, Types.SMALLINT);
                }
                psUpd.setInt(6, libro.getCategoriaId());
                psUpd.setInt(7, nuevoTotal);
                psUpd.setInt(8, nuevoDisponible);
                psUpd.setInt(9, libro.getIdLibro());
                filas = psUpd.executeUpdate();
            }

            cn.commit();
            return filas;
        } catch (SQLException e) {
            try {
                cn.rollback();
            } catch (SQLException ex) {
                System.err.println("[LibroModel.editar.rollback] " + ex.getMessage());
            }
            System.err.println("[LibroModel.editar] " + e.getMessage());
            return 0;
        } finally {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException e) {
                System.err.println("[LibroModel.editar.close] " + e.getMessage());
            }
        }
    }

    @Override
    public int cambiarEstado(int idLibro, boolean activo) {
        String sqlLock = "SELECT stock_total, stock_disponible FROM libro WHERE id_libro = ? FOR UPDATE";
        String sqlUpdate = "UPDATE libro SET activo = ? WHERE id_libro = ?";

        Connection cn = MysqlConexion.getConexion();
        if (cn == null) {
            return 0;
        }
        try {
            cn.setAutoCommit(false);

            int stockTotal;
            int stockDisponible;
            try (PreparedStatement psLock = cn.prepareStatement(sqlLock)) {
                psLock.setInt(1, idLibro);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        cn.rollback();
                        return 0;
                    }
                    stockTotal = rs.getInt("stock_total");
                    stockDisponible = rs.getInt("stock_disponible");
                }
            }

            if (!activo && stockDisponible < stockTotal) {
                cn.rollback();
                return CODIGO_ERROR_EJEMPLARES_PRESTADOS;
            }

            int filas;
            try (PreparedStatement psUpd = cn.prepareStatement(sqlUpdate)) {
                psUpd.setBoolean(1, activo);
                psUpd.setInt(2, idLibro);
                filas = psUpd.executeUpdate();
            }

            cn.commit();
            return filas;
        } catch (SQLException e) {
            try {
                cn.rollback();
            } catch (SQLException ex) {
                System.err.println("[LibroModel.cambiarEstado.rollback] " + ex.getMessage());
            }
            System.err.println("[LibroModel.cambiarEstado] " + e.getMessage());
            return 0;
        } finally {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException e) {
                System.err.println("[LibroModel.cambiarEstado.close] " + e.getMessage());
            }
        }
    }

    @Override
    public boolean existeIsbn(String isbn, int idExcluir) {
        String sql = "SELECT COUNT(1) FROM libro WHERE UPPER(isbn) = UPPER(?) AND id_libro <> ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return false;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, isbn);
                ps.setInt(2, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[LibroModel.existeIsbn] " + e.getMessage());
            return false;
        }
    }

    private Libro mapear(ResultSet rs) throws SQLException {
        Libro l = new Libro();
        l.setIdLibro(rs.getInt("id_libro"));
        l.setIsbn(rs.getString("isbn"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setEditorial(rs.getString("editorial"));
        int anio = rs.getInt("anio_publicacion");
        l.setAnioPublicacion(rs.wasNull() ? null : anio);
        l.setCategoriaId(rs.getInt("categoria_id"));
        l.setCategoriaNombre(rs.getString("categoria_nombre"));
        l.setStockTotal(rs.getInt("stock_total"));
        l.setStockDisponible(rs.getInt("stock_disponible"));
        l.setActivo(rs.getBoolean("activo"));
        Timestamp reg = rs.getTimestamp("fecha_registro");
        if (reg != null) {
            l.setFechaRegistro(reg.toLocalDateTime());
        }
        return l;
    }
}
