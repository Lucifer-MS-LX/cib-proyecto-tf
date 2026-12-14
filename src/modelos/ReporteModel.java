package modelos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import database.MysqlConexion;
import entidades.ReporteLibroPrestadoDTO;
import entidades.ReportePrestamoPeriodoDTO;
import interfaces.ReporteInterface;

/**
 * Implementacion JDBC pura de los dos reportes agregados del sistema.
 * Disenada para evitar conteos duplicados por JOIN:
 * - Reporte 1 consulta exclusivamente la tabla prestamo (1 fila = 1 prestamo).
 * - Reporte 2 parte de prestamo_detalle unido N:1 hacia prestamo, libro y categoria.
 */
public class ReporteModel implements ReporteInterface {

    @Override
    public List<ReportePrestamoPeriodoDTO> generarPrestamosPorPeriodo(LocalDate desde, LocalDate hasta) {
        List<ReportePrestamoPeriodoDTO> lista = new ArrayList<>();
        String sql = "SELECT fecha_prestamo, "
                + "COUNT(*) AS total_prestamos, "
                + "COALESCE(SUM(total_ejemplares), 0) AS total_ejemplares, "
                + "COALESCE(SUM(CASE WHEN estado = 'ACTIVO' THEN 1 ELSE 0 END), 0) AS activos, "
                + "COALESCE(SUM(CASE WHEN estado = 'PARCIAL' THEN 1 ELSE 0 END), 0) AS parciales, "
                + "COALESCE(SUM(CASE WHEN estado = 'DEVUELTO' THEN 1 ELSE 0 END), 0) AS devueltos, "
                + "COALESCE(SUM(CASE WHEN estado = 'ANULADO' THEN 1 ELSE 0 END), 0) AS anulados, "
                + "COALESCE(SUM(CASE WHEN estado IN ('ACTIVO', 'PARCIAL') AND fecha_vencimiento < CURDATE() THEN 1 ELSE 0 END), 0) AS vencidos "
                + "FROM prestamo "
                + "WHERE fecha_prestamo BETWEEN ? AND ? "
                + "GROUP BY fecha_prestamo "
                + "ORDER BY fecha_prestamo DESC";

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(desde));
                ps.setDate(2, Date.valueOf(hasta));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ReportePrestamoPeriodoDTO dto = new ReportePrestamoPeriodoDTO();
                        Date f = rs.getDate("fecha_prestamo");
                        if (f != null) {
                            dto.setFechaPrestamo(f.toLocalDate());
                        }
                        dto.setTotalPrestamos(rs.getInt("total_prestamos"));
                        dto.setTotalEjemplares(rs.getInt("total_ejemplares"));
                        dto.setActivos(rs.getInt("activos"));
                        dto.setParciales(rs.getInt("parciales"));
                        dto.setDevueltos(rs.getInt("devueltos"));
                        dto.setAnulados(rs.getInt("anulados"));
                        dto.setVencidos(rs.getInt("vencidos"));
                        lista.add(dto);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[ReporteModel.generarPrestamosPorPeriodo] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<ReporteLibroPrestadoDTO> generarLibrosMasPrestados(LocalDate desde, LocalDate hasta) {
        List<ReporteLibroPrestadoDTO> lista = new ArrayList<>();
        String sql = "SELECT l.id_libro, l.isbn, l.titulo, l.autor, c.nombre AS categoria_nombre, "
                + "COUNT(pd.id_detalle) AS veces_prestado, "
                + "COALESCE(SUM(pd.cantidad), 0) AS total_ejemplares_prestados, "
                + "COALESCE(SUM(CASE WHEN pd.estado_detalle = 'PRESTADO' THEN pd.cantidad ELSE 0 END), 0) AS actualmente_prestados, "
                + "COALESCE(SUM(CASE WHEN pd.estado_detalle = 'DEVUELTO' THEN pd.cantidad ELSE 0 END), 0) AS devueltos "
                + "FROM prestamo_detalle AS pd "
                + "INNER JOIN prestamo AS p ON pd.prestamo_id = p.id_prestamo "
                + "INNER JOIN libro AS l ON pd.libro_id = l.id_libro "
                + "INNER JOIN categoria AS c ON l.categoria_id = c.id_categoria "
                + "WHERE p.estado <> 'ANULADO' "
                + "  AND pd.estado_detalle <> 'ANULADO' "
                + "  AND p.fecha_prestamo BETWEEN ? AND ? "
                + "GROUP BY l.id_libro, l.isbn, l.titulo, l.autor, c.nombre "
                + "ORDER BY total_ejemplares_prestados DESC, l.titulo ASC";

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(desde));
                ps.setDate(2, Date.valueOf(hasta));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ReporteLibroPrestadoDTO dto = new ReporteLibroPrestadoDTO();
                        dto.setIdLibro(rs.getInt("id_libro"));
                        dto.setIsbn(rs.getString("isbn"));
                        dto.setTitulo(rs.getString("titulo"));
                        dto.setAutor(rs.getString("autor"));
                        dto.setCategoriaNombre(rs.getString("categoria_nombre"));
                        dto.setVecesPrestado(rs.getInt("veces_prestado"));
                        dto.setTotalEjemplaresPrestados(rs.getInt("total_ejemplares_prestados"));
                        dto.setActualmentePrestados(rs.getInt("actualmente_prestados"));
                        dto.setDevueltos(rs.getInt("devueltos"));
                        lista.add(dto);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[ReporteModel.generarLibrosMasPrestados] " + e.getMessage());
        }
        return lista;
    }

    protected Connection abrirConexion() {
        return MysqlConexion.getConexion();
    }
}
