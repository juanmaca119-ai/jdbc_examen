import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReparacionDAO {

    private Connection conn;

    public ReparacionDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Reparacion v) throws SQLException {

        String sql = "INSERT INTO reparacion(codigo_servicio,fecha) VALUES (?,CURRENT_DATE)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, v.getCodigoServicio());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }
    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Reparacion> listarReparacions() throws SQLException {
        List<Reparacion> lista = new ArrayList<>();

        String sql = "SELECT id,fecha,codigo_servicio FROM reparacion";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            // Metadatos de las columnas devueltas por esta consulta.
             ResultSetMetaData rsmd = rs.getMetaData();
            int num = rsmd.getColumnCount();

            System.out.println("Información de columnas");
            for (int i = 1; i <= num; i++) {
                System.out.println(
                        "Columna " + i +
                                " | Nombre: " + rsmd.getColumnName(i) +
                                " | Tipo: " + rsmd.getColumnTypeName(i)
                );
            }
               // Convertimos cada fila en un objeto y lo añadimos a la lista.
            while (rs.next()) {
                lista.add(new Reparacion(
                        rs.getInt("id"),
                        rs.getString("fecha"),
                        rs.getInt("codigo_servicio")
                ));
            }
        }
        return lista;
    }
}
