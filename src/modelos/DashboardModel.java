package modelos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.MysqlConexion;
import entidades.DashboardKpiDTO;
import entidades.Libro;
import entidades.Prestamo;
import interfaces.DashboardInterface;

/**
 * Consultas reales de KPIs y resumenes del Dashboard directamente contra MySQL 8.
 */
public class DashboardModel implements DashboardInterface {

    @Override
    public DashboardKpiDTO obtenerKpis() {
        DashboardKpiDTO kpi = new DashboardKpiDTO();
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return kpi;
            }

            // Categorias activas
            String sqlCat = "SELECT COUNT(*) FROM categoria WHERE activo = TRUE";
            try (PreparedStatement ps = cn.prepareStatement(sqlCat);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kpi.setCategoriasActivas(rs.getInt(1));
                }
            }

            // Indicadores de libros activos y ejemplares
            String sqlLibros = "SELECT COUNT(*) AS activos, "
                    + "COALESCE(SUM(stock_total), 0) AS total_ej, "
                    + "COALESCE(SUM(stock_disponible), 0) AS disp_ej, "
                    + "COALESCE(SUM(CASE WHEN stock_disponible = 0 THEN 1 ELSE 0 END), 0) AS agotados "
                    + "FROM libro WHERE activo = TRUE";
            try (PreparedStatement ps = cn.prepareStatement(sqlLibros);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kpi.setLibrosActivos(rs.getInt("activos"));
                    kpi.setTotalEjemplares(rs.getInt("total_ej"));
                    kpi.setEjemplaresDisponibles(rs.getInt("disp_ej"));
                    kpi.setLibrosAgotados(rs.getInt("agotados"));
                }
            }

            // Indicadores de lectores
            String sqlLectores = "SELECT "
                    + "COALESCE(SUM(CASE WHEN estado = 'ACTIVO' THEN 1 ELSE 0 END), 0) AS activos, "
                    + "COALESCE(SUM(CASE WHEN estado = 'SUSPENDIDO' THEN 1 ELSE 0 END), 0) AS suspendidos "
                    + "FROM lector";
            try (PreparedStatement ps = cn.prepareStatement(sqlLectores);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kpi.setLectoresActivos(rs.getInt("activos"));
                    kpi.setLectoresSuspendidos(rs.getInt("suspendidos"));
                }
            }

            // Indicadores de prestamos
            String sqlPrestamos = "SELECT "
                    + "COALESCE(SUM(CASE WHEN estado IN ('ACTIVO', 'PARCIAL') THEN 1 ELSE 0 END), 0) AS abiertos, "
                    + "COALESCE(SUM(CASE WHEN estado IN ('ACTIVO', 'PARCIAL') AND fecha_vencimiento < CURDATE() THEN 1 ELSE 0 END), 0) AS vencidos, "
                    + "COALESCE(SUM(CASE WHEN estado = 'DEVUELTO' THEN 1 ELSE 0 END), 0) AS devueltos "
                    + "FROM prestamo";
            try (PreparedStatement ps = cn.prepareStatement(sqlPrestamos);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kpi.setPrestamosAbiertos(rs.getInt("abiertos"));
                    kpi.setPrestamosVencidos(rs.getInt("vencidos"));
                    kpi.setPrestamosDevueltos(rs.getInt("devueltos"));
                }
            }
        } catch (SQLException e) {
            System.err.println("[DashboardModel.obtenerKpis] " + e.getMessage());
        }
        return kpi;
    }

    @Override
    public List<Libro> listarLibrosStockCritico(int limite) {
        List<Libro> lista = new ArrayList<>();
        int max = Math.max(1, Math.min(limite, 20));
        String sql = "SELECT l.id_libro, l.isbn, l.titulo, l.autor, l.editorial, l.anio_publicacion, "
                + "l.categoria_id, c.nombre AS categoria_nombre, l.stock_total, l.stock_disponible, l.activo "
                + "FROM libro AS l "
                + "INNER JOIN categoria AS c ON l.categoria_id = c.id_categoria "
                + "WHERE l.activo = TRUE AND l.stock_disponible <= 2 "
                + "ORDER BY l.stock_disponible ASC, l.titulo ASC "
                + "LIMIT ?";

        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, max);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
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
                        lista.add(l);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[DashboardModel.listarLibrosStockCritico] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Prestamo> listarPrestamosRecientes(int limite) {
        List<Prestamo> lista = new ArrayList<>();
        int max = Math.max(1, Math.min(limite, 20));
        String sql = "SELECT p.id_prestamo, p.codigo_prestamo, p.lector_id, p.usuario_id, "
                + "p.fecha_prestamo, p.fecha_vencimiento, p.fecha_cierre, p.total_ejemplares, p.estado, "
                + "lec.codigo_lector, lec.dni AS lector_dni, CONCAT(lec.nombres, ' ', lec.apellidos) AS lector_nombre, "
                + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre "
                + "FROM prestamo AS p "
                + "INNER JOIN lector AS lec ON p.lector_id = lec.id_lector "
                + "INNER JOIN usuario AS u ON p.usuario_id = u.id_usuario "
                + "INNER JOIN persona AS per ON u.persona_id = per.id_persona "
                + "ORDER BY p.fecha_prestamo DESC, p.id_prestamo DESC "
                + "LIMIT ?";

        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, max);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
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
                        p.setLectorCodigo(rs.getString("codigo_lector"));
                        p.setLectorDni(rs.getString("lector_dni"));
                        p.setLectorNombre(rs.getString("lector_nombre"));
                        p.setUsuarioNombre(rs.getString("usuario_nombre"));
                        lista.add(p);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[DashboardModel.listarPrestamosRecientes] " + e.getMessage());
        }
        return lista;
    }
}
