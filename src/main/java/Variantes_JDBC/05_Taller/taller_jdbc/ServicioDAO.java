import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO {

    private Connection conn;

    public ServicioDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Servicio p) throws SQLException {

        String sql = "INSERT INTO servicio(nombre,coste,codigo_mecanico) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setDouble(2, p.getCoste());
            pstmt.setInt(3, p.getCodigoMecanico());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }

    // DELETE: WHERE limita el borrado al código indicado.
    public int eliminar(int codigo) throws SQLException {
        String sql = "DELETE FROM servicio WHERE codigo = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            return pstmt.executeUpdate();
        }
    }
    // UPDATE: primero se asigna el importe y después el código del WHERE.
    public int actualizar(int codigo, double costeNuevo) throws SQLException {
        String sql = "UPDATE servicio SET coste=? WHERE codigo = ?";
        try( PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setDouble(1, costeNuevo);
            pstmt.setInt(2, codigo);
            return pstmt.executeUpdate();
        }
    }

    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Servicio> listarServicios() throws SQLException {
        List<Servicio> lista = new ArrayList<>();

        String sql = "SELECT codigo,nombre,coste,codigo_mecanico FROM servicio";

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
                lista.add(new Servicio(
                        rs.getInt("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("coste"),
                        rs.getInt("codigo_mecanico")
                ));
            }
        }
        return lista;
    }


    // Consulta adicional: Listar por coste descendente. Usamos PreparedStatement y una lista de objetos.
    public List<Servicio> ordenarCoste() throws SQLException {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT codigo,nombre,coste,codigo_mecanico FROM servicio ORDER BY coste DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Ejecutamos después de asignar los parámetros.
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Servicio(rs.getInt("codigo"), rs.getString("nombre"),
                            rs.getDouble("coste"), rs.getInt("codigo_mecanico")));
                }
            }
        }
        return lista;
    }
}
