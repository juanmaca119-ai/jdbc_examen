import java.sql.*;
import java.util.Scanner;

public class BibliotecaApp {

    // Abre una conexión, muestra metadatos y repite el menú hasta elegir 0.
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
                        1. Alta libro
                        2. Baja libro
                        3. Actualizar precio
                        4. Registrar prestamo
                        5. Listar libros
                        6. Listar prestamos
                        7. Buscar por código
                        0. Salir
                """);

                // Leemos una línea completa y la convertimos a entero.
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        altaLibro(conn, sc);
                        break;
                    case 2:
                        bajaLibro(conn, sc);
                        break;
                    case 3:
                        actualizarPrecio(conn, sc);
                        break;
                    case 4:
                        registrarPrestamo(conn, sc);
                        break;
                    case 5:
                        listarLibros(conn);
                        break;
                    case 6:
                        listarPrestamos(conn);
                        break;
                    case 7:
                        consultaAdicional(conn, sc);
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

    // DatabaseMetaData describe el driver y la estructura de la base de datos.
    public static void mostrarMetadatos(Connection conn) throws SQLException {
        //Obtener metadatos
        DatabaseMetaData dbmd = conn.getMetaData();
        System.out.println("Driver: "+dbmd.getDriverName()+"\nVersion: "+dbmd.getDriverVersion());

        // Tablas
        ResultSet rsTablas = dbmd.getTables("biblioteca_jdbc", null, "%", new String[]{"TABLE"});
        String tabla = null;

        System.out.println("\nTABLAS");
        while (rsTablas.next()) {
            String titulo = rsTablas.getString("TABLE_NAME");
            System.out.println(titulo);

            if (tabla == null) {
                tabla = titulo; // nos quedamos con la primera
            }
        }
        rsTablas.close();
        // Columnas
        if (tabla != null) {
            System.out.println("\nColumnas tabla :" + tabla );

            ResultSet rsColumnas = dbmd.getColumns("biblioteca_jdbc", null, tabla, "%");
            while (rsColumnas.next()) {
                System.out.println(
                        rsColumnas.getString("COLUMN_NAME") + " - " +
                                rsColumnas.getString("TYPE_NAME")
                );
            }
            rsColumnas.close();
        }
    }

    // Pedimos datos, construimos el objeto y llamamos al DAO para insertar.
    public static void altaLibro(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Titulo: ");
        String titulo = sc.nextLine();

        System.out.print("Precio: ");
        double precio = Double.parseDouble(sc.nextLine());

        System.out.print("Código de editorial: ");
        int codigoEditorial = Integer.parseInt(sc.nextLine());
        //insertar con DAO
        LibroDAO dao = new LibroDAO(conn);
        int filas=dao.insertar(new Libro(titulo, precio, codigoEditorial));
        System.out.println(filas+" filas insertadas");
    }

    // Pedimos el código y ejecutamos el DELETE mediante el DAO.
    public static void bajaLibro(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Codigo de libro a eliminar: ");
        int codigoLibro = Integer.parseInt(sc.nextLine());

        //Con DAO
        LibroDAO dao = new LibroDAO(conn);
        int filas =dao.eliminar(codigoLibro);
        System.out.println(filas+" libro eliminado.");
    }

    // Pedimos el código y el nuevo importe; el DAO ejecuta UPDATE.
    public static void actualizarPrecio(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Codigo de libro a actualizar precio: ");
        int codigoLibro = Integer.parseInt(sc.nextLine());

        System.out.print("Nuevo precio: ");
        double precioNuevo = Double.parseDouble(sc.nextLine());

        //Con DAO
        LibroDAO dao = new LibroDAO(conn);
        int filas =dao.actualizar(codigoLibro,precioNuevo);
        System.out.println(filas+" libro actualizado.");
    }

    // Pedimos el código relacionado; el DAO registra la fecha actual.
    public static void registrarPrestamo(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Código de libro: ");
        int codigoLibro = Integer.parseInt(sc.nextLine());

        //Con DAO
        PrestamoDAO dao = new PrestamoDAO(conn);
        int filas =dao.insertar(new Prestamo(codigoLibro));
        System.out.println(filas+" prestamo insertada");

    }

    // El DAO devuelve una lista de objetos y forEach imprime cada uno.
    public static void listarLibros(Connection conn) throws SQLException {
        // Con DAO
        LibroDAO dao = new LibroDAO(conn);
        System.out.println("Libros");
        dao.listarLibros().forEach(System.out::println);
    }

    // Recuperamos las operaciones registradas y mostramos sus objetos.
    public static void listarPrestamos(Connection conn) throws SQLException {
        // Con DAO
        PrestamoDAO dao = new PrestamoDAO(conn);
        System.out.println("Prestamos");
        dao.listarPrestamos().forEach(System.out::println);
    }
    // Recoge los datos del filtro y muestra la lista devuelta por el DAO.
    public static void consultaAdicional(Connection conn, Scanner sc) throws SQLException {
        System.out.println("Buscar por código");
        int codigo = Integer.parseInt(sc.nextLine());
        LibroDAO dao = new LibroDAO(conn);
        dao.buscarPorCodigo(codigo).forEach(System.out::println);
    }
}
