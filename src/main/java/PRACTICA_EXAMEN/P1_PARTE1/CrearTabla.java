package PRACTICA_EXAMEN.P1_PARTE1;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CrearTabla {
    static void main() {
        String sql = """
                CREATE TABLE IF NOT EXISTS ArtFab (
                nombre_articulo VARCHAR(30) PRIMARY KEY,
                nombre_fabricante VARCHAR(30),
                precio DOUBLE,
                iva DOUBLE
                )
                """;

        //sentencia para consultar (executeQuery();)
        String sql2 = """
                """;


        //esta sección es para poder crear la tabla por medio de java
        try (Connection con = ConexionBD.getConexion(); Statement stmt = con.createStatement()) {
            //en esta parte se ejecuta la sentencia sql que escribimos al inicio
            int resultado = stmt.executeUpdate(sql); //SE LE PASA POR PARAMETRO LA SENTENCIA

            System.out.println("tabla creada correctamente");
            System.out.println("resultado: "+resultado);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }
}
