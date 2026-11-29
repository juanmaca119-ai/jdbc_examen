import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatriculaDAO {

    private Connection conn;

    public MatriculaDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Matricula v) throws SQLException {

        String sql = "INSERT INTO matricula(codigo_curso,fecha) VALUES (?,CURRENT_DATE)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, v.getCodigoCurso());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }
    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Matricula> listarMatriculas() throws SQLException {
        List<Matricula> lista = new ArrayList<>();

        String sql = "SELECT id,fecha,codigo_curso FROM matricula";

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
                lista.add(new Matricula(
                        rs.getInt("id"),
                        rs.getString("fecha"),
                        rs.getInt("codigo_curso")
                ));
            }
        }
        return lista;
    }
}
