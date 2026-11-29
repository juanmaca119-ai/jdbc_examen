import java.sql.*;
import java.util.Scanner;

public class GimnasioApp {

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
                        1. Alta actividad
                        2. Baja actividad
                        3. Actualizar cuota
                        4. Registrar inscripcion
                        5. Listar actividads
                        6. Listar inscripcions
                        7. Buscar por nombre
                        0. Salir
                """);

                // Leemos una línea completa y la convertimos a entero.
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        altaActividad(conn, sc);
                        break;
                    case 2:
                        bajaActividad(conn, sc);
                        break;
                    case 3:
                        actualizarCuota(conn, sc);
                        break;
                    case 4:
                        registrarInscripcion(conn, sc);
                        break;
                    case 5:
                        listarActividads(conn);
                        break;
                    case 6:
                        listarInscripcions(conn);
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
        ResultSet rsTablas = dbmd.getTables("gimnasio_jdbc", null, "%", new String[]{"TABLE"});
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

            ResultSet rsColumnas = dbmd.getColumns("gimnasio_jdbc", null, tabla, "%");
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
    public static void altaActividad(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Cuota: ");
        double cuota = Double.parseDouble(sc.nextLine());

        System.out.print("Código de monitor: ");
        int codigoMonitor = Integer.parseInt(sc.nextLine());
        //insertar con DAO
        ActividadDAO dao = new ActividadDAO(conn);
        int filas=dao.insertar(new Actividad(nombre, cuota, codigoMonitor));
        System.out.println(filas+" filas insertadas");
    }

    // Pedimos el código y ejecutamos el DELETE mediante el DAO.
    public static void bajaActividad(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Codigo de actividad a eliminar: ");
        int codigoActividad = Integer.parseInt(sc.nextLine());

        //Con DAO
        ActividadDAO dao = new ActividadDAO(conn);
        int filas =dao.eliminar(codigoActividad);
        System.out.println(filas+" actividad eliminado.");
    }

    // Pedimos el código y el nuevo importe; el DAO ejecuta UPDATE.
    public static void actualizarCuota(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Codigo de actividad a actualizar cuota: ");
        int codigoActividad = Integer.parseInt(sc.nextLine());

        System.out.print("Nuevo cuota: ");
        double cuotaNuevo = Double.parseDouble(sc.nextLine());

        //Con DAO
        ActividadDAO dao = new ActividadDAO(conn);
        int filas =dao.actualizar(codigoActividad,cuotaNuevo);
        System.out.println(filas+" actividad actualizado.");
    }

    // Pedimos el código relacionado; el DAO registra la fecha actual.
    public static void registrarInscripcion(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Código de actividad: ");
        int codigoActividad = Integer.parseInt(sc.nextLine());

        //Con DAO
        InscripcionDAO dao = new InscripcionDAO(conn);
        int filas =dao.insertar(new Inscripcion(codigoActividad));
        System.out.println(filas+" inscripcion insertada");

    }

    // El DAO devuelve una lista de objetos y forEach imprime cada uno.
    public static void listarActividads(Connection conn) throws SQLException {
        // Con DAO
        ActividadDAO dao = new ActividadDAO(conn);
        System.out.println("Actividads");
        dao.listarActividads().forEach(System.out::println);
    }

    // Recuperamos las operaciones registradas y mostramos sus objetos.
    public static void listarInscripcions(Connection conn) throws SQLException {
        // Con DAO
        InscripcionDAO dao = new InscripcionDAO(conn);
        System.out.println("Inscripcions");
        dao.listarInscripcions().forEach(System.out::println);
    }
    // Recoge los datos del filtro y muestra la lista devuelta por el DAO.
    public static void consultaAdicional(Connection conn, Scanner sc) throws SQLException {
        System.out.println("Buscar por nombre");
        String texto = sc.nextLine();
        ActividadDAO dao = new ActividadDAO(conn);
        dao.buscarNombre(texto).forEach(System.out::println);
    }
}
