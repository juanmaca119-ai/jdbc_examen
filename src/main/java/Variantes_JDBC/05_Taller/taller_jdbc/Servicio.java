public class Servicio {
    private int codigo;
    private String nombre;
    private double coste;
    private int codigoMecanico;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Servicio() {}

    public Servicio(int id, String nombre, double coste, int codigoMecanico) {
        this.codigo = id;
        this.nombre = nombre;
        this.coste = coste;
        this.codigoMecanico = codigoMecanico;
    }
    public Servicio(String nombre, double coste, int codigoMecanico) {
        this.nombre = nombre;
        this.coste = coste;
        this.codigoMecanico = codigoMecanico;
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

    public double getCoste() {
        return coste;
    }

    public void setCoste(double coste) {
        this.coste = coste;
    }

    public int getCodigoMecanico() {
        return codigoMecanico;
    }

    public void setCodigoMecanico(int codigoMecanico) {
        this.codigoMecanico = codigoMecanico;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return codigo + " - " + nombre +
                " - " + coste + " - " + codigoMecanico;
    }
}
