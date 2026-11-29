public class Actividad {
    private int codigo;
    private String nombre;
    private double cuota;
    private int codigoMonitor;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Actividad() {}

    public Actividad(int id, String nombre, double cuota, int codigoMonitor) {
        this.codigo = id;
        this.nombre = nombre;
        this.cuota = cuota;
        this.codigoMonitor = codigoMonitor;
    }
    public Actividad(String nombre, double cuota, int codigoMonitor) {
        this.nombre = nombre;
        this.cuota = cuota;
        this.codigoMonitor = codigoMonitor;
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

    public double getCuota() {
        return cuota;
    }

    public void setCuota(double cuota) {
        this.cuota = cuota;
    }

    public int getCodigoMonitor() {
        return codigoMonitor;
    }

    public void setCodigoMonitor(int codigoMonitor) {
        this.codigoMonitor = codigoMonitor;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return codigo + " - " + nombre +
                " - " + cuota + " - " + codigoMonitor;
    }
}
