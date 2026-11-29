import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TratamientoDAO {

    private Connection conn;

    public TratamientoDAO(Connection conn) {
        this.conn = conn;
    }

    // INSERT: los signos ? se rellenan por posición, empezando en 1.
    public int insertar(Tratamiento p) throws SQLException {

        String sql = "INSERT INTO tratamiento(nombre,tarifa,codigo_especialista) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setDouble(2, p.getTarifa());
            pstmt.setInt(3, p.getCodigoEspecialista());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }

    // DELETE: WHERE limita el borrado al código indicado.
    public int eliminar(int codigo) throws SQLException {
        String sql = "DELETE FROM tratamiento WHERE codigo = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            return pstmt.executeUpdate();
        }
    }
    // UPDATE: primero se asigna el importe y después el código del WHERE.
    public int actualizar(int codigo, double tarifaNuevo) throws SQLException {
        String sql = "UPDATE tratamiento SET tarifa=? WHERE codigo = ?";
        try( PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setDouble(1, tarifaNuevo);
            pstmt.setInt(2, codigo);
            return pstmt.executeUpdate();
        }
    }

    // SELECT: executeQuery devuelve ResultSet; next() avanza fila a fila.
    public List<Tratamiento> listarTratamientos() throws SQLException {
        List<Tratamiento> lista = new ArrayList<>();

        String sql = "SELECT codigo,nombre,tarifa,codigo_especialista FROM tratamiento";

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
                lista.add(new Tratamiento(
                        rs.getInt("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("tarifa"),
                        rs.getInt("codigo_especialista")
                ));
            }
        }
        return lista;
    }


    // Consulta adicional: Filtrar por tarifa mínima. Usamos PreparedStatement y una lista de objetos.
    public List<Tratamiento> filtrarTarifa(double minimo) throws SQLException {
        List<Tratamiento> lista = new ArrayList<>();
        String sql = "SELECT codigo,nombre,tarifa,codigo_especialista FROM tratamiento WHERE tarifa >= ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, minimo);
            // Ejecutamos después de asignar los parámetros.
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Tratamiento(rs.getInt("codigo"), rs.getString("nombre"),
                            rs.getDouble("tarifa"), rs.getInt("codigo_especialista")));
                }
            }
        }
        return lista;
    }
}
