package APUNTES_EXAMEN.NegocioApp.src;

import java.sql.*;
import java.util.Scanner;

public class NegocioApp {

    public static void main(String[] args) {

        Connection conn = null;

        try {
            conn = ConexionDB.getConexion();

            if (conn == null) {
                System.out.println("No se ha podido establecer la conexión.");
                return;
            }

            // Metadatos obligatorios al inicio
            mostrarMetadatos(conn);

            Scanner sc = new Scanner(System.in);
            int opcion;

            do {
                System.out.println("""
                        1. Alta producto
                        2. Baja producto
                        3. Actualizar precio
                        4. Registrar venta
                        5. Listar productos
                        6. Listar ventas
                        0. Salir
                """);

                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        altaProducto(conn, sc);
                        break;
                    case 2:
                        bajaProducto(conn, sc);
                        break;
                    case 3:
                        actualizarPrecio(conn, sc);
                        break;
                    case 4:
                        registrarVenta(conn, sc);
                        break;
                    case 5:
                        listarProductos(conn);
                        break;
                    case 6:
                        listarVentas(conn);
                        break;
                    case 0:
                        System.out.println("Fin");
                        break;
                    default:
                        System.out.println("Opción no válida");
                }

            } while (opcion != 0);
          } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                    System.out.println("Conexión cerrada.");
                } catch (SQLException e) {
                    System.out.println("Error al cerrar la conexión: " + e.getMessage());
                }
            }
        }

    }

    public static void mostrarMetadatos(Connection conn) throws SQLException {
        //Obtener metadatos
        DatabaseMetaData dbmd = conn.getMetaData();
        System.out.println("Driver: "+dbmd.getDriverName()+"\nVersion: "+dbmd.getDriverVersion());

        // Tablas
        ResultSet rsTablas = dbmd.getTables("negocioA", null, "%", new String[]{"TABLE"});
        String tabla = null;

        System.out.println("\nTABLAS");
        while (rsTablas.next()) {
            String nombre = rsTablas.getString("TABLE_NAME");
            System.out.println(nombre);

            if (tabla == null) {
                tabla = nombre; // nos quedamos con la primera
            }
        }
        rsTablas.close();
        // Columnas
        if (tabla != null) {
            System.out.println("\nColumnas tabla :" + tabla );

            ResultSet rsColumnas = dbmd.getColumns("negocioA", null, tabla, "%");
            while (rsColumnas.next()) {
                System.out.println(
                        rsColumnas.getString("COLUMN_NAME") + " - " +
                                rsColumnas.getString("TYPE_NAME")
                );
            }
            rsColumnas.close();
        }
    }

    public static void altaProducto(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Precio: ");
        double precio = Double.parseDouble(sc.nextLine());

        System.out.print("Código de distribuidor: ");
        int codigoDist = Integer.parseInt(sc.nextLine());

        // insertar Sin DAO
        String sql = "INSERT INTO producto(nombre,precio,codigo_distribuidor) VALUES (?, ?, ?)";
        try(PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, nombre);
            pstmt.setDouble(2, precio);
            pstmt.setInt(3, codigoDist);
            int filas = pstmt. executeUpdate();
            System.out.println(filas+" filas insertadas");
        }
    }

    public static void bajaProducto(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Codigo de producto a eliminar: ");
        int codigoProducto = Integer.parseInt(sc.nextLine());

        //Sin DAO
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try(PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, codigoProducto);
            int filas= pstmt.executeUpdate();
            System.out.println(filas+" filas eliminadas");
        }
    }

    public static void actualizarPrecio(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Codigo de producto a actualizar precio: ");
        int codigoProducto = Integer.parseInt(sc.nextLine());

        System.out.print("Nuevo precio: ");
        double precioNuevo = Double.parseDouble(sc.nextLine());

        //Sin DAO
        String sql = "UPDATE producto SET precio=? WHERE codigo = ?";
        try(PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setDouble(1, precioNuevo);
            pstmt.setInt(2, codigoProducto);
            int filas= pstmt.executeUpdate();
            System.out.println(filas+" filas actualizadas");
        }
    }

    public static void registrarVenta(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Código de producto: ");
        int codigoProducto = Integer.parseInt(sc.nextLine());

        //Sin DAO
        String sql = "INSERT INTO venta(fecha, codigo_producto) VALUES (current_date,?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, codigoProducto);
            int filas= pstmt.executeUpdate();
            System.out.println(filas+" filas insertadas");
        }
    }

    public static void listarProductos(Connection conn) throws SQLException {

        // Sin DAO
        String sql = "SELECT codigo, nombre, precio, codigo_distribuidor FROM producto";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()) {

            //Información de las columnas
            ResultSetMetaData rsmd = rs.getMetaData();
            int numColumnas = rsmd.getColumnCount();

            System.out.println("Información columnas");
            for (int i = 1; i <= numColumnas; i++) {
                System.out.println(
                        "Columna " + i +
                                " | Nombre: " + rsmd.getColumnName(i) +
                                " | Tipo: " + rsmd.getColumnTypeName(i)
                );
            }

            while (rs.next()) {
                System.out.printf("%-5d %-20s %-10.2f %-5d%n",
                        rs.getInt("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getInt("codigo_distribuidor"));
            }
        }
    }

    public static void listarVentas(Connection conn) throws SQLException {
        //Sin DAO
        String sql = "SELECT id, fecha, codigo_producto FROM venta";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            //Información de las columnas
            ResultSetMetaData rsmd = rs.getMetaData();
            int numColumnas = rsmd.getColumnCount();

            System.out.println("Información columnas");
            for (int i = 1; i <= numColumnas; i++) {
                System.out.println(
                        "Columna " + i +
                                " | Nombre: " + rsmd.getColumnName(i) +
                                " | Tipo: " + rsmd.getColumnTypeName(i)
                );
            }
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-5d%n",
                        rs.getInt("id"),
                        rs.getString("fecha"),
                        rs.getInt("codigo_producto"));
            }
        }
    }
}
