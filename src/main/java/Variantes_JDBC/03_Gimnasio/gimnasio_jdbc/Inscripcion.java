public class Inscripcion {
    private int id;
    private String fecha;
    private int codigoActividad;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Inscripcion() {}

    public Inscripcion(int id,String fecha,int codigoActividad) {
        this.id = id;
        this.fecha=fecha;
        this.codigoActividad=codigoActividad;
      }
    public Inscripcion(int codigoActividad) {
        this.codigoActividad=codigoActividad;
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

    public int getCodigoActividad() {
        return codigoActividad;
    }

    public void setCodigoActividad(int codigoActividad) {
        this.codigoActividad = codigoActividad;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return id +" - " + fecha +
                " - " + codigoActividad ;
    }
}
