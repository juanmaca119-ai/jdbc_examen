# JDBC – Guía de estudio y uso del proyecto

10 ejercicios independientes dentro de un único proyecto Maven. Java 21, MySQL y JDBC. No se utiliza DAO ni Hibernate.

## 1. Cómo empezar en IntelliJ

1. Descomprime `JDBC_Unico_Proyecto.zip` y abre la carpeta que contiene `pom.xml` con **File > Open**.
2. Selecciona JDK 21 en File > Project Structure > Project SDK. Carga Maven (Load Maven Project o Reload All Maven Projects).
3. Comprueba que MySQL Server está iniciado. Abre MySQL Workbench y conéctate.
4. Elige un ejercicio, abre su `base_datos.sql` en Workbench y ejecuta todo el script (incluidos los procedimientos si los hay).
5. En el paquete del ejercicio abre `ConexionDB.java`. Cambia la contraseña `root` por la de tu instalación si es diferente.
6. Abre `Gestion...java` del mismo paquete y pulsa el triángulo verde junto al `main`.
7. Introduce el número de la opción en la consola de IntelliJ, pulsa Enter y sigue las instrucciones. Usa punto para decimales (por ejemplo, `19.99`). Introduce 0 para salir.

**Cuidado:** todos los scripts empiezan con `DROP DATABASE IF EXISTS`. Ejecutarlos de nuevo borra los cambios de ese ejercicio. No es necesario ejecutar los diez scripts para probar uno. Si IntelliJ no detecta Java, marca `src/main/java` como Sources Root.

## 2. Qué hace cada archivo

```text
JDBC_Unico_Proyecto/
  pom.xml
  README.md
  src/main/java/
    biblioteca/
      ConexionDB.java
      GestionBiblioteca.java
      base_datos.sql
      ENUNCIADO.md
    academia/ ...
    (resto de paquetes)
```

- `pom.xml`: configura Java 21 y descarga el conector `com.mysql:mysql-connector-j:8.4.0`. No se ejecuta.
- `base_datos.sql`: crea la base, las tablas, las relaciones y datos de ejemplo. Se ejecuta en MySQL, no como Java.
- `ConexionDB.java`: abre la conexión con la base del ejercicio. No tiene main.
- `Gestion...java`: programa que contiene el menú, los métodos `ejercicio1`, `ejercicio2`, etc. y `imprimir`. Es el archivo que debes ejecutar.
- `ENUNCIADO.md`: instrucciones de cada ejercicio; intenta resolverlo antes de mirar Java.
- `package biblioteca;` (o el paquete correspondiente): identifica la carpeta lógica de la clase y permite tener varias clases ConexionDB sin conflictos.

## 3. Conectar Java con MySQL

```java
import java.sql.*;

public class ConexionDB {
    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/biblioteca", "root", "root");
    }
}
```

`localhost` es tu ordenador, `3306` es el puerto habitual de MySQL y `biblioteca` es el nombre de la base. Los otros dos argumentos son usuario y contraseña. `Connection` representa la conexión abierta. `throws SQLException` permite que el método que lo llama gestione un error de base de datos. En el proyecto debes conservar la declaración package correspondiente.

## 4. Cómo funciona el menú

```java
try (Scanner sc = new Scanner(System.in);
     Connection c = ConexionDB.getConexion()) {
    int opcion = -1;
    do {
        System.out.println("1. Listar | 0. Salir");
        try {
            opcion = Integer.parseInt(sc.nextLine());
            switch (opcion) {
                case 1: ejercicio1(c, sc); break;
                case 0: break;
                default: System.out.println("Opción inválida");
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    } while (opcion != 0);
} catch (SQLException e) {
    System.out.println("Error de conexión: " + e.getMessage());
}
```

- `Scanner`: recoge datos del teclado. `nextLine()` lee toda la línea; `Integer.parseInt` convierte a entero y `Double.parseDouble` a decimal.
- `do-while`: muestra el menú al menos una vez y lo repite hasta elegir 0.
- `switch`: llama al método de la opción. `break` termina ese caso, no todo el programa.
- `c` y `sc`: se pasan a cada método para reutilizar la conexión y el teclado.
- `try-with-resources`: cierra los recursos al terminar el bloque, incluso si hay excepciones.
- `catch`: muestra el error. `IllegalArgumentException` incluye errores de conversión numérica; `SQLException` recoge errores SQL.
- `static void`: método que se puede llamar desde main sin crear un objeto y que no devuelve ningún valor.

## 5. JDBC: qué usar en cada situación

| Elemento | Para qué sirve |
|---|---|
| `Connection` | Conexión con MySQL |
| `Statement` | Ejecutar SQL fijo sin parámetros (alternativa que puedes encontrar en clase) |
| `PreparedStatement` | Preparar SQL, especialmente con datos introducidos por teclado |
| `setInt`, `setString`, `setDouble` | Rellenar los interrogantes en orden, empezando en 1 |
| `executeQuery()` | Ejecutar SELECT; devuelve un ResultSet |
| `executeUpdate()` | INSERT, UPDATE, DELETE y DDL; devuelve número de filas afectadas o 0 para DDL sin recuento |
| `ResultSet` | Resultados de una consulta |
| `rs.next()` | Avanza una fila; devuelve true si existe |
| `getInt`, `getString`, `getDouble`, `getDate` | Leer columnas de la fila actual |
| `getObject(i)` | Leer una columna sin conocer previamente su tipo |
| `DatabaseMetaData` | Información de la base, driver, tablas y claves |
| `ResultSetMetaData` | Información de las columnas de una consulta |
| `CallableStatement` | Ejecutar procedimientos almacenados |

### SELECT: consultar datos

```java
String sql = "SELECT * FROM libro WHERE precio < ?";
try (PreparedStatement ps = c.prepareStatement(sql)) {
    ps.setDouble(1, 25.0); // Sustituye el primer ? por 25
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) { // El cursor empieza ANTES de la primera fila
            System.out.println(rs.getString("titulo"));
        }
    }
}
```

Usa `while` cuando puede haber varias filas; `if (rs.next())` cuando esperas como máximo una, por ejemplo una búsqueda por clave primaria. Nunca leas una columna antes de llamar a next(). Los parámetros evitan concatenar valores de usuario al SQL y ayudan a prevenir inyección SQL.

### INSERT, UPDATE y DELETE

```java
String sql = "UPDATE libro SET precio=? WHERE codigo=?";
try (PreparedStatement ps = c.prepareStatement(sql)) {
    ps.setDouble(1, 19.99); // Primer ? = precio
    ps.setInt(2, 1);        // Segundo ? = código
    int filas = ps.executeUpdate();
    System.out.println("Filas afectadas: " + filas);
}
```

Para insertar usa `INSERT INTO autor(nombre,nacionalidad) VALUES (?,?)`. Si el ID es AUTO_INCREMENT, no tienes que proporcionarlo. Para borrar usa `DELETE FROM libro WHERE codigo=?`. ¡No olvides WHERE en UPDATE y DELETE! Un resultado 0 indica que el driver no informa de filas afectadas; no siempre significa que el registro no exista.

### Método imprimir(ResultSet rs)

Todos los proyectos utilizan un método común para mostrar cualquier consulta, en vez de escribir un getString para cada columna.

```java
ResultSetMetaData md = rs.getMetaData();
int n = md.getColumnCount();
for (int i = 1; i <= n; i++) {
    System.out.print(md.getColumnLabel(i) + " | ");
}
System.out.println();
while (rs.next()) {
    for (int i = 1; i <= n; i++) {
        System.out.print(rs.getObject(i) + " | ");
    }
    System.out.println();
}
```

El primer bucle imprime cabeceras; el segundo recorre filas y columnas. `getColumnLabel` respeta los alias AS. El código real también muestra «Sin resultados» si no hay filas.

## 6. SQL que debes entender

| SQL | Significado |
|---|---|
| SELECT / FROM | Qué columnas y de qué tabla |
| WHERE | Filtrar filas |
| AND | Deben cumplirse ambas condiciones |
| ORDER BY ... DESC | Orden descendente |
| LIKE CONCAT('%',?,'%') | Buscar un fragmento de texto |
| AS | Dar un alias a una columna o tabla |
| JOIN ... ON | Unir filas relacionadas de dos tablas |
| LEFT JOIN | Conservar también filas de la tabla izquierda sin coincidencias |
| COUNT(j.id) | Contar IDs no nulos, útil con LEFT JOIN |
| AVG / MIN / MAX / SUM | Media, mínimo, máximo y suma |
| GROUP BY | Agrupar filas para obtener estadísticas por grupo |
| COALESCE(valor,0) | Sustituir NULL por cero |
| NOT EXISTS | Seleccionar filas que no tienen coincidencias en una subconsulta |
| CASE WHEN ... THEN ... ELSE ... END | Aplicar condiciones, como descuentos por tramos |
| CREATE TABLE IF NOT EXISTS ... AS SELECT | Crear una tabla con datos de una consulta |
| CURRENT_DATE | Fecha actual del servidor |
| PRIMARY KEY / FOREIGN KEY | Identificador único / referencia a otra tabla |

Ejemplo de JOIN: `SELECT l.titulo,a.nombre AS autor FROM libro l JOIN autor a ON l.codigo_autor=a.codigo`. La FK del libro coincide con la PK del autor. No se relacionan los nombres, sino los códigos.

Las tablas resumen no se actualizan automáticamente. Si cambias los datos originales, tendrás que reconstruir la tabla resumen (borrando únicamente esa tabla y volviendo a ejecutar su opción de creación). No borres la base entera para actualizar un resumen. La creación de tablas en MySQL puede provocar un commit implícito, por eso no se mezcla con las transacciones de ventas.

## 7. Metadatos: Gimnasio y Concesionario

```java
DatabaseMetaData md = c.getMetaData();
System.out.println(md.getDriverName());
try (ResultSet rs = md.getTables(c.getCatalog(), null, "%", new String[]{"TABLE"})) {
    while (rs.next()) System.out.println(rs.getString("TABLE_NAME"));
}
```

`c.getCatalog()` obtiene la base actual; `null` no restringe el esquema; `%` acepta cualquier nombre; el array limita el resultado a tablas. Para una tabla concreta:

- `md.getColumns(c.getCatalog(), null, tabla, "%")`: columnas; leer COLUMN_NAME y TYPE_NAME.
- `md.getPrimaryKeys(c.getCatalog(), null, tabla)`: claves primarias; leer COLUMN_NAME.
- `md.getImportedKeys(c.getCatalog(), null, tabla)`: claves foráneas; leer FKCOLUMN_NAME y PKTABLE_NAME.

No confundas `c.getMetaData()` (base de datos) con `rs.getMetaData()` (resultado de una consulta).

## 8. Transacciones: Cine, Restaurante, Agencia y Concesionario

Si vender una entrada implica restar plazas e insertar una venta, ambas cosas deben hacerse juntas. Si falla una, ninguna debe quedar guardada.

```java
c.setAutoCommit(false);
try {
    // Ejecutar UPDATE de disponibilidad e INSERT del movimiento
    c.commit();
} catch (SQLException e) {
    c.rollback();
    throw e;
} finally {
    c.setAutoCommit(true);
}
```

- `setAutoCommit(false)`: desactiva la confirmación automática.
- `commit()`: confirma los cambios de la transacción.
- `rollback()`: deshace los cambios no confirmados.
- `finally`: restaura el modo normal en estos programas de práctica.
- `throw e`: comunica el error al menú.

El código real usa un UPDATE con `WHERE id=? AND disponibles>=?`. Si no cambia una fila, lanza SQLException y cancela la operación. Así no se venden más unidades de las disponibles. Al cancelar, primero obtiene el ID del artículo y la cantidad con `SELECT ... FOR UPDATE`, que bloquea la fila durante la transacción; después elimina el movimiento y devuelve las unidades. Todo debe confirmarse junto.

## 9. Procedimientos almacenados

Los scripts de los cuatro ejercicios anteriores crean `buscar` y `contar` en MySQL. Un procedimiento es código SQL guardado en la base de datos.

```java
// IN: enviamos un ID y recibimos filas de una consulta
try (CallableStatement cs = c.prepareCall("{call buscar(?)}")) {
    cs.setInt(1, 1);
    try (ResultSet rs = cs.executeQuery()) { imprimir(rs); }
}
// OUT: recibimos un entero
try (CallableStatement cs = c.prepareCall("{call contar(?)}")) {
    cs.registerOutParameter(1, Types.INTEGER);
    cs.execute();
    System.out.println(cs.getInt(1));
}
```

IN es un parámetro de entrada; OUT es un parámetro de salida. `registerOutParameter` indica el tipo que esperamos recibir; se registra antes de ejecutar. `DELIMITER` en el script permite definir procedimientos con varias sentencias en Workbench.

## 10. Guía de todos los ejercicios (opciones del menú)

### 1. Biblioteca

Paquete `biblioteca` · Ejecutar `GestionBiblioteca.java` · Base `biblioteca`.

- **`ejercicio1(c, sc)`**: Listar libros.
- **`ejercicio2(c, sc)`**: Buscar libro por código. Solicita por teclado: codigo.
- **`ejercicio3(c, sc)`**: Filtrar libros por precio inferior. Solicita por teclado: precioMaximo.
- **`ejercicio4(c, sc)`**: Insertar autor. Solicita por teclado: nombre, nacionalidad.
- **`ejercicio5(c, sc)`**: Insertar libro. Solicita por teclado: titulo, precio, paginas, codigoAutor.
- **`ejercicio6(c, sc)`**: Modificar precio por código. Solicita por teclado: precio, codigo.
- **`ejercicio7(c, sc)`**: Eliminar libro. Solicita por teclado: codigo.
- **`ejercicio8(c, sc)`**: Listar libros con autor.

### 2. Tiendainformatica

Paquete `tiendainformatica` · Ejecutar `GestionTiendainformatica.java` · Base `tiendaInformatica`.

- **`ejercicio1(c, sc)`**: Crear tabla artículosDescuento: 10% si precio <100, 8% si <500, 5% si <1000, resto 0%.
- **`ejercicio2(c, sc)`**: Listar tabla creada (precio final incluido).
- **`ejercicio3(c, sc)`**: Filtrar artículos por precio. Solicita por teclado: maximo.
- **`ejercicio4(c, sc)`**: Añadir fabricante. Solicita por teclado: nombre.
- **`ejercicio5(c, sc)`**: Rebajar artículo por porcentaje. Solicita por teclado: porcentaje, codigo.
- **`ejercicio6(c, sc)`**: Eliminar artículo por nombre. Solicita por teclado: nombre.

Ejecuta opción 1 antes de la 2. El descuento se calcula por tramos: menos de 100, 500 y 1000 euros; el resto no tiene descuento.

### 3. Academia

Paquete `academia` · Ejecutar `GestionAcademia.java` · Base `academia`.

- **`ejercicio1(c, sc)`**: Crear tabla notasfinales con media de dos notas.
- **`ejercicio2(c, sc)`**: Listado alumno, localidad, asignatura, notas y media.
- **`ejercicio3(c, sc)`**: Listar aprobados.
- **`ejercicio4(c, sc)`**: Modificar segunda nota de un alumno en una asignatura. Solicita por teclado: nota, alumno, asignatura.
- **`ejercicio5(c, sc)`**: Asignaturas que no cursa un alumno. Solicita por teclado: alumno.

La opción 2 calcula la media directamente de nota, no de notasfinales. La tabla notasfinales es una copia calculada.

### 4. Gimnasio

Paquete `gimnasio` · Ejecutar `GestionGimnasio.java` · Base `gimnasio`.

- **`ejercicio1(c, sc)`**: Mostrar driver, tablas, columnas, PK y FK.
- **`ejercicio2(c, sc)`**: Listar socios con su actividad.
- **`ejercicio3(c, sc)`**: Alta socio. Solicita por teclado: nombre, edad, actividad.
- **`ejercicio4(c, sc)`**: Cambiar actividad del socio. Solicita por teclado: actividad, socio.
- **`ejercicio5(c, sc)`**: Eliminar socio. Solicita por teclado: socio.

### 5. Videojuegos

Paquete `videojuegos` · Ejecutar `GestionVideojuegos.java` · Base `videojuegos`.

- **`ejercicio1(c, sc)`**: Filtrar juegos por precio y valoración mínima. Solicita por teclado: precio, valoracion.
- **`ejercicio2(c, sc)`**: Contar juegos por plataforma incluso sin juegos.
- **`ejercicio3(c, sc)`**: Precio medio, máximo y mínimo.
- **`ejercicio4(c, sc)`**: Buscar título por fragmento. Solicita por teclado: fragmento.
- **`ejercicio5(c, sc)`**: Insertar juego. Solicita por teclado: titulo, precio, valoracion, plataforma.

### 6. Veterinaria

Paquete `veterinaria` · Ejecutar `GestionVeterinaria.java` · Base `veterinaria`.

- **`ejercicio1(c, sc)`**: Listar mascotas de un dueño. Solicita por teclado: dueno.
- **`ejercicio2(c, sc)`**: Dar alta mascota; la FK impide dueños inexistentes. Solicita por teclado: nombre, especie, dueno.
- **`ejercicio3(c, sc)`**: Cambiar dueño. Solicita por teclado: dueno, mascota.
- **`ejercicio4(c, sc)`**: Dueños sin mascotas.
- **`ejercicio5(c, sc)`**: Eliminar dueño (gestionar error si tiene mascotas). Solicita por teclado: dueno.

### 7. Cine

Paquete `cine` · Ejecutar `GestionCine.java` · Base `cine`.

- **`ejercicio1(c, sc)`**: Listar película y disponibilidad.
- **`ejercicio2(c, sc)`**: Registrar entrada y descontar disponibilidad de forma atómica.
- **`ejercicio3(c, sc)`**: Listar movimientos con nombre y total a precio actual.
- **`ejercicio4(c, sc)`**: Cancelar entrada y devolver disponibilidad.
- **`ejercicio5(c, sc)`**: Buscar por procedimiento almacenado IN.
- **`ejercicio6(c, sc)`**: Contar movimientos con procedimiento OUT.

Prueba: lista disponibilidad, registra una unidad, lista movimientos y cancela usando el ID del movimiento (no el ID del producto). Comprueba que las unidades vuelven al valor inicial. Los totales se calculan con el precio actual, no con un precio histórico.

### 8. Restaurante

Paquete `restaurante` · Ejecutar `GestionRestaurante.java` · Base `restaurante`.

- **`ejercicio1(c, sc)`**: Listar plato y disponibilidad.
- **`ejercicio2(c, sc)`**: Registrar pedido y descontar disponibilidad de forma atómica.
- **`ejercicio3(c, sc)`**: Listar movimientos con nombre y total a precio actual.
- **`ejercicio4(c, sc)`**: Cancelar pedido y devolver disponibilidad.
- **`ejercicio5(c, sc)`**: Buscar por procedimiento almacenado IN.
- **`ejercicio6(c, sc)`**: Contar movimientos con procedimiento OUT.

Prueba: lista disponibilidad, registra una unidad, lista movimientos y cancela usando el ID del movimiento (no el ID del producto). Comprueba que las unidades vuelven al valor inicial. Los totales se calculan con el precio actual, no con un precio histórico.

### 9. Agenciaviajes

Paquete `agenciaviajes` · Ejecutar `GestionAgenciaviajes.java` · Base `agenciaViajes`.

- **`ejercicio1(c, sc)`**: Listar viaje y disponibilidad.
- **`ejercicio2(c, sc)`**: Registrar reserva y descontar disponibilidad de forma atómica.
- **`ejercicio3(c, sc)`**: Listar movimientos con nombre y total a precio actual.
- **`ejercicio4(c, sc)`**: Cancelar reserva y devolver disponibilidad.
- **`ejercicio5(c, sc)`**: Buscar por procedimiento almacenado IN.
- **`ejercicio6(c, sc)`**: Contar movimientos con procedimiento OUT.

Prueba: lista disponibilidad, registra una unidad, lista movimientos y cancela usando el ID del movimiento (no el ID del producto). Comprueba que las unidades vuelven al valor inicial. Los totales se calculan con el precio actual, no con un precio histórico.

### 10. Concesionario

Paquete `concesionario` · Ejecutar `GestionConcesionario.java` · Base `concesionario`.

- **`ejercicio1(c, sc)`**: Listar coche y disponibilidad.
- **`ejercicio2(c, sc)`**: Registrar venta y descontar disponibilidad de forma atómica.
- **`ejercicio3(c, sc)`**: Listar movimientos con nombre y total a precio actual.
- **`ejercicio4(c, sc)`**: Cancelar venta y devolver disponibilidad.
- **`ejercicio5(c, sc)`**: Buscar por procedimiento almacenado IN.
- **`ejercicio6(c, sc)`**: Contar movimientos con procedimiento OUT.
- **`ejercicio7(c, sc)`**: Mostrar metadatos de la base de datos.
- **`ejercicio8(c, sc)`**: Modificar precio. Solicita por teclado: precio, id.
- **`ejercicio9(c, sc)`**: Crear tabla resumen de ventas.

Prueba: lista disponibilidad, registra una unidad, lista movimientos y cancela usando el ID del movimiento (no el ID del producto). Comprueba que las unidades vuelven al valor inicial. Los totales se calculan con el precio actual, no con un precio histórico.

## 11. Errores habituales y solución

| Error | Qué revisar |
|---|---|
| Access denied for user | Usuario y contraseña en ConexionDB |
| Communications link failure | Servidor MySQL iniciado, puerto y host |
| Unknown database | Ejecutar el script de ese paquete |
| Table doesn't exist | Script completo o crear primero la tabla resumen |
| No suitable driver | Recargar Maven y comprobar el conector |
| Cannot add or update a child row | La clave foránea introducida no existe |
| Cannot delete or update a parent row | Hay filas dependientes; no desactives las restricciones para ocultar el error |
| NumberFormatException | Introducir número válido, con punto decimal |
| Parameter index out of range | Número y orden de los interrogantes |
| Procedure does not exist | Ejecutar el script incluyendo DELIMITER y CREATE PROCEDURE |
| Invalid target release: 21 | Configurar JDK 21 |

## 12. Cómo estudiar para el examen

1. Biblioteca: intenta hacer SELECT, INSERT, UPDATE y DELETE sin mirar.
2. Tienda: practica JOIN, descuentos y creación de tablas desde Java.
3. Academia: practica consultas con varias tablas y medias.
4. Gimnasio: escribe los metadatos de memoria (especialmente getPrimaryKeys).
5. Videojuegos y Veterinaria: filtros, agrupaciones y claves foráneas.
6. Cine, Restaurante y Agencia: repite transacciones y procedimientos hasta entender el patrón.
7. Concesionario: hazlo como simulacro completo sin mirar la solución.

Antes de entregar, prueba una entrada válida, otra inválida, un ID inexistente y una consulta sin resultados. En transacciones comprueba ambas tablas antes y después de una operación fallida. Los ejercicios son adaptaciones de estudio y no preguntas confirmadas del examen. No se ha verificado su ejecución contra tu servidor MySQL. Algunas consultas avanzadas (NOT EXISTS, FOR UPDATE, COALESCE) son recursos adicionales del proyecto; si no los habéis visto, practica primero los patrones básicos.

### Chuleta de última hora

- SELECT -> executeQuery -> ResultSet -> next -> get...
- INSERT / UPDATE / DELETE -> executeUpdate -> int filas.
- Cada ? se rellena en orden empezando en 1.
- Clave primaria -> DatabaseMetaData.getPrimaryKeys.
- Columnas de una consulta -> ResultSetMetaData.
- Varias operaciones inseparables -> setAutoCommit(false), commit, rollback.
- Procedimiento -> prepareCall, parámetros IN/OUT, ejecutar.
- Nunca olvides WHERE al modificar o borrar.
