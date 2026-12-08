package modelos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import database.MysqlConexion;
import entidades.Lector;
import interfaces.LectorInterface;

/**
 * Implementacion JDBC pura para el Mantenimiento 3: Lectores.
 * Preserva el historial de prestamos impidiendo bajas fisicas e inactivaciones con prestamos abiertos.
 */
public class LectorModel implements LectorInterface {

    @Override
    public List<Lector> listar(String filtroTexto, String filtroEstado) {
        List<Lector> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_lector, codigo_lector, dni, nombres, apellidos, email, telefono, "
                + "direccion, estado, fecha_registro FROM lector WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (filtroTexto != null && !filtroTexto.trim().isEmpty()) {
            sql.append(" AND (codigo_lector LIKE ? OR dni LIKE ? OR nombres LIKE ? OR apellidos LIKE ? "
                    + "OR CONCAT(nombres, ' ', apellidos) LIKE ? OR email LIKE ?)");
            String like = "%" + filtroTexto.trim() + "%";
            for (int i = 0; i < 6; i++) {
                params.add(like);
            }
        }
        if (Lector.ESTADO_ACTIVO.equalsIgnoreCase(filtroEstado)
                || Lector.ESTADO_SUSPENDIDO.equalsIgnoreCase(filtroEstado)
                || Lector.ESTADO_INACTIVO.equalsIgnoreCase(filtroEstado)) {
            sql.append(" AND estado = ?");
            params.add(filtroEstado.toUpperCase());
        }
        sql.append(" ORDER BY FIELD(estado, 'ACTIVO', 'SUSPENDIDO', 'INACTIVO'), apellidos ASC, nombres ASC");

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
            System.err.println("[LectorModel.listar] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Lector obtenerPorId(int idLector) {
        String sql = "SELECT id_lector, codigo_lector, dni, nombres, apellidos, email, telefono, "
                + "direccion, estado, fecha_registro FROM lector WHERE id_lector = ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return null;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, idLector);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[LectorModel.obtenerPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public int registrar(Lector lector) {
        String sql = "INSERT INTO lector (codigo_lector, dni, nombres, apellidos, email, telefono, direccion, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, lector.getCodigoLector());
                ps.setString(2, lector.getDni());
                ps.setString(3, lector.getNombres());
                ps.setString(4, lector.getApellidos());
                ps.setString(5, lector.getEmail());
                ps.setString(6, lector.getTelefono());
                ps.setString(7, lector.getDireccion());
                ps.setString(8, Lector.ESTADO_ACTIVO);
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("[LectorModel.registrar] " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int editar(Lector lector) {
        String sql = "UPDATE lector SET codigo_lector = ?, dni = ?, nombres = ?, apellidos = ?, "
                + "email = ?, telefono = ?, direccion = ? WHERE id_lector = ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, lector.getCodigoLector());
                ps.setString(2, lector.getDni());
                ps.setString(3, lector.getNombres());
                ps.setString(4, lector.getApellidos());
                ps.setString(5, lector.getEmail());
                ps.setString(6, lector.getTelefono());
                ps.setString(7, lector.getDireccion());
                ps.setInt(8, lector.getIdLector());
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("[LectorModel.editar] " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int cambiarEstado(int idLector, String nuevoEstado) {
        String sqlLock = "SELECT id_lector FROM lector WHERE id_lector = ? FOR UPDATE";
        String sqlAbiertos = "SELECT COUNT(1) FROM prestamo WHERE lector_id = ? AND estado IN ('ACTIVO', 'PARCIAL')";
        String sqlUpdate = "UPDATE lector SET estado = ? WHERE id_lector = ?";

        Connection cn = MysqlConexion.getConexion();
        if (cn == null) {
            return 0;
        }
        try {
            cn.setAutoCommit(false);

            try (PreparedStatement psLock = cn.prepareStatement(sqlLock)) {
                psLock.setInt(1, idLector);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        cn.rollback();
                        return 0;
                    }
                }
            }

            if (Lector.ESTADO_INACTIVO.equals(nuevoEstado)) {
                try (PreparedStatement psCount = cn.prepareStatement(sqlAbiertos)) {
                    psCount.setInt(1, idLector);
                    try (ResultSet rs = psCount.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            cn.rollback();
                            return CODIGO_ERROR_PRESTAMOS_ABIERTOS;
                        }
                    }
                }
            }

            int filas;
            try (PreparedStatement psUpd = cn.prepareStatement(sqlUpdate)) {
                psUpd.setString(1, nuevoEstado);
                psUpd.setInt(2, idLector);
                filas = psUpd.executeUpdate();
            }

            cn.commit();
            return filas;
        } catch (SQLException e) {
            try {
                cn.rollback();
            } catch (SQLException ex) {
                System.err.println("[LectorModel.cambiarEstado.rollback] " + ex.getMessage());
            }
            System.err.println("[LectorModel.cambiarEstado] " + e.getMessage());
            return 0;
        } finally {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException e) {
                System.err.println("[LectorModel.cambiarEstado.close] " + e.getMessage());
            }
        }
    }

    @Override
    public boolean existeCodigo(String codigoLector, int idExcluir) {
        return existeCampo("codigo_lector", codigoLector, idExcluir, true);
    }

    @Override
    public boolean existeDni(String dni, int idExcluir) {
        return existeCampo("dni", dni, idExcluir, false);
    }

    @Override
    public boolean existeEmail(String email, int idExcluir) {
        return existeCampo("email", email, idExcluir, true);
    }

    @Override
    public int contarPrestamosAbiertos(int idLector) {
        String sql = "SELECT COUNT(1) FROM prestamo WHERE lector_id = ? AND estado IN ('ACTIVO', 'PARCIAL')";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, idLector);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[LectorModel.contarPrestamosAbiertos] " + e.getMessage());
            return 0;
        }
    }

    @Override
    public String generarSiguienteCodigo() {
        int siguiente = 1;
        String sql = "SELECT COALESCE(MAX(id_lector), 0) + 1 FROM lector";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn != null) {
                try (PreparedStatement ps = cn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        siguiente = rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[LectorModel.generarSiguienteCodigo] " + e.getMessage());
        }
        return String.format("LEC-%d-%03d", Year.now().getValue(), siguiente);
    }

    private boolean existeCampo(String columnaListaBlanca, String valor, int idExcluir, boolean ignoreCase) {
        String comparacion = ignoreCase
                ? "LOWER(" + columnaListaBlanca + ") = LOWER(?)"
                : columnaListaBlanca + " = ?";
        String sql = "SELECT COUNT(1) FROM lector WHERE " + comparacion + " AND id_lector <> ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return false;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, valor);
                ps.setInt(2, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[LectorModel.existeCampo:" + columnaListaBlanca + "] " + e.getMessage());
            return false;
        }
    }

    private Lector mapear(ResultSet rs) throws SQLException {
        Lector l = new Lector();
        l.setIdLector(rs.getInt("id_lector"));
        l.setCodigoLector(rs.getString("codigo_lector"));
        l.setDni(rs.getString("dni"));
        l.setNombres(rs.getString("nombres"));
        l.setApellidos(rs.getString("apellidos"));
        l.setEmail(rs.getString("email"));
        l.setTelefono(rs.getString("telefono"));
        l.setDireccion(rs.getString("direccion"));
        l.setEstado(rs.getString("estado"));
        Timestamp reg = rs.getTimestamp("fecha_registro");
        if (reg != null) {
            l.setFechaRegistro(reg.toLocalDateTime());
        }
        return l;
    }
}
