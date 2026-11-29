package APUNTES_EXAMEN.NegocioApp.NegocioAppDao.src;

public class Producto {
    private int codigo;
    private String nombre;
    private double precio;
    private int codigoDistribuidor;

    // Constructores
    public Producto() {}

    public Producto(int id, String nombre, double precio, int codigoDistribuidor) {
        this.codigo = id;
        this.nombre = nombre;
        this.precio = precio;
        this.codigoDistribuidor = codigoDistribuidor;
    }
    public Producto(String nombre, double precio, int codigoDistribuidor) {
        this.nombre = nombre;
        this.precio = precio;
        this.codigoDistribuidor = codigoDistribuidor;
    }
    // Getters y setters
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

    public int getCodigoDistribuidor() {
        return codigoDistribuidor;
    }

    public void setCodigoDistribuidor(int codigoDistribuidor) {
        this.codigoDistribuidor = codigoDistribuidor;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre +
                " - " + precio + " - " + codigoDistribuidor;
    }
}
