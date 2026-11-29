public class Curso {
    private int codigo;
    private String nombre;
    private double precio;
    private int codigoProfesor;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Curso() {}

    public Curso(int id, String nombre, double precio, int codigoProfesor) {
        this.codigo = id;
        this.nombre = nombre;
        this.precio = precio;
        this.codigoProfesor = codigoProfesor;
    }
    public Curso(String nombre, double precio, int codigoProfesor) {
        this.nombre = nombre;
        this.precio = precio;
        this.codigoProfesor = codigoProfesor;
    }
    // Getters leen atributos; setters permiten modificarlos.
    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCodigoProfesor() {
        return codigoProfesor;
    }

    public void setCodigoProfesor(int codigoProfesor) {
        this.codigoProfesor = codigoProfesor;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return codigo + " - " + nombre +
                " - " + precio + " - " + codigoProfesor;
    }
}
