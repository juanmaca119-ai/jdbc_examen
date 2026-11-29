public class Pelicula {
    private int codigo;
    private String titulo;
    private double precio;
    private int codigoEstudio;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Pelicula() {}

    public Pelicula(int id, String titulo, double precio, int codigoEstudio) {
        this.codigo = id;
        this.titulo = titulo;
        this.precio = precio;
        this.codigoEstudio = codigoEstudio;
    }
    public Pelicula(String titulo, double precio, int codigoEstudio) {
        this.titulo = titulo;
        this.precio = precio;
        this.codigoEstudio = codigoEstudio;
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

    public int getCodigoEstudio() {
        return codigoEstudio;
    }

    public void setCodigoEstudio(int codigoEstudio) {
        this.codigoEstudio = codigoEstudio;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return codigo + " - " + titulo +
                " - " + precio + " - " + codigoEstudio;
    }
}
