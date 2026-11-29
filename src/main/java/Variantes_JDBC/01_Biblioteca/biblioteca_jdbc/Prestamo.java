public class Prestamo {
    private int id;
    private String fecha;
    private int codigoLibro;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Prestamo() {}

    public Prestamo(int id,String fecha,int codigoLibro) {
        this.id = id;
        this.fecha=fecha;
        this.codigoLibro=codigoLibro;
      }
    public Prestamo(int codigoLibro) {
        this.codigoLibro=codigoLibro;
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

    public int getCodigoLibro() {
        return codigoLibro;
    }

    public void setCodigoLibro(int codigoLibro) {
        this.codigoLibro = codigoLibro;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return id +" - " + fecha +
                " - " + codigoLibro ;
    }
}
