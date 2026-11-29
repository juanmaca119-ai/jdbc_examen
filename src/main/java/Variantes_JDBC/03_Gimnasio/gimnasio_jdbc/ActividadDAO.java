import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActividadDAO {

    private Connection conn;

    public ActividadDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Actividad p) throws SQLException {

        String sql = "INSERT INTO actividad(nombre,cuota,codigo_monitor) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setDouble(2, p.getCuota());
            pstmt.setInt(3, p.getCodigoMonitor());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }

    // DELETE: WHERE limita el borrado al código indicado.
    public int eliminar(int codigo) throws SQLException {
        String sql = "DELETE FROM actividad WHERE codigo = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            return pstmt.executeUpdate();
        }
    }
    // UPDATE: primero se asigna el importe y después el código del WHERE.
    public int actualizar(int codigo, double cuotaNuevo) throws SQLException {
        String sql = "UPDATE actividad SET cuota=? WHERE codigo = ?";
        try( PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setDouble(1, cuotaNuevo);
            pstmt.setInt(2, codigo);
            return pstmt.executeUpdate();
        }
    }

    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Actividad> listarActividads() throws SQLException {
        List<Actividad> lista = new ArrayList<>();

        String sql = "SELECT codigo,nombre,cuota,codigo_monitor FROM actividad";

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
                lista.add(new Actividad(
                        rs.getInt("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("cuota"),
                        rs.getInt("codigo_monitor")
                ));
            }
        }
        return lista;
    }


    // Consulta adicional: Buscar por nombre. Usamos PreparedStatement y una lista de objetos.
    public List<Actividad> buscarNombre(String texto) throws SQLException {
        List<Actividad> lista = new ArrayList<>();
        String sql = "SELECT codigo,nombre,cuota,codigo_monitor FROM actividad WHERE nombre LIKE ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + texto + "%");
            // Ejecutamos después de asignar los parámetros.
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Actividad(rs.getInt("codigo"), rs.getString("nombre"),
                            rs.getDouble("cuota"), rs.getInt("codigo_monitor")));
                }
            }
        }
        return lista;
    }
}
