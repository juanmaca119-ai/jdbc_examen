import java.sql.*;
import java.util.Scanner;

public class VideoclubApp {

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
                        1. Alta pelicula
                        2. Baja pelicula
                        3. Actualizar precio
                        4. Registrar alquiler
                        5. Listar peliculas
                        6. Listar alquilers
                        7. Filtrar por precio máximo
                        0. Salir
                """);

                // Leemos una línea completa y la convertimos a entero.
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        altaPelicula(conn, sc);
                        break;
                    case 2:
                        bajaPelicula(conn, sc);
                        break;
                    case 3:
                        actualizarPrecio(conn, sc);
                        break;
                    case 4:
                        registrarAlquiler(conn, sc);
                        break;
                    case 5:
                        listarPeliculas(conn);
                        break;
                    case 6:
                        listarAlquilers(conn);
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
        ResultSet rsTablas = dbmd.getTables("videoclub_jdbc", null, "%", new String[]{"TABLE"});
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

            ResultSet rsColumnas = dbmd.getColumns("videoclub_jdbc", null, tabla, "%");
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
    public static void altaPelicula(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Titulo: ");
        String titulo = sc.nextLine();

        System.out.print("Precio: ");
        double precio = Double.parseDouble(sc.nextLine());

        System.out.print("Código de estudio: ");
        int codigoEstudio = Integer.parseInt(sc.nextLine());
        //insertar con DAO
        PeliculaDAO dao = new PeliculaDAO(conn);
        int filas=dao.insertar(new Pelicula(titulo, precio, codigoEstudio));
        System.out.println(filas+" filas insertadas");
    }

    // Pedimos el código y ejecutamos el DELETE mediante el DAO.
    public static void bajaPelicula(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Codigo de pelicula a eliminar: ");
        int codigoPelicula = Integer.parseInt(sc.nextLine());

        //Con DAO
        PeliculaDAO dao = new PeliculaDAO(conn);
        int filas =dao.eliminar(codigoPelicula);
        System.out.println(filas+" pelicula eliminado.");
    }

    // Pedimos el código y el nuevo importe; el DAO ejecuta UPDATE.
    public static void actualizarPrecio(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Codigo de pelicula a actualizar precio: ");
        int codigoPelicula = Integer.parseInt(sc.nextLine());

        System.out.print("Nuevo precio: ");
        double precioNuevo = Double.parseDouble(sc.nextLine());

        //Con DAO
        PeliculaDAO dao = new PeliculaDAO(conn);
        int filas =dao.actualizar(codigoPelicula,precioNuevo);
        System.out.println(filas+" pelicula actualizado.");
    }

    // Pedimos el código relacionado; el DAO registra la fecha actual.
    public static void registrarAlquiler(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Código de pelicula: ");
        int codigoPelicula = Integer.parseInt(sc.nextLine());

        //Con DAO
        AlquilerDAO dao = new AlquilerDAO(conn);
        int filas =dao.insertar(new Alquiler(codigoPelicula));
        System.out.println(filas+" alquiler insertada");

    }

    // El DAO devuelve una lista de objetos y forEach imprime cada uno.
    public static void listarPeliculas(Connection conn) throws SQLException {
        // Con DAO
        PeliculaDAO dao = new PeliculaDAO(conn);
        System.out.println("Peliculas");
        dao.listarPeliculas().forEach(System.out::println);
    }

    // Recuperamos las operaciones registradas y mostramos sus objetos.
    public static void listarAlquilers(Connection conn) throws SQLException {
        // Con DAO
        AlquilerDAO dao = new AlquilerDAO(conn);
        System.out.println("Alquilers");
        dao.listarAlquilers().forEach(System.out::println);
    }
    // Recoge los datos del filtro y muestra la lista devuelta por el DAO.
    public static void consultaAdicional(Connection conn, Scanner sc) throws SQLException {
        System.out.println("Filtrar por precio máximo");
        double maximo = Double.parseDouble(sc.nextLine());
        PeliculaDAO dao = new PeliculaDAO(conn);
        dao.filtrarPrecio(maximo).forEach(System.out::println);
    }
}
