import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    // Conexión a la base de datos
    private static final String URL = "jdbc:mysql://localhost:3306/biblioteca_jdbc";
    private static final String USER = "root";
    private static final String PASS = "root";

     // DriverManager abre la conexión usando URL, usuario y contraseña.
     public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
