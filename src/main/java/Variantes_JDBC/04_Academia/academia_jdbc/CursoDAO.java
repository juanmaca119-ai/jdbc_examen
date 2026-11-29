import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CursoDAO {

    private Connection conn;

    public CursoDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Curso p) throws SQLException {

        String sql = "INSERT INTO curso(nombre,precio,codigo_profesor) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setDouble(2, p.getPrecio());
            pstmt.setInt(3, p.getCodigoProfesor());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }

    // DELETE: WHERE limita el borrado al código indicado.
    public int eliminar(int codigo) throws SQLException {
        String sql = "DELETE FROM curso WHERE codigo = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            return pstmt.executeUpdate();
        }
    }
    // UPDATE: primero se asigna el importe y después el código del WHERE.
    public int actualizar(int codigo, double precioNuevo) throws SQLException {
        String sql = "UPDATE curso SET precio=? WHERE codigo = ?";
        try( PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setDouble(1, precioNuevo);
            pstmt.setInt(2, codigo);
            return pstmt.executeUpdate();
        }
    }

    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Curso> listarCursos() throws SQLException {
        List<Curso> lista = new ArrayList<>();

        String sql = "SELECT codigo,nombre,precio,codigo_profesor FROM curso";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery();) {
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
                lista.add(new Curso(
                        rs.getInt("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getInt("codigo_profesor")
                ));
            }
        }
        return lista;
    }


    // Consulta adicional: Filtrar por profesor. Usamos PreparedStatement y una lista de objetos.
    public List<Curso> filtrarProfesor(int codigo) throws SQLException {
        List<Curso> lista = new ArrayList<>();
        String sql = "SELECT codigo,nombre,precio,codigo_profesor FROM curso WHERE codigo_profesor = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            // Ejecutamos después de asignar los parámetros.
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Curso(rs.getInt("codigo"), rs.getString("nombre"),
                            rs.getDouble("precio"), rs.getInt("codigo_profesor")));
                }
            }
        }
        return lista;
    }
}
