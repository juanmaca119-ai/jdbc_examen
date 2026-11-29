public class Tratamiento {
    private int codigo;
    private String nombre;
    private double tarifa;
    private int codigoEspecialista;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Tratamiento() {}

    public Tratamiento(int id, String nombre, double tarifa, int codigoEspecialista) {
        this.codigo = id;
        this.nombre = nombre;
        this.tarifa = tarifa;
        this.codigoEspecialista = codigoEspecialista;
    }
    public Tratamiento(String nombre, double tarifa, int codigoEspecialista) {
        this.nombre = nombre;
        this.tarifa = tarifa;
        this.codigoEspecialista = codigoEspecialista;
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

    public double getTarifa() {
        return tarifa;
    }

    public void setTarifa(double tarifa) {
        this.tarifa = tarifa;
    }

    public int getCodigoEspecialista() {
        return codigoEspecialista;
    }

    public void setCodigoEspecialista(int codigoEspecialista) {
        this.codigoEspecialista = codigoEspecialista;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return codigo + " - " + nombre +
                " - " + tarifa + " - " + codigoEspecialista;
    }
}
