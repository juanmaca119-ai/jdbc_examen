public class Reparacion {
    private int id;
    private String fecha;
    private int codigoServicio;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Reparacion() {}

    public Reparacion(int id,String fecha,int codigoServicio) {
        this.id = id;
        this.fecha=fecha;
        this.codigoServicio=codigoServicio;
      }
    public Reparacion(int codigoServicio) {
        this.codigoServicio=codigoServicio;
    }


    // Getters leen atributos; setters permiten modificarlos.

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getCodigoServicio() {
        return codigoServicio;
    }

    public void setCodigoServicio(int codigoServicio) {
        this.codigoServicio = codigoServicio;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return id +" - " + fecha +
                " - " + codigoServicio ;
    }
}
