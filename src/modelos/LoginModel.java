package modelos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import database.MysqlConexion;
import entidades.Usuario;
import interfaces.LoginInterface;

/**
 * Implementacion JDBC pura para autenticacion sobre las tablas usuario, persona y rol.
 */
public class LoginModel implements LoginInterface {

    @Override
    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT u.id_usuario, u.email, u.password_hash, u.persona_id, u.rol_id, "
                + "u.activo, u.ultimo_acceso, u.fecha_creacion, "
                + "p.nombres, p.apellidos, p.dni, r.nombre AS rol_nombre "
                + "FROM usuario AS u "
                + "INNER JOIN persona AS p ON u.persona_id = p.id_persona "
                + "INNER JOIN rol AS r ON u.rol_id = r.id_rol "
                + "WHERE LOWER(u.email) = LOWER(?)";

        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return null;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Usuario u = new Usuario();
                        u.setIdUsuario(rs.getInt("id_usuario"));
                        u.setEmail(rs.getString("email"));
                        u.setPasswordHash(rs.getString("password_hash"));
                        u.setPersonaId(rs.getInt("persona_id"));
                        u.setRolId(rs.getInt("rol_id"));
                        u.setActivo(rs.getBoolean("activo"));
                        Timestamp ultimo = rs.getTimestamp("ultimo_acceso");
                        if (ultimo != null) {
                            u.setUltimoAcceso(ultimo.toLocalDateTime());
                        }
                        Timestamp creacion = rs.getTimestamp("fecha_creacion");
                        if (creacion != null) {
                            u.setFechaCreacion(creacion.toLocalDateTime());
                        }
                        u.setNombres(rs.getString("nombres"));
                        u.setApellidos(rs.getString("apellidos"));
                        u.setDni(rs.getString("dni"));
                        u.setRolNombre(rs.getString("rol_nombre"));
                        return u;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[LoginModel.buscarPorEmail] " + e.getMessage());
        }
        return null;
    }

    @Override
    public void actualizarUltimoAcceso(int idUsuario) {
        String sql = "UPDATE usuario SET ultimo_acceso = NOW() WHERE id_usuario = ?";
        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                return;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("[LoginModel.actualizarUltimoAcceso] " + e.getMessage());
        }
    }
}
