package modelos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import database.MysqlConexion;
import entidades.Libro;
import entidades.Prestamo;
import entidades.PrestamoDetalle;
import interfaces.ConsultaInterface;

/**
 * Implementacion JDBC pura para los dos casos de uso de consulta independientes.
 * Todas las consultas usan PreparedStatement con filtros parametrizados y WHERE 1 = 1.
 */
public class ConsultaModel implements ConsultaInterface {

    @Override
    public List<Libro> consultarCatalogo(String titulo, String autor, String isbn,
                                         Integer categoriaId, String disponibilidad) {
        List<Libro> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT l.id_libro, l.isbn, l.titulo, l.autor, l.editorial, l.anio_publicacion, "
                + "l.categoria_id, c.nombre AS categoria_nombre, "
                + "l.stock_total, l.stock_disponible, l.activo, l.fecha_registro "
                + "FROM libro AS l "
                + "INNER JOIN categoria AS c ON l.categoria_id = c.id_categoria "
                + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (titulo != null && !titulo.trim().isEmpty()) {
            sql.append(" AND l.titulo LIKE ?");
            params.add("%" + titulo.trim() + "%");
        }
        if (autor != null && !autor.trim().isEmpty()) {
            sql.append(" AND l.autor LIKE ?");
            params.add("%" + autor.trim() + "%");
        }
        if (isbn != null && !isbn.trim().isEmpty()) {
            sql.append(" AND l.isbn LIKE ?");
            params.add("%" + isbn.trim() + "%");
        }
        if (categoriaId != null && categoriaId > 0) {
            sql.append(" AND l.categoria_id = ?");
            params.add(categoriaId);
        }
        if ("DISPONIBLE".equalsIgnoreCase(disponibilidad)) {
            sql.append(" AND l.activo = TRUE AND l.stock_disponible > 0");
        } else if ("AGOTADO".equalsIgnoreCase(disponibilidad)) {
            sql.append(" AND l.activo = TRUE AND l.stock_disponible = 0");
        } else if ("INACTIVO".equalsIgnoreCase(disponibilidad)) {
            sql.append(" AND l.activo = FALSE");
        } else if ("ACTIVO".equalsIgnoreCase(disponibilidad)) {
            sql.append(" AND l.activo = TRUE");
        }
        sql.append(" ORDER BY l.activo DESC, l.stock_disponible DESC, l.titulo ASC");

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearLibro(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[ConsultaModel.consultarCatalogo] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Prestamo> consultarHistorialPrestamos(String codigoPrestamo, String lectorTexto,
                                                      LocalDate fechaDesde, LocalDate fechaHasta,
                                                      String estadoFiltro) {
        Map<Integer, Prestamo> mapaPrestamos = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_prestamo, p.codigo_prestamo, p.lector_id, p.usuario_id, "
                + "p.fecha_prestamo, p.fecha_vencimiento, p.fecha_cierre, p.total_ejemplares, "
                + "p.estado, p.observacion, p.fecha_registro, "
                + "lec.codigo_lector, lec.dni AS lector_dni, CONCAT(lec.nombres, ' ', lec.apellidos) AS lector_nombre, "
                + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre "
                + "FROM prestamo AS p "
                + "INNER JOIN lector AS lec ON p.lector_id = lec.id_lector "
                + "INNER JOIN usuario AS u ON p.usuario_id = u.id_usuario "
                + "INNER JOIN persona AS per ON u.persona_id = per.id_persona "
                + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (codigoPrestamo != null && !codigoPrestamo.trim().isEmpty()) {
            sql.append(" AND p.codigo_prestamo LIKE ?");
            params.add("%" + codigoPrestamo.trim() + "%");
        }
        if (lectorTexto != null && !lectorTexto.trim().isEmpty()) {
            sql.append(" AND (lec.codigo_lector LIKE ? OR lec.dni LIKE ? "
                    + "OR lec.nombres LIKE ? OR lec.apellidos LIKE ? "
                    + "OR CONCAT(lec.nombres, ' ', lec.apellidos) LIKE ?)");
            String like = "%" + lectorTexto.trim() + "%";
            for (int i = 0; i < 5; i++) {
                params.add(like);
            }
        }
        if (fechaDesde != null) {
            sql.append(" AND p.fecha_prestamo >= ?");
            params.add(Date.valueOf(fechaDesde));
        }
        if (fechaHasta != null) {
            sql.append(" AND p.fecha_prestamo <= ?");
            params.add(Date.valueOf(fechaHasta));
        }
        if (estadoFiltro != null && !estadoFiltro.trim().isEmpty()) {
            String est = estadoFiltro.trim().toUpperCase();
            switch (est) {
                case "ACTIVO", "PARCIAL", "DEVUELTO", "ANULADO" -> {
                    sql.append(" AND p.estado = ?");
                    params.add(est);
                }
                case "VENCIDO" -> {
                    // Estado calculado: prestamo abierto cuya fecha de vencimiento ya paso
                    sql.append(" AND p.estado IN ('ACTIVO', 'PARCIAL') AND p.fecha_vencimiento < CURDATE()");
                }
                default -> {
                    // Ignorar valores fuera de lista blanca
                }
            }
        }
        sql.append(" ORDER BY p.fecha_prestamo DESC, p.id_prestamo DESC");

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return new ArrayList<>();
            }
            try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Prestamo p = mapearPrestamo(rs);
                        mapaPrestamos.put(p.getIdPrestamo(), p);
                    }
                }
            }

            if (!mapaPrestamos.isEmpty()) {
                cargarDetallesEnLote(cn, mapaPrestamos);
            }
        } catch (SQLException e) {
            System.err.println("[ConsultaModel.consultarHistorialPrestamos] " + e.getMessage());
        }
        return new ArrayList<>(mapaPrestamos.values());
    }

    private void cargarDetallesEnLote(Connection cn, Map<Integer, Prestamo> mapaPrestamos) throws SQLException {
        List<Integer> ids = new ArrayList<>(mapaPrestamos.keySet());
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                placeholders.append(',');
            }
            placeholders.append('?');
        }

        String sqlDet = "SELECT pd.id_detalle, pd.prestamo_id, pd.libro_id, pd.cantidad, "
                + "pd.estado_detalle, pd.fecha_devolucion_real, pd.observacion_devolucion, "
                + "l.isbn AS libro_isbn, l.titulo AS libro_titulo, l.autor AS libro_autor "
                + "FROM prestamo_detalle AS pd "
                + "INNER JOIN libro AS l ON pd.libro_id = l.id_libro "
                + "WHERE pd.prestamo_id IN (" + placeholders + ") "
                + "ORDER BY pd.prestamo_id DESC, pd.id_detalle ASC";

        try (PreparedStatement ps = cn.prepareStatement(sqlDet)) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 1, ids.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PrestamoDetalle d = new PrestamoDetalle();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setPrestamoId(rs.getInt("prestamo_id"));
                    d.setLibroId(rs.getInt("libro_id"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setEstadoDetalle(rs.getString("estado_detalle"));
                    Date fdev = rs.getDate("fecha_devolucion_real");
                    if (fdev != null) {
                        d.setFechaDevolucionReal(fdev.toLocalDate());
                    }
                    d.setObservacionDevolucion(rs.getString("observacion_devolucion"));
                    d.setLibroIsbn(rs.getString("libro_isbn"));
                    d.setLibroTitulo(rs.getString("libro_titulo"));
                    d.setLibroAutor(rs.getString("libro_autor"));

                    Prestamo padre = mapaPrestamos.get(d.getPrestamoId());
                    if (padre != null) {
                        padre.getDetalles().add(d);
                    }
                }
            }
        }
    }

    private Libro mapearLibro(ResultSet rs) throws SQLException {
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

    private Prestamo mapearPrestamo(ResultSet rs) throws SQLException {
        Prestamo p = new Prestamo();
        p.setIdPrestamo(rs.getInt("id_prestamo"));
        p.setCodigoPrestamo(rs.getString("codigo_prestamo"));
        p.setLectorId(rs.getInt("lector_id"));
        p.setUsuarioId(rs.getInt("usuario_id"));
        Date fp = rs.getDate("fecha_prestamo");
        if (fp != null) {
            p.setFechaPrestamo(fp.toLocalDate());
        }
        Date fv = rs.getDate("fecha_vencimiento");
        if (fv != null) {
            p.setFechaVencimiento(fv.toLocalDate());
        }
        Date fc = rs.getDate("fecha_cierre");
        if (fc != null) {
            p.setFechaCierre(fc.toLocalDate());
        }
        p.setTotalEjemplares(rs.getInt("total_ejemplares"));
        p.setEstado(rs.getString("estado"));
        p.setObservacion(rs.getString("observacion"));
        Timestamp reg = rs.getTimestamp("fecha_registro");
        if (reg != null) {
            p.setFechaRegistro(reg.toLocalDateTime());
        }
        p.setLectorCodigo(rs.getString("codigo_lector"));
        p.setLectorDni(rs.getString("lector_dni"));
        p.setLectorNombre(rs.getString("lector_nombre"));
        p.setUsuarioNombre(rs.getString("usuario_nombre"));
        return p;
    }

    protected Connection abrirConexion() {
        return MysqlConexion.getConexion();
    }
}
