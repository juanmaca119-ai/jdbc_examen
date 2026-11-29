public class Matricula {
    private int id;
    private String fecha;
    private int codigoCurso;

    // Constructor vacío, completo para consultas y sin ID para altas automáticas.
    public Matricula() {}

    public Matricula(int id,String fecha,int codigoCurso) {
        this.id = id;
        this.fecha=fecha;
        this.codigoCurso=codigoCurso;
      }
    public Matricula(int codigoCurso) {
        this.codigoCurso=codigoCurso;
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

    public int getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(int codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    // Representación del objeto al imprimirlo con println.
    @Override
    public String toString() {
        return id +" - " + fecha +
                " - " + codigoCurso ;
    }
}
