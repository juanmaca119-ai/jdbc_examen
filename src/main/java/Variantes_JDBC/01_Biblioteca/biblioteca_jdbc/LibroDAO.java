import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    private Connection conn;

    public LibroDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Libro p) throws SQLException {

        String sql = "INSERT INTO libro(titulo,precio,codigo_editorial) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getTitulo());
            pstmt.setDouble(2, p.getPrecio());
            pstmt.setInt(3, p.getCodigoEditorial());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }

    // DELETE: WHERE limita el borrado al código indicado.
    public int eliminar(int codigo) throws SQLException {
        String sql = "DELETE FROM libro WHERE codigo = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            return pstmt.executeUpdate();
        }
    }
    // UPDATE: primero se asigna el importe y después el código del WHERE.
    public int actualizar(int codigo, double precioNuevo) throws SQLException {
        String sql = "UPDATE libro SET precio=? WHERE codigo = ?";
        try( PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setDouble(1, precioNuevo);
            pstmt.setInt(2, codigo);
            return pstmt.executeUpdate();
        }
    }

    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Libro> listarLibros() throws SQLException {
        List<Libro> lista = new ArrayList<>();

        String sql = "SELECT codigo,titulo,precio,codigo_editorial FROM libro";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery();) {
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
                lista.add(new Libro(
                        rs.getInt("codigo"),
                        rs.getString("titulo"),
                        rs.getDouble("precio"),
                        rs.getInt("codigo_editorial")
                ));
            }
        }
        return lista;
    }


    // Consulta adicional: Buscar por código. Usamos PreparedStatement y una lista de objetos.
    public List<Libro> buscarPorCodigo(int codigo) throws SQLException {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT codigo,titulo,precio,codigo_editorial FROM libro WHERE codigo = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            // Ejecutamos después de asignar los parámetros.
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Libro(rs.getInt("codigo"), rs.getString("titulo"),
                            rs.getDouble("precio"), rs.getInt("codigo_editorial")));
                }
            }
        }
        return lista;
    }
}
