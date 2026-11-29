public class Alquiler {
    private int id;
    private String fecha;
    private int codigoPelicula;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Alquiler() {}

    public Alquiler(int id,String fecha,int codigoPelicula) {
        this.id = id;
        this.fecha=fecha;
        this.codigoPelicula=codigoPelicula;
      }
    public Alquiler(int codigoPelicula) {
        this.codigoPelicula=codigoPelicula;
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

    public int getCodigoPelicula() {
        return codigoPelicula;
    }

    public void setCodigoPelicula(int codigoPelicula) {
        this.codigoPelicula = codigoPelicula;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return id +" - " + fecha +
                " - " + codigoPelicula ;
    }
}
