package cl.duoc.personaltrainer.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = configurar("PERSONALTRAINER_DB_URL",
            "jdbc:mysql://localhost:3306/personaltrainer_db_final?useSSL=false&serverTimezone=UTC" +
            "&allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=10000");
    private static final String USER = configurar("PERSONALTRAINER_DB_USER", "root");
    private static final String PASSWORD = configurar("PERSONALTRAINER_DB_PASSWORD", "");

    private ConexionBD() {
    }

    // Permite usar XAMPP local o una base de pruebas sin editar ni subir credenciales.
    private static String configurar(String variable, String valorPorDefecto) {
        String valor = System.getenv(variable);
        return valor == null ? valorPorDefecto : valor;
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexion BD: " + e.getMessage());
            }
        }
    }
}
