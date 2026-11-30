# JDBC – Variantes de NegocioApp y guía de estudio

7 ejercicios independientes de preparación para el examen de Acceso a Datos, desarrollados con Java 21, MySQL y JDBC. Los seis primeros siguen la estructura de `NegocioApp` con DAO de la profesora; el último practica transacciones sin DAO. En total: 37 archivos Java, 7 scripts SQL y 7 enunciados. No se utiliza Hibernate.

## 1. Cómo empezar en IntelliJ

1. Abre el proyecto `jdbc_ejercicios2` desde **File > Open** y selecciona la carpeta que contiene `pom.xml`.
2. Configura JDK 21 en **File > Project Structure > Project SDK**. Recarga Maven y comprueba que el conector MySQL está incluido como dependencia (`com.mysql:mysql-connector-j`). Si falta, añádelo al `pom.xml` (por ejemplo, versión `8.4.0`).
3. Inicia MySQL Server y abre MySQL Workbench.
4. Elige un ejercicio y ejecuta su `base_datos.sql` completo en Workbench. No necesitas ejecutar los siete scripts para probar uno.
5. Comprueba el usuario y contraseña en `ConexionDB.java` (por defecto, `root` / `root`). En el ejercicio 7 están directamente en `VentaConStock.java`.
6. Ejecuta el archivo `...App.java` correspondiente mediante el triángulo verde junto al `main`, o `VentaConStock.java` para las transacciones.
7. Introduce las opciones y los datos por consola. Utiliza punto para los decimales (`19.99`). En los seis primeros ejercicios, 0 termina el programa.

**Importante:** los scripts utilizan `CREATE ... IF NOT EXISTS` e `INSERT IGNORE`, no `DROP DATABASE`. Volver a ejecutarlos no restablece todos los datos: conserva registros existentes y puede reinsertar datos iniciales que hayas borrado.

**Organización en IntelliJ:** las carpetas numeradas sirven para ordenar los ejercicios, pero no forman parte de sus paquetes Java. Si IntelliJ muestra que el paquete no coincide con la ruta, coloca los seis paquetes `biblioteca_jdbc`, `videoclub_jdbc`, etc. directamente bajo `src/main/java`, y `VentaConStock.java` también directamente bajo esa raíz. Conserva los SQL y enunciados en sus carpetas originales. No cambies las declaraciones `package` innecesariamente.

## 2. Qué hace cada archivo

Estructura de la carpeta de ejercicios original:

```text
Variantes_JDBC/
  LEEME.txt
  01_Biblioteca/
    ENUNCIADO.txt
    base_datos.sql
    biblioteca_jdbc/
      ConexionDB.java
      BibliotecaApp.java
      Libro.java
      LibroDAO.java
      Prestamo.java
      PrestamoDAO.java
  02_Videoclub/
  03_Gimnasio/
  04_Academia/
  05_Taller/
  06_Clinica/
  07_Transacciones/
    ENUNCIADO.txt
    base_datos.sql
    VentaConStock.java
```

| Archivo | Función |
|---|---|
| `pom.xml` | Configura Maven y las dependencias del proyecto anfitrión. |
| `base_datos.sql` | Crea base, tablas, claves y datos iniciales. Se ejecuta en MySQL. |
| `ConexionDB.java` | Abre la conexión; no contiene main. |
| `BibliotecaApp.java` | Menú, entrada por teclado, metadatos y llamadas a los DAO. |
| `Libro.java` | Clase que representa un libro mediante atributos, constructores, getters, setters y toString. |
| `LibroDAO.java` | Operaciones SQL de libro: insertar, eliminar, actualizar, listar y buscar. |
| `Prestamo.java` | Representa un préstamo. |
| `PrestamoDAO.java` | Inserta y lista préstamos. |
| `ENUNCIADO.txt` | Requisitos del ejercicio para practicar sin mirar la solución. |

## 3. Conectar Java con MySQL

Ejemplo de `ConexionDB.java` de Biblioteca:

```java
package biblioteca_jdbc;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/biblioteca_jdbc";
    private static final String USER = "root";
    private static final String PASS = "root";

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
```

- `localhost`: ordenador donde está MySQL; `3306`: puerto habitual.
- `Connection`: conexión abierta con la base de datos indicada en la URL.
- `static final`: constantes compartidas por la clase que no se reasignan.
- `throws SQLException`: permite propagar errores SQL al método que llama.

La aplicación obtiene la conexión una vez y la pasa a los DAO. Al salir, la cierra en `finally`. Las credenciales root/root son únicamente para la práctica local; no publiques contraseñas reales en GitHub.

## 4. Cómo funciona el menú

Fragmento simplificado del patrón de `BibliotecaApp`:

```java
Connection conn = null;
try {
    conn = ConexionDB.getConexion();
    if (conn == null) return;
    mostrarMetadatos(conn);
    Scanner sc = new Scanner(System.in);
    int opcion;
    do {
        System.out.println("1. Alta libro | 0. Salir");
        opcion = Integer.parseInt(sc.nextLine());
        switch (opcion) {
            case 1: altaLibro(conn, sc); break;
            case 0: System.out.println("Fin"); break;
            default: System.out.println("Opción no válida");
        }
    } while (opcion != 0);
} catch (SQLException e) {
    System.out.println("Error SQL: " + e.getMessage());
} finally {
    if (conn != null) {
        try { conn.close(); }
        catch (SQLException e) { System.out.println(e.getMessage()); }
    }
}
```

`Scanner` recoge datos; `nextLine()` lee una línea completa y `Integer.parseInt` / `Double.parseDouble` convierten a números. `do-while` repite el menú, `switch` selecciona un método y `break` termina el caso. `finally` se ejecuta aunque haya una excepción.

En los seis ejercicios se conserva el manejo de errores de la profesora: si un método lanza `SQLException`, se abandona el menú y se cierra la conexión. Los errores de conversión numérica no están capturados específicamente. Los fragmentos simplificados de esta guía no sustituyen los archivos completos.

## 5. Qué es un DAO y cómo se utiliza

DAO significa **Data Access Object**. Separa las consultas SQL de la interacción con el usuario. En lugar de escribir todo en el main, la aplicación pide datos, crea un objeto y llama al DAO.

```text
Usuario -> BibliotecaApp -> LibroDAO -> MySQL
                 ^              |
                 +-- List<Libro>-+
```

### Clase modelo: Libro

```java
private int codigo;
private String titulo;
private double precio;
private int codigoEditorial;
```

Tiene tres constructores: vacío, completo con código (para leer registros existentes) y sin código (para insertar cuando MySQL genera el identificador con AUTO_INCREMENT). Los getters leen atributos, los setters los modifican en memoria y `toString()` define cómo se imprime el objeto. Un setter por sí solo no modifica la base de datos.

### Constructor del DAO

```java
private Connection conn;
public LibroDAO(Connection conn) {
    this.conn = conn;
}
```

Recibe la conexión que ya abrió la aplicación. `this.conn` se refiere al atributo del DAO; `conn` es el parámetro. No necesita abrir una conexión nueva en cada consulta.

### Llamada desde la aplicación

```java
LibroDAO dao = new LibroDAO(conn);
int filas = dao.insertar(new Libro(titulo, precio, codigoEditorial));
System.out.println(filas + " filas insertadas");
```

## 6. JDBC: qué usar en cada situación

| Elemento | Función |
|---|---|
| `Connection` | Conexión con MySQL |
| `PreparedStatement` | Preparar SQL con o sin parámetros |
| `setInt`, `setString`, `setDouble` | Asignar valores a los interrogantes desde la posición 1 |
| `executeQuery()` | Ejecutar SELECT y devolver ResultSet |
| `executeUpdate()` | Ejecutar INSERT, UPDATE o DELETE y devolver filas afectadas |
| `ResultSet` | Contiene las filas de una consulta |
| `rs.next()` | Avanza el cursor a la siguiente fila |
| `getInt`, `getString`, `getDouble` | Leer columnas de la fila actual |
| `DatabaseMetaData` | Información sobre conexión, driver y estructura de la base |
| `ResultSetMetaData` | Información sobre las columnas del resultado |
| `try-with-resources` | Cierra PreparedStatement y ResultSet automáticamente |
| `List` / `ArrayList` | Almacena los objetos recuperados de la base |

### INSERT: insertar objetos

```java
public int insertar(Libro p) throws SQLException {
    String sql = "INSERT INTO libro(titulo,precio,codigo_editorial) VALUES (?, ?, ?)";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, p.getTitulo());
        pstmt.setDouble(2, p.getPrecio());
        pstmt.setInt(3, p.getCodigoEditorial());
        return pstmt.executeUpdate();
    }
}
```

Los getters permiten obtener los valores del objeto recibido. No se introduce el código del libro porque es AUTO_INCREMENT. El código de editorial debe existir.

### UPDATE: modificar

```java
public int actualizar(int codigo, double precioNuevo) throws SQLException {
    String sql = "UPDATE libro SET precio=? WHERE codigo = ?";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setDouble(1, precioNuevo);
        pstmt.setInt(2, codigo);
        return pstmt.executeUpdate();
    }
}
```

El orden de los parámetros depende de los interrogantes del SQL, no del orden de los parámetros del método Java. No olvides WHERE: sin él modificarías todas las filas.

### DELETE: eliminar

```java
public int eliminar(int codigo) throws SQLException {
    String sql = "DELETE FROM libro WHERE codigo = ?";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, codigo);
        return pstmt.executeUpdate();
    }
}
```

Si hay un préstamo que referencia el libro, MySQL impedirá borrarlo. En las bases recién creadas, el código 1 tiene una operación asociada y el 2 no.

### SELECT: convertir filas en objetos

Fragmento de `buscarPorCodigo`:

```java
public List<Libro> buscarPorCodigo(int codigo) throws SQLException {
    List<Libro> lista = new ArrayList<>();
    String sql = "SELECT codigo,titulo,precio,codigo_editorial FROM libro WHERE codigo = ?";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, codigo);
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Libro(rs.getInt("codigo"), rs.getString("titulo"),
                        rs.getDouble("precio"), rs.getInt("codigo_editorial")));
            }
        }
    }
    return lista;
}
```

El cursor comienza **antes de la primera fila**. Cada llamada a `next()` permite leer otra fila. El constructor completo crea un objeto con los datos recuperados y `lista.add()` lo guarda en la lista. Si no existen resultados, se devuelve una lista vacía. La aplicación imprime con `dao.buscarPorCodigo(codigo).forEach(System.out::println)`; una lista vacía no imprime objetos.

Aunque la clave primaria solo permite una coincidencia, este ejercicio devuelve una lista para mantener la estructura de los demás métodos. Los listados principales también muestran metadatos.

### Registrar una operación con fecha actual

En `PrestamoDAO.insertar(Prestamo v)`:

```java
String sql = "INSERT INTO prestamo(codigo_libro,fecha) VALUES (?,CURRENT_DATE)";
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setInt(1, v.getCodigoLibro());
    return pstmt.executeUpdate();
}
```

`CURRENT_DATE` obtiene la fecha del servidor MySQL; no se necesita pedirla al usuario. Solo hay un interrogante porque la fecha la calcula SQL.

## 7. SQL que debes entender

| SQL | Significado |
|---|---|
| SELECT / FROM | Columnas y tabla de origen |
| WHERE codigo = ? | Buscar por identificador |
| WHERE precio <= ? | Filtrar por precio máximo inclusive |
| WHERE tarifa >= ? | Filtrar por tarifa mínima inclusive |
| WHERE nombre LIKE ? | Buscar texto mediante comodines |
| ORDER BY coste DESC | Ordenar de mayor a menor coste |
| CURRENT_DATE | Fecha actual del servidor |
| AUTO_INCREMENT | Generar identificadores automáticamente |
| PRIMARY KEY | Identificador único de una fila |
| FOREIGN KEY | Referencia a una fila de otra tabla |
| AND | Ambas condiciones deben cumplirse |

Ejemplo del gimnasio: `pstmt.setString(1, "%" + texto + "%");`. Los porcentajes permiten buscar un fragmento en cualquier parte del nombre. En el taller se usa ORDER BY sin interrogantes porque no se introduce ningún filtro.

Las relaciones son por códigos, no por nombres. En Biblioteca: editorial -> libro -> prestamo. No se pueden crear préstamos de libros inexistentes ni libros de editoriales inexistentes.

## 8. Metadatos de la base y de las consultas

### DatabaseMetaData

Los seis programas muestran al arrancar el driver, su versión, las tablas y las columnas de la primera tabla que devuelve el driver.

```java
DatabaseMetaData dbmd = conn.getMetaData();
System.out.println("Driver: " + dbmd.getDriverName());
System.out.println("Version: " + dbmd.getDriverVersion());
ResultSet rsTablas = dbmd.getTables("biblioteca_jdbc", null, "%", new String[]{"TABLE"});
String tabla = null;
while (rsTablas.next()) {
    String nombre = rsTablas.getString("TABLE_NAME");
    System.out.println(nombre);
    if (tabla == null) tabla = nombre;
}
rsTablas.close();
if (tabla != null) {
    ResultSet rsColumnas = dbmd.getColumns("biblioteca_jdbc", null, tabla, "%");
    while (rsColumnas.next()) {
        System.out.println(rsColumnas.getString("COLUMN_NAME") + " - " +
                rsColumnas.getString("TYPE_NAME"));
    }
    rsColumnas.close();
}
```

El primer argumento identifica el catálogo, null no restringe el esquema, `%` admite cualquier nombre y `new String[]{"TABLE"}` limita a tablas. La variable `tabla` guarda solamente la primera encontrada.

### ResultSetMetaData

En los métodos de listado principales de los DAO, después de executeQuery():

```java
ResultSetMetaData rsmd = rs.getMetaData();
int num = rsmd.getColumnCount();
for (int i = 1; i <= num; i++) {
    System.out.println("Columna " + i + " | Nombre: " + rsmd.getColumnName(i)
            + " | Tipo: " + rsmd.getColumnTypeName(i));
}
```

Este bucle describe las columnas, no las filas. Después se utiliza `while (rs.next())` para crear objetos. No confundas `conn.getMetaData()` con `rs.getMetaData()`.

**Ampliación de teoría (no implementada en estas variantes):** `getPrimaryKeys()` informa de claves primarias y `getImportedKeys()` de claves foráneas. `Statement` permite SQL fijo y `CallableStatement` permite llamar a procedimientos almacenados. Los siete ejercicios no incluyen procedimientos almacenados.

## 9. Transacciones: VentaConStock

El ejercicio 7 registra una venta y descuenta existencias. Las dos operaciones deben confirmarse juntas. La clase abre la conexión directamente y pide código y cantidad una vez, sin menú ni DAO.

```java
conn.setAutoCommit(false);
try {
    String sql = "UPDATE producto SET stock = stock - ? WHERE codigo = ? AND stock >= ?";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, cantidad);
        pstmt.setInt(2, codigo);
        pstmt.setInt(3, cantidad);
        if (pstmt.executeUpdate() == 0)
            throw new SQLException("Producto inexistente o stock insuficiente");
    }
    try (PreparedStatement pstmt = conn.prepareStatement(
            "INSERT INTO venta(codigo_producto,cantidad) VALUES (?,?)")) {
        pstmt.setInt(1, codigo);
        pstmt.setInt(2, cantidad);
        pstmt.executeUpdate();
    }
    conn.commit();
    System.out.println("Venta registrada");
} catch (SQLException e) {
    conn.rollback();
    System.out.println("Venta cancelada: " + e.getMessage());
} finally {
    conn.setAutoCommit(true);
}
```

- `setAutoCommit(false)`: desactiva la confirmación automática.
- `commit()`: confirma el UPDATE y el INSERT juntos.
- `rollback()`: deshace los cambios no confirmados.
- `setAutoCommit(true)`: restaura el modo normal utilizado en esta práctica.
- El UPDATE comprueba el stock en la propia sentencia; si no modifica ninguna fila se lanza una excepción y no se registra la venta.
- El método real también rechaza cantidades menores o iguales a cero antes de iniciar la transacción.

Con la base recién creada, el producto 1 (Teclado) tiene 10 unidades y el 2 (Ratón) tiene 5. Prueba vender 3 unidades del producto 1: deberían quedar 7 y aparecer una venta. Luego intenta vender 100: el stock y el número de ventas deben permanecer iguales. Compruébalo con `SELECT * FROM producto;` y `SELECT * FROM venta;` en Workbench. Para comprobar un rollback después de un UPDATE exitoso, como prueba local opcional puedes lanzar temporalmente una SQLException antes del INSERT y verificar que se recupera el stock; restaura después el código original.

## 10. Guía de todos los ejercicios (opciones del menú)

Los ejercicios 1 a 6 comparten la misma estructura: metadatos al inicio, opciones 1–7 y 0 para salir. Los nombres de métodos se mantienen exactamente como aparecen en Java, incluso cuando algún plural es poco natural.

### 1. Biblioteca

Paquete y base: `biblioteca_jdbc` · Ejecutar `BibliotecaApp.java`.

Tablas: `libro`, `editorial`, `prestamo`. Modelos: `Libro`, `Prestamo`. DAO: `LibroDAO`, `PrestamoDAO`.

| Opción | Método de la aplicación | Qué hace / datos solicitados |
|---|---|---|
| 1 | `altaLibro(conn, sc)` | Inserta: titulo, precio, codigoEditorial. |
| 2 | `bajaLibro(conn, sc)` | Elimina por código. |
| 3 | `actualizarPrecio(conn, sc)` | Pide código y nuevo importe. |
| 4 | `registrarPrestamo(conn, sc)` | Pide código de libro y registra fecha actual. |
| 5 | `listarLibros(conn)` | Lista registros principales y metadatos. |
| 6 | `listarPrestamos(conn)` | Lista operaciones y metadatos. |
| 7 | `consultaAdicional(conn, sc)` | Buscar por código; llama a `LibroDAO.buscarPorCodigo(codigo)`. |
| 0 | `main` / `finally` | Sale y cierra conexión. |

Prueba la opción 7 con: **1**.

### 2. Videoclub

Paquete y base: `videoclub_jdbc` · Ejecutar `VideoclubApp.java`.

Tablas: `pelicula`, `estudio`, `alquiler`. Modelos: `Pelicula`, `Alquiler`. DAO: `PeliculaDAO`, `AlquilerDAO`.

| Opción | Método de la aplicación | Qué hace / datos solicitados |
|---|---|---|
| 1 | `altaPelicula(conn, sc)` | Inserta: titulo, precio, codigoEstudio. |
| 2 | `bajaPelicula(conn, sc)` | Elimina por código. |
| 3 | `actualizarPrecio(conn, sc)` | Pide código y nuevo importe. |
| 4 | `registrarAlquiler(conn, sc)` | Pide código de pelicula y registra fecha actual. |
| 5 | `listarPeliculas(conn)` | Lista registros principales y metadatos. |
| 6 | `listarAlquilers(conn)` | Lista operaciones y metadatos. |
| 7 | `consultaAdicional(conn, sc)` | Filtrar por precio máximo (<=); llama a `PeliculaDAO.filtrarPrecio(maximo)`. |
| 0 | `main` / `finally` | Sale y cierra conexión. |

Prueba la opción 7 con: **15.50**.

### 3. Gimnasio

Paquete y base: `gimnasio_jdbc` · Ejecutar `GimnasioApp.java`.

Tablas: `actividad`, `monitor`, `inscripcion`. Modelos: `Actividad`, `Inscripcion`. DAO: `ActividadDAO`, `InscripcionDAO`.

| Opción | Método de la aplicación | Qué hace / datos solicitados |
|---|---|---|
| 1 | `altaActividad(conn, sc)` | Inserta: nombre, cuota, codigoMonitor. |
| 2 | `bajaActividad(conn, sc)` | Elimina por código. |
| 3 | `actualizarCuota(conn, sc)` | Pide código y nuevo importe. |
| 4 | `registrarInscripcion(conn, sc)` | Pide código de actividad y registra fecha actual. |
| 5 | `listarActividads(conn)` | Lista registros principales y metadatos. |
| 6 | `listarInscripcions(conn)` | Lista operaciones y metadatos. |
| 7 | `consultaAdicional(conn, sc)` | Buscar por fragmento de nombre (LIKE); llama a `ActividadDAO.buscarNombre(texto)`. |
| 0 | `main` / `finally` | Sale y cierra conexión. |

Prueba la opción 7 con: **Actividad A**.

### 4. Academia

Paquete y base: `academia_jdbc` · Ejecutar `AcademiaApp.java`.

Tablas: `curso`, `profesor`, `matricula`. Modelos: `Curso`, `Matricula`. DAO: `CursoDAO`, `MatriculaDAO`.

| Opción | Método de la aplicación | Qué hace / datos solicitados |
|---|---|---|
| 1 | `altaCurso(conn, sc)` | Inserta: nombre, precio, codigoProfesor. |
| 2 | `bajaCurso(conn, sc)` | Elimina por código. |
| 3 | `actualizarPrecio(conn, sc)` | Pide código y nuevo importe. |
| 4 | `registrarMatricula(conn, sc)` | Pide código de curso y registra fecha actual. |
| 5 | `listarCursos(conn)` | Lista registros principales y metadatos. |
| 6 | `listarMatriculas(conn)` | Lista operaciones y metadatos. |
| 7 | `consultaAdicional(conn, sc)` | Filtrar por código de profesor; llama a `CursoDAO.filtrarProfesor(codigo)`. |
| 0 | `main` / `finally` | Sale y cierra conexión. |

Prueba la opción 7 con: **1**.

### 5. Taller

Paquete y base: `taller_jdbc` · Ejecutar `TallerApp.java`.

Tablas: `servicio`, `mecanico`, `reparacion`. Modelos: `Servicio`, `Reparacion`. DAO: `ServicioDAO`, `ReparacionDAO`.

| Opción | Método de la aplicación | Qué hace / datos solicitados |
|---|---|---|
| 1 | `altaServicio(conn, sc)` | Inserta: nombre, coste, codigoMecanico. |
| 2 | `bajaServicio(conn, sc)` | Elimina por código. |
| 3 | `actualizarCoste(conn, sc)` | Pide código y nuevo importe. |
| 4 | `registrarReparacion(conn, sc)` | Pide código de servicio y registra fecha actual. |
| 5 | `listarServicios(conn)` | Lista registros principales y metadatos. |
| 6 | `listarReparacions(conn)` | Lista operaciones y metadatos. |
| 7 | `consultaAdicional(conn, sc)` | Ordenar por coste descendente; llama a `ServicioDAO.ordenarCoste()`. |
| 0 | `main` / `finally` | Sale y cierra conexión. |

Prueba la opción 7 con: **sin parámetros**.

### 6. Clínica

Paquete y base: `clinica_jdbc` · Ejecutar `ClinicaApp.java`.

Tablas: `tratamiento`, `especialista`, `cita`. Modelos: `Tratamiento`, `Cita`. DAO: `TratamientoDAO`, `CitaDAO`.

| Opción | Método de la aplicación | Qué hace / datos solicitados |
|---|---|---|
| 1 | `altaTratamiento(conn, sc)` | Inserta: nombre, tarifa, codigoEspecialista. |
| 2 | `bajaTratamiento(conn, sc)` | Elimina por código. |
| 3 | `actualizarTarifa(conn, sc)` | Pide código y nuevo importe. |
| 4 | `registrarCita(conn, sc)` | Pide código de tratamiento y registra fecha actual. |
| 5 | `listarTratamientos(conn)` | Lista registros principales y metadatos. |
| 6 | `listarCitas(conn)` | Lista operaciones y metadatos. |
| 7 | `consultaAdicional(conn, sc)` | Filtrar por tarifa mínima (>=); llama a `TratamientoDAO.filtrarTarifa(minimo)`. |
| 0 | `main` / `finally` | Sale y cierra conexión. |

Prueba la opción 7 con: **15.50**.

### 7. Transacciones

Base `transacciones_jdbc` · Ejecutar `VentaConStock.java` (sin declaración package).

- `main(String[] args)`: abre conexión y recoge código y cantidad.
- `registrarVenta(conn, codigo, cantidad)`: valida cantidad, descuenta stock, inserta venta y confirma o revierte la transacción.
- Tablas: `producto`, `venta`.

## 11. Errores habituales y solución

| Error | Qué revisar |
|---|---|
| Access denied for user | Usuario y contraseña. |
| Communications link failure | MySQL Server iniciado, host y puerto. |
| Unknown database | Ejecutar base_datos.sql del ejercicio. |
| Table doesn't exist | Comprobar base y tablas. |
| No suitable driver | Dependencia MySQL Connector/J y recarga Maven. |
| Cannot add or update a child row | La clave foránea introducida no existe. |
| Cannot delete or update a parent row | Hay operaciones que referencian el registro. |
| NumberFormatException | Número válido, con punto decimal. |
| Parameter index out of range | Número y orden de interrogantes. |
| Package name does not correspond to file path | Colocar el paquete bajo Sources Root. |
| Invalid target release: 21 | Configurar JDK 21. |
| Producto inexistente o stock insuficiente | Revisar código y unidades; la venta se cancela. |
| Push rejected (non-fast-forward) | Integrar primero cambios remotos sin sobrescribirlos. |

## 12. Cómo estudiar para el examen

1. Biblioteca: intenta hacer alta, baja, modificación, listado y búsqueda sin mirar.
2. Videoclub: repite los métodos cambiando tablas y añade el filtro de precio.
3. Gimnasio: practica LIKE y los dos tipos de metadatos.
4. Academia: comprende claves foráneas y búsqueda por profesor.
5. Taller: practica ORDER BY y consultas sin parámetros.
6. Clínica: haz un simulacro completo con DAO sin mirar la solución.
7. Transacciones: escribe de memoria el patrón de commit y rollback.

En los seis primeros ejercicios, prueba un registro válido, un código inexistente, un listado vacío y una clave foránea inválida. Con los datos originales, prueba eliminar el código 2 antes de asociarle operaciones; el código 1 está referenciado. Si aparece una SQLException, vuelve a ejecutar la aplicación para continuar practicando.

### Chuleta de última hora

- Conectar -> DriverManager.getConnection -> Connection.
- SELECT -> executeQuery -> ResultSet -> next -> get...
- INSERT / UPDATE / DELETE -> executeUpdate -> int filas.
- Cada ? se rellena en orden empezando en 1.
- DAO -> recibe Connection -> ejecuta SQL -> devuelve filas u objetos.
- Listado -> ArrayList -> while (rs.next()) -> lista.add(new Objeto(...)).
- Base y driver -> DatabaseMetaData; columnas de consulta -> ResultSetMetaData.
- Clave primaria (teoría adicional) -> getPrimaryKeys.
- Operaciones inseparables -> setAutoCommit(false), commit, rollback.
- Nunca olvides WHERE al modificar o borrar.

## 13. Subir los ejercicios a GitHub

El repositorio utilizado en este proyecto es `jdbc_examen`. En el entorno local descrito, el remoto se llama `jdbc` y la rama `master`.

Después de colocar este README en la raíz y comprobar que los SQL están incluidos (en el registro del commit anterior no aparecían los siete scripts), revisa `git status`, añade los archivos deseados, realiza un commit y haz push:

```bash
git add README.md
git commit -m "Añadir guía de estudio JDBC"
git push -u jdbc master
```

Si los SQL faltan, cópialos desde el ZIP y revisa si alguna regla de .gitignore los excluye. Añádelos explícitamente después de comprobar su contenido. Evita subir contraseñas reales y archivos personales como `.idea/workspace.xml`. No uses push --force para resolver divergencias.

---

Estos ejercicios son adaptaciones de estudio del ejemplo NegocioApp, no preguntas confirmadas del examen. Se documentan los archivos originales del ZIP; no se ha comprobado el contenido actual del repositorio remoto ni la ejecución contra el servidor MySQL del usuario. Los fragmentos didácticos pueden abreviar el código original.
