import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    private Connection conn;

    public PrestamoDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Prestamo v) throws SQLException {

        String sql = "INSERT INTO prestamo(codigo_libro,fecha) VALUES (?,CURRENT_DATE)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, v.getCodigoLibro());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }
    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Prestamo> listarPrestamos() throws SQLException {
        List<Prestamo> lista = new ArrayList<>();

        String sql = "SELECT id,fecha,codigo_libro FROM prestamo";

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
                lista.add(new Prestamo(
                        rs.getInt("id"),
                        rs.getString("fecha"),
                        rs.getInt("codigo_libro")
                ));
            }
        }
        return lista;
    }
}
