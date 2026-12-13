package repositorio;

import excepciones.ErrorPersistenciaException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Administra la conexión JDBC con la base de datos MySQL cooperativa_agraria.
 * Los datos de acceso se leen del archivo db.properties (carpeta del proyecto);
 * si el archivo no existe se usan valores por defecto para un MySQL local.
 * La aplicación es de un solo usuario, por lo que se comparte una única conexión.
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIG = "db.properties";
    private static final String URL_POR_DEFECTO = "jdbc:mysql://localhost:3306/cooperativa_agraria"
            + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Lima";
    private static final String[] TABLAS = {"productor", "despacho", "lote"};

    private static Connection conexion;

    private ConexionBD() {
    }

    /**
     * Devuelve la conexión activa; la abre la primera vez.
     *
     * @return conexión JDBC abierta
     * @throws ErrorPersistenciaException si no se puede conectar con MySQL
     */
    public static synchronized Connection obtener() throws ErrorPersistenciaException {
        try {
            if (conexion == null || conexion.isClosed()) {
                Properties config = cargarConfiguracion();
                conexion = DriverManager.getConnection(
                        config.getProperty("db.url", URL_POR_DEFECTO),
                        config.getProperty("db.usuario", "root"),
                        config.getProperty("db.clave", ""));
            }
            return conexion;
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo conectar con MySQL (" + e.getMessage()
                    + "). Verifique que MySQL esté iniciado, que el conector mysql-connector-j esté agregado"
                    + " al proyecto y que los datos de db.properties sean correctos.", e);
        }
    }

    /**
     * Comprueba que existan las tres tablas del modelo (productor, despacho y lote).
     *
     * @throws ErrorPersistenciaException si no hay conexión o falta alguna tabla
     */
    public static void verificarEsquema() throws ErrorPersistenciaException {
        Connection c = obtener();
        try (Statement st = c.createStatement()) {
            for (String tabla : TABLAS) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
                    rs.next();
                }
            }
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("La base de datos no tiene las tablas esperadas ("
                    + e.getMessage() + "). Ejecute database/script_cooperativa.sql en MySQL.", e);
        }
    }

    /** Cierra la conexión si está abierta. */
    public static synchronized void cerrar() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // Al salir del programa no hay nada más que hacer con este error.
            }
            conexion = null;
        }
    }

    private static Properties cargarConfiguracion() {
        Properties config = new Properties();
        Path archivo = Path.of(ARCHIVO_CONFIG);
        if (Files.isRegularFile(archivo)) {
            try (InputStream in = Files.newInputStream(archivo)) {
                config.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            } catch (IOException e) {
                // Si no se puede leer el archivo, se usan los valores por defecto.
            }
        }
        return config;
    }
}
