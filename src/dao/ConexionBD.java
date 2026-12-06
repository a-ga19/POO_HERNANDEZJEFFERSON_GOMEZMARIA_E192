package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexion a MySQL mediante JDBC.
 * Si tu usuario, contrasena o puerto son distintos, cambialos aqui.
 */
public class ConexionBD {

    // ====== CONFIGURACION (cambiar si hace falta) ======
    private static final String HOST = "localhost";
    private static final String PUERTO = "3306";
    private static final String BASE_DE_DATOS = "fundacion";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";
    // ===================================================

    private static final String URL_POR_DEFECTO = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DE_DATOS
            + "?sslMode=DISABLED&allowPublicKeyRetrieval=true&connectTimeout=10000";

    private ConexionBD() {
    }

    public static Connection obtener() throws SQLException {
        // Las propiedades db.url, db.user y db.password solo se usan para pruebas;
        // si no se definen, se usa la configuracion de arriba.
        String url = System.getProperty("db.url", URL_POR_DEFECTO);
        String usuario = System.getProperty("db.user", USUARIO);
        String clave = System.getProperty("db.password", CLAVE);
        return DriverManager.getConnection(url, usuario, clave);
    }
}
