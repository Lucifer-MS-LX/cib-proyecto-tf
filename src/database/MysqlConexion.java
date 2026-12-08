package database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestor de conexion JDBC pura hacia MySQL 8 para BiblioSystem.
 * Lee la configuracion desde el recurso "db.properties" ubicado en el classpath
 * (WEB-INF/classes/db.properties), evitando credenciales hardcodeadas en codigo fuente.
 */
public final class MysqlConexion {

    private static final String CONFIG_RESOURCE = "db.properties";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/bd_bibliosystem?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima&characterEncoding=UTF-8";

    private MysqlConexion() {
    }

    /**
     * Abre y retorna una nueva conexion JDBC a MySQL 8 o null si ocurre un fallo controlado.
     */
    public static Connection getConexion() {
        Properties props = cargarPropiedades();
        if (props == null) {
            return null;
        }

        String url = props.getProperty("db.url", DEFAULT_URL).trim();
        String user = props.getProperty("db.user", "").trim();
        String password = props.getProperty("db.password", "");

        if (url.isEmpty() || user.isEmpty()) {
            System.err.println("[MysqlConexion] db.properties debe definir db.url y db.user.");
            return null;
        }

        try {
            Class.forName(DRIVER_CLASS);
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            System.err.println("[MysqlConexion] Driver JDBC de MySQL no encontrado en WEB-INF/lib: " + e.getMessage());
            return null;
        } catch (SQLException e) {
            System.err.println("[MysqlConexion] Error al conectar con MySQL (" + e.getSQLState() + " / "
                    + e.getErrorCode() + "): " + e.getMessage());
            return null;
        }
    }

    /**
     * Indica si el archivo db.properties se encuentra disponible en el classpath.
     */
    public static boolean existeConfiguracion() {
        try (InputStream is = MysqlConexion.class.getClassLoader().getResourceAsStream(CONFIG_RESOURCE)) {
            return is != null;
        } catch (IOException e) {
            return false;
        }
    }

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream is = MysqlConexion.class.getClassLoader().getResourceAsStream(CONFIG_RESOURCE)) {
            if (is == null) {
                System.err.println("[MysqlConexion] No se encontro '" + CONFIG_RESOURCE
                        + "' en el classpath (WEB-INF/classes/db.properties). "
                        + "Copie src/db.properties.example y configure sus credenciales locales.");
                return null;
            }
            props.load(is);
            return props;
        } catch (IOException e) {
            System.err.println("[MysqlConexion] Error al leer '" + CONFIG_RESOURCE + "': " + e.getMessage());
            return null;
        }
    }
}
