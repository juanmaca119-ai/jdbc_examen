public class Cita {
    private int id;
    private String fecha;
    private int codigoTratamiento;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Cita() {}

    public Cita(int id,String fecha,int codigoTratamiento) {
        this.id = id;
        this.fecha=fecha;
        this.codigoTratamiento=codigoTratamiento;
      }
    public Cita(int codigoTratamiento) {
        this.codigoTratamiento=codigoTratamiento;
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

    public int getCodigoTratamiento() {
        return codigoTratamiento;
    }

    public void setCodigoTratamiento(int codigoTratamiento) {
        this.codigoTratamiento = codigoTratamiento;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return id +" - " + fecha +
                " - " + codigoTratamiento ;
    }
}
