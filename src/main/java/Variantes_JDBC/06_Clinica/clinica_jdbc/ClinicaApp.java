import java.sql.*;
import java.util.Scanner;

public class ClinicaApp {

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
                        1. Alta tratamiento
                        2. Baja tratamiento
                        3. Actualizar tarifa
                        4. Registrar cita
                        5. Listar tratamientos
                        6. Listar citas
                        7. Filtrar por tarifa mínima
                        0. Salir
                """);

                // Leemos una línea completa y la convertimos a entero.
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        altaTratamiento(conn, sc);
                        break;
                    case 2:
                        bajaTratamiento(conn, sc);
                        break;
                    case 3:
                        actualizarTarifa(conn, sc);
                        break;
                    case 4:
                        registrarCita(conn, sc);
                        break;
                    case 5:
                        listarTratamientos(conn);
                        break;
                    case 6:
                        listarCitas(conn);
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
        ResultSet rsTablas = dbmd.getTables("clinica_jdbc", null, "%", new String[]{"TABLE"});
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

            ResultSet rsColumnas = dbmd.getColumns("clinica_jdbc", null, tabla, "%");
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
    public static void altaTratamiento(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Tarifa: ");
        double tarifa = Double.parseDouble(sc.nextLine());

        System.out.print("Código de especialista: ");
        int codigoEspecialista = Integer.parseInt(sc.nextLine());
        //insertar con DAO
        TratamientoDAO dao = new TratamientoDAO(conn);
        int filas=dao.insertar(new Tratamiento(nombre, tarifa, codigoEspecialista));
        System.out.println(filas+" filas insertadas");
    }

    // Pedimos el código y ejecutamos el DELETE mediante el DAO.
    public static void bajaTratamiento(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Codigo de tratamiento a eliminar: ");
        int codigoTratamiento = Integer.parseInt(sc.nextLine());

        //Con DAO
        TratamientoDAO dao = new TratamientoDAO(conn);
        int filas =dao.eliminar(codigoTratamiento);
        System.out.println(filas+" tratamiento eliminado.");
    }

    // Pedimos el código y el nuevo importe; el DAO ejecuta UPDATE.
    public static void actualizarTarifa(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Codigo de tratamiento a actualizar tarifa: ");
        int codigoTratamiento = Integer.parseInt(sc.nextLine());

        System.out.print("Nuevo tarifa: ");
        double tarifaNuevo = Double.parseDouble(sc.nextLine());

        //Con DAO
        TratamientoDAO dao = new TratamientoDAO(conn);
        int filas =dao.actualizar(codigoTratamiento,tarifaNuevo);
        System.out.println(filas+" tratamiento actualizado.");
    }

    // Pedimos el código relacionado; el DAO registra la fecha actual.
    public static void registrarCita(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Código de tratamiento: ");
        int codigoTratamiento = Integer.parseInt(sc.nextLine());

        //Con DAO
        CitaDAO dao = new CitaDAO(conn);
        int filas =dao.insertar(new Cita(codigoTratamiento));
        System.out.println(filas+" cita insertada");

    }

    // El DAO devuelve una lista de objetos y forEach imprime cada uno.
    public static void listarTratamientos(Connection conn) throws SQLException {
        // Con DAO
        TratamientoDAO dao = new TratamientoDAO(conn);
        System.out.println("Tratamientos");
        dao.listarTratamientos().forEach(System.out::println);
    }

    // Recuperamos las operaciones registradas y mostramos sus objetos.
    public static void listarCitas(Connection conn) throws SQLException {
        // Con DAO
        CitaDAO dao = new CitaDAO(conn);
        System.out.println("Citas");
        dao.listarCitas().forEach(System.out::println);
    }
    // Recoge los datos del filtro y muestra la lista devuelta por el DAO.
    public static void consultaAdicional(Connection conn, Scanner sc) throws SQLException {
        System.out.println("Filtrar por tarifa mínima");
        double minimo = Double.parseDouble(sc.nextLine());
        TratamientoDAO dao = new TratamientoDAO(conn);
        dao.filtrarTarifa(minimo).forEach(System.out::println);
    }
}
