package PRACTICA_EXAMEN.P1_PARTE1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String SERVIRDOR = "localhost";
    private static final String PUERTO = "3306";
    private static final String BASE_DATOS = "tienda";
    private static final String URL = "jdbc:mysql://" + SERVIRDOR + "." + PUERTO + "/" + BASE_DATOS ;

    private static final String usuario = "root";
    private static final String contrasena = "root";

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, usuario, contrasena);
    }

}
