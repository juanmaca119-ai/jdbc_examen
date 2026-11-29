import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlquilerDAO {

    private Connection conn;

    public AlquilerDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Alquiler v) throws SQLException {

        String sql = "INSERT INTO alquiler(codigo_pelicula,fecha) VALUES (?,CURRENT_DATE)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, v.getCodigoPelicula());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }
    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Alquiler> listarAlquilers() throws SQLException {
        List<Alquiler> lista = new ArrayList<>();

        String sql = "SELECT id,fecha,codigo_pelicula FROM alquiler";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            // Metadatos de las columnas devueltas por esta consulta.
             ResultSetMetaData rsmd = rs.getMetaData();
            int num = rsmd.getColumnCount();

            System.out.println("Información de columnas");
            for (int i = 1; i <= num; i++) {
                System.out.println(
                        "Columna " + i +
                                " | Titulo: " + rsmd.getColumnName(i) +
                                " | Tipo: " + rsmd.getColumnTypeName(i)
                );
            }
               // Convertimos cada fila en un objeto y lo añadimos a la lista.
            while (rs.next()) {
                lista.add(new Alquiler(
                        rs.getInt("id"),
                        rs.getString("fecha"),
                        rs.getInt("codigo_pelicula")
                ));
            }
        }
        return lista;
    }
}
