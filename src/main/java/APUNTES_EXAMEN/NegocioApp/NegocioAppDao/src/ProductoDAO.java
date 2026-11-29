package APUNTES_EXAMEN.NegocioApp.NegocioAppDao.src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    private Connection conn;

    public ProductoDAO(Connection conn) {
        this.conn = conn;
    }

    public int insertar(Producto p) throws SQLException {

        String sql = "INSERT INTO producto(nombre,precio,codigo_distribuidor) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setDouble(2, p.getPrecio());
            pstmt.setInt(3, p.getCodigoDistribuidor());
            return pstmt.executeUpdate();   // número de filas afectadas
        }
    }

    public int eliminar(int codigo) throws SQLException {
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigo);
            return pstmt.executeUpdate();
        }
    }
    public int actualizar(int codigo, double precioNuevo) throws SQLException {
        String sql = "UPDATE producto SET precio=? WHERE codigo = ?";
        try( PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setDouble(1, precioNuevo);
            pstmt.setInt(2, codigo);
            return pstmt.executeUpdate();
        }
    }

    public List<Producto> listarProductos() throws SQLException {
        List<Producto> lista = new ArrayList<>();

        String sql = "SELECT codigo,nombre,precio,codigo_distribuidor FROM producto";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery();) {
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
                lista.add(new Producto(
                        rs.getInt("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getInt("codigo_distribuidor")
                ));
            }
        }
        return lista;
    }


}
