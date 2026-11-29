public class Libro {
    private int codigo;
    private String titulo;
    private double precio;
    private int codigoEditorial;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Libro() {}

    public Libro(int id, String titulo, double precio, int codigoEditorial) {
        this.codigo = id;
        this.titulo = titulo;
        this.precio = precio;
        this.codigoEditorial = codigoEditorial;
    }
    public Libro(String titulo, double precio, int codigoEditorial) {
        this.titulo = titulo;
        this.precio = precio;
        this.codigoEditorial = codigoEditorial;
    }
    // Getters leen atributos; setters permiten modificarlos.
    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCodigoEditorial() {
        return codigoEditorial;
    }

    public void setCodigoEditorial(int codigoEditorial) {
        this.codigoEditorial = codigoEditorial;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return codigo + " - " + titulo +
                " - " + precio + " - " + codigoEditorial;
    }
}
