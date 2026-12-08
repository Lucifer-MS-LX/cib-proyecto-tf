package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import dao.DAOFactory;
import util.PasswordUtil;

/**
 * Prueba de consola para verificar en Etapa 1:
 * 1. Resolucion de DAOFactory / MySQLDAOFactory (solo motor MySQL).
 * 2. Hashing y verificacion PBKDF2WithHmacSHA256.
 * 3. Conexion JDBC a MySQL 8 via db.properties.
 * 4. Existencia, conteo de semillas e invariante de stock en las 8 tablas.
 */
public class TestConexion {

    private static final List<String> TABLAS_ESPERADAS = List.of(
            "rol",
            "persona",
            "usuario",
            "categoria",
            "libro",
            "lector",
            "prestamo",
            "prestamo_detalle"
    );

    public static void main(String[] args) {
        System.out.println("=== BiblioSystem - Verificacion Etapa 1 (Infraestructura y Persistencia) ===");

        // 1. Verificar DAOFactory (solo MySQL soportado)
        DAOFactory factory = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
        System.out.println("[OK] DAOFactory resuelto: " + factory.getClass().getSimpleName()
                + " -> " + factory.getMotorNombre());
        try {
            DAOFactory.getDaoFactory(99);
            System.err.println("[ERROR] DAOFactory debio rechazar motores no soportados.");
            System.exit(1);
        } catch (IllegalArgumentException esperado) {
            System.out.println("[OK] Motor no soportado rechazado correctamente.");
        }

        // 2. Verificar PasswordUtil (PBKDF2WithHmacSHA256)
        String muestra = "PruebaSegura#2026";
        String hash = PasswordUtil.generarHash(muestra);
        if (!PasswordUtil.verificar(muestra, hash) || PasswordUtil.verificar("ClaveIncorrecta", hash)) {
            System.err.println("[ERROR] Fallo en la verificacion de PasswordUtil.");
            System.exit(1);
        }
        System.out.println("[OK] PasswordUtil verificado (PBKDF2WithHmacSHA256 + salt individual).");

        // 3. Verificar conexion MySQL 8
        if (!MysqlConexion.existeConfiguracion()) {
            System.err.println("[AVISO] No existe db.properties en el classpath.");
            System.err.println("        Copie src/db.properties.example como src/db.properties (y WEB-INF/classes/db.properties)");
            System.err.println("        con sus credenciales locales de MySQL 8.");
            System.exit(2);
        }

        try (Connection cn = MysqlConexion.getConexion()) {
            if (cn == null) {
                System.err.println("[ERROR] No se pudo abrir conexion con MySQL 8.");
                System.exit(3);
            }

            DatabaseMetaData meta = cn.getMetaData();
            String bdActiva = consultarTextoSimple(cn, "SELECT DATABASE()");
            System.out.println("[OK] Conexion establecida con " + meta.getDatabaseProductName()
                    + " " + meta.getDatabaseProductVersion() + " | BD activa: " + bdActiva);

            // 4. Verificar existencia y conteo de registros en las 8 tablas
            System.out.println("--- Verificacion de las 8 tablas ---");
            for (String tabla : TABLAS_ESPERADAS) {
                int total = contarRegistros(cn, tabla);
                System.out.printf("  %-18s : %d registro(s)%n", tabla, total);
            }

            // 5. Verificar invariante de stock entre libro y prestamo_detalle
            int inconsistencias = contarInconsistenciasStock(cn);
            if (inconsistencias == 0) {
                System.out.println("[OK] Invariante de stock verificada: stock_total - stock_disponible == ejemplares PRESTADO.");
            } else {
                System.err.println("[ERROR] Se detectaron " + inconsistencias + " libro(s) con inconsistencia de stock.");
                System.exit(4);
            }

            // 6. Verificar formato PBKDF2 en tabla usuario
            int usuariosSinPbkdf2 = contarUsuariosSinPbkdf2(cn);
            if (usuariosSinPbkdf2 == 0) {
                System.out.println("[OK] Todas las cuentas en 'usuario' usan formato PBKDF2.");
            } else {
                System.err.println("[ERROR] Existen " + usuariosSinPbkdf2 + " cuenta(s) sin formato PBKDF2.");
                System.exit(5);
            }

            System.out.println("=== Verificacion completada sin errores ===");
        } catch (SQLException e) {
            System.err.println("[ERROR] Fallo durante la validacion SQL: " + e.getMessage());
            System.exit(6);
        }
    }

    private static String consultarTextoSimple(Connection cn, String sql) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "(desconocida)";
        }
    }

    private static int contarRegistros(Connection cn, String tabla) throws SQLException {
        // Lista blanca controlada por TABLAS_ESPERADAS
        String sql = "SELECT COUNT(*) FROM " + tabla;
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static int contarInconsistenciasStock(Connection cn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM libro l "
                + "LEFT JOIN ("
                + "    SELECT libro_id, COALESCE(SUM(cantidad), 0) AS prestados "
                + "    FROM prestamo_detalle "
                + "    WHERE estado_detalle = 'PRESTADO' "
                + "    GROUP BY libro_id"
                + ") pd ON l.id_libro = pd.libro_id "
                + "WHERE (l.stock_total - l.stock_disponible) <> COALESCE(pd.prestados, 0)";
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    private static int contarUsuariosSinPbkdf2(Connection cn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuario WHERE password_hash NOT LIKE 'pbkdf2_sha256$%'";
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }
}
