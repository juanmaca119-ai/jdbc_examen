import java.sql.*;
import java.util.Scanner;

public class TallerApp {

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
                        1. Alta servicio
                        2. Baja servicio
                        3. Actualizar coste
                        4. Registrar reparacion
                        5. Listar servicios
                        6. Listar reparacions
                        7. Listar por coste descendente
                        0. Salir
                """);

                // Leemos una línea completa y la convertimos a entero.
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        altaServicio(conn, sc);
                        break;
                    case 2:
                        bajaServicio(conn, sc);
                        break;
                    case 3:
                        actualizarCoste(conn, sc);
                        break;
                    case 4:
                        registrarReparacion(conn, sc);
                        break;
                    case 5:
                        listarServicios(conn);
                        break;
                    case 6:
                        listarReparacions(conn);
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
        ResultSet rsTablas = dbmd.getTables("taller_jdbc", null, "%", new String[]{"TABLE"});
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

            ResultSet rsColumnas = dbmd.getColumns("taller_jdbc", null, tabla, "%");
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
    public static void altaServicio(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Coste: ");
        double coste = Double.parseDouble(sc.nextLine());

        System.out.print("Código de mecanico: ");
        int codigoMecanico = Integer.parseInt(sc.nextLine());
        //insertar con DAO
        ServicioDAO dao = new ServicioDAO(conn);
        int filas=dao.insertar(new Servicio(nombre, coste, codigoMecanico));
        System.out.println(filas+" filas insertadas");
    }

    // Pedimos el código y ejecutamos el DELETE mediante el DAO.
    public static void bajaServicio(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Codigo de servicio a eliminar: ");
        int codigoServicio = Integer.parseInt(sc.nextLine());

        //Con DAO
        ServicioDAO dao = new ServicioDAO(conn);
        int filas =dao.eliminar(codigoServicio);
        System.out.println(filas+" servicio eliminado.");
    }

    // Pedimos el código y el nuevo importe; el DAO ejecuta UPDATE.
    public static void actualizarCoste(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Codigo de servicio a actualizar coste: ");
        int codigoServicio = Integer.parseInt(sc.nextLine());

        System.out.print("Nuevo coste: ");
        double costeNuevo = Double.parseDouble(sc.nextLine());

        //Con DAO
        ServicioDAO dao = new ServicioDAO(conn);
        int filas =dao.actualizar(codigoServicio,costeNuevo);
        System.out.println(filas+" servicio actualizado.");
    }

    // Pedimos el código relacionado; el DAO registra la fecha actual.
    public static void registrarReparacion(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Código de servicio: ");
        int codigoServicio = Integer.parseInt(sc.nextLine());

        //Con DAO
        ReparacionDAO dao = new ReparacionDAO(conn);
        int filas =dao.insertar(new Reparacion(codigoServicio));
        System.out.println(filas+" reparacion insertada");

    }

    // El DAO devuelve una lista de objetos y forEach imprime cada uno.
    public static void listarServicios(Connection conn) throws SQLException {
        // Con DAO
        ServicioDAO dao = new ServicioDAO(conn);
        System.out.println("Servicios");
        dao.listarServicios().forEach(System.out::println);
    }

    // Recuperamos las operaciones registradas y mostramos sus objetos.
    public static void listarReparacions(Connection conn) throws SQLException {
        // Con DAO
        ReparacionDAO dao = new ReparacionDAO(conn);
        System.out.println("Reparacions");
        dao.listarReparacions().forEach(System.out::println);
    }
    // Recoge los datos del filtro y muestra la lista devuelta por el DAO.
    public static void consultaAdicional(Connection conn, Scanner sc) throws SQLException {
        System.out.println("Listar por coste descendente");
        
        ServicioDAO dao = new ServicioDAO(conn);
        dao.ordenarCoste().forEach(System.out::println);
    }
}
