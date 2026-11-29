import java.sql.*;
import java.util.Scanner;

public class VentaConStock {
    // Abre la conexión y pide los datos de la venta.
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/transacciones_jdbc", "root", "root");
             Scanner sc = new Scanner(System.in)) {
            System.out.print("Código: ");
            int codigo = Integer.parseInt(sc.nextLine());
            System.out.print("Cantidad: ");
            int cantidad = Integer.parseInt(sc.nextLine());
            registrarVenta(conn, codigo, cantidad);
        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        }
    }
    // Las dos operaciones deben realizarse juntas o ninguna debe guardarse.
    public static void registrarVenta(Connection conn, int codigo, int cantidad) throws SQLException {
        if (cantidad <= 0) { System.out.println("Cantidad no válida"); return; }
        conn.setAutoCommit(false); // Desactiva la confirmación automática.
        try {
            String sql = "UPDATE producto SET stock = stock - ? WHERE codigo = ? AND stock >= ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, cantidad);
                pstmt.setInt(2, codigo);
                pstmt.setInt(3, cantidad);
                if (pstmt.executeUpdate() == 0) throw new SQLException("Producto inexistente o stock insuficiente");
            }
            // Solo registramos la venta si el stock se ha actualizado.
            try (PreparedStatement pstmt = conn.prepareStatement("INSERT INTO venta(codigo_producto,cantidad) VALUES (?,?)")) {
                pstmt.setInt(1, codigo);
                pstmt.setInt(2, cantidad);
                pstmt.executeUpdate();
            }
            conn.commit(); // Confirma las dos operaciones.
            System.out.println("Venta registrada");
        } catch (SQLException e) {
            conn.rollback(); // Deshace los cambios no confirmados.
            System.out.println("Venta cancelada: " + e.getMessage());
        } finally {
            conn.setAutoCommit(true); // Recuperamos el funcionamiento habitual.
        }
    }
}
