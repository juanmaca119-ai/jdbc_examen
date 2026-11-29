import java.sql.*;
import java.util.Scanner;

public class AcademiaApp {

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
                        1. Alta curso
                        2. Baja curso
                        3. Actualizar precio
                        4. Registrar matricula
                        5. Listar cursos
                        6. Listar matriculas
                        7. Filtrar por profesor
                        0. Salir
                """);

                // Leemos una línea completa y la convertimos a entero.
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        altaCurso(conn, sc);
                        break;
                    case 2:
                        bajaCurso(conn, sc);
                        break;
                    case 3:
                        actualizarPrecio(conn, sc);
                        break;
                    case 4:
                        registrarMatricula(conn, sc);
                        break;
                    case 5:
                        listarCursos(conn);
                        break;
                    case 6:
                        listarMatriculas(conn);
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
        ResultSet rsTablas = dbmd.getTables("academia_jdbc", null, "%", new String[]{"TABLE"});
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

            ResultSet rsColumnas = dbmd.getColumns("academia_jdbc", null, tabla, "%");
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
    public static void altaCurso(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Precio: ");
        double precio = Double.parseDouble(sc.nextLine());

        System.out.print("Código de profesor: ");
        int codigoProfesor = Integer.parseInt(sc.nextLine());
        //insertar con DAO
        CursoDAO dao = new CursoDAO(conn);
        int filas=dao.insertar(new Curso(nombre, precio, codigoProfesor));
        System.out.println(filas+" filas insertadas");
    }

    // Pedimos el código y ejecutamos el DELETE mediante el DAO.
    public static void bajaCurso(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Codigo de curso a eliminar: ");
        int codigoCurso = Integer.parseInt(sc.nextLine());

        //Con DAO
        CursoDAO dao = new CursoDAO(conn);
        int filas =dao.eliminar(codigoCurso);
        System.out.println(filas+" curso eliminado.");
    }

    // Pedimos el código y el nuevo importe; el DAO ejecuta UPDATE.
    public static void actualizarPrecio(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Codigo de curso a actualizar precio: ");
        int codigoCurso = Integer.parseInt(sc.nextLine());

        System.out.print("Nuevo precio: ");
        double precioNuevo = Double.parseDouble(sc.nextLine());

        //Con DAO
        CursoDAO dao = new CursoDAO(conn);
        int filas =dao.actualizar(codigoCurso,precioNuevo);
        System.out.println(filas+" curso actualizado.");
    }

    // Pedimos el código relacionado; el DAO registra la fecha actual.
    public static void registrarMatricula(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Código de curso: ");
        int codigoCurso = Integer.parseInt(sc.nextLine());

        //Con DAO
        MatriculaDAO dao = new MatriculaDAO(conn);
        int filas =dao.insertar(new Matricula(codigoCurso));
        System.out.println(filas+" matricula insertada");

    }

    // El DAO devuelve una lista de objetos y forEach imprime cada uno.
    public static void listarCursos(Connection conn) throws SQLException {
        // Con DAO
        CursoDAO dao = new CursoDAO(conn);
        System.out.println("Cursos");
        dao.listarCursos().forEach(System.out::println);
    }

    // Recuperamos las operaciones registradas y mostramos sus objetos.
    public static void listarMatriculas(Connection conn) throws SQLException {
        // Con DAO
        MatriculaDAO dao = new MatriculaDAO(conn);
        System.out.println("Matriculas");
        dao.listarMatriculas().forEach(System.out::println);
    }
    // Recoge los datos del filtro y muestra la lista devuelta por el DAO.
    public static void consultaAdicional(Connection conn, Scanner sc) throws SQLException {
        System.out.println("Filtrar por profesor");
        int codigo = Integer.parseInt(sc.nextLine());
        CursoDAO dao = new CursoDAO(conn);
        dao.filtrarProfesor(codigo).forEach(System.out::println);
    }
}
