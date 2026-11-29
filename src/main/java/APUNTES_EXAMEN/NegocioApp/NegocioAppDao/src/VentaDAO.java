package APUNTES_EXAMEN.NegocioApp.NegocioAppDao.src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    private Connection conn;

    public VentaDAO(Connection conn) {
        this.conn = conn;
    }

    public int insertar(Venta v) throws SQLException {

        String sql = "INSERT INTO venta(codigo_producto,fecha) VALUES (?,CURRENT_DATE)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, v.getCodigoProducto());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }
    public List<Venta> listarVentas() throws SQLException {
        List<Venta> lista = new ArrayList<>();

        String sql = "SELECT id,fecha,codigo_producto FROM venta";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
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
               while (rs.next()) {
                lista.add(new Venta(
                        rs.getInt("id"),
                        rs.getString("fecha"),
                        rs.getInt("codigo_producto")
                ));
            }
        }
        return lista;
    }
}
